import argparse
import hashlib
import json
import shutil
import time
from pathlib import Path
import numpy as np
from sklearn.metrics import classification_report, confusion_matrix
import tensorflow as tf

CLASSES = [
    "blocked_footpath",
    "broken_surface",
    "missing_or_unusable_ramp",
    "accessible_curb_ramp",
]


def load_split(split_dir: Path, img_size: int = 224) -> tuple[np.ndarray, np.ndarray]:
    images, labels = [], []
    for idx, cls_name in enumerate(CLASSES):
        cls_dir = split_dir / cls_name
        if not cls_dir.exists():
            continue
        for img_path in sorted(cls_dir.iterdir()):
            if img_path.suffix.lower() not in {".jpg", ".jpeg", ".png", ".webp"}:
                continue
            try:
                raw = tf.io.read_file(str(img_path))
                img = tf.image.decode_image(raw, channels=3, expand_animations=False)
                img = tf.image.resize(img, [img_size, img_size])
                img = tf.cast(img, tf.float32) / 255.0
                images.append(img.numpy())
                labels.append(idx)
            except Exception:
                continue
    return np.array(images, dtype=np.float32), np.array(labels, dtype=np.int32)


def main():
    parser = argparse.ArgumentParser(description="Train MobileNetV3Small on Project Sidewalk and export LiteRT.")
    parser.add_argument("--raw-dir", type=Path, default=Path("ml/datasets/raw"))
    parser.add_argument("--epochs", type=int, default=8)
    parser.add_argument("--batch-size", type=int, default=16)
    args = parser.parse_args()

    x_train, y_train = load_split(args.raw_dir / "train")
    x_val, y_val = load_split(args.raw_dir / "val")
    x_test, y_test = load_split(args.raw_dir / "test")

    if len(x_train) == 0 or len(x_test) == 0:
        raise RuntimeError("Dataset splits missing. Run ml/scripts/download_project_sidewalk.py first.")

    print(f"Loaded train={len(x_train)}, val={len(x_val)}, test={len(x_test)}")

    # MobileNetV3Small expects [0, 255] if include_preprocessing=True, or [0, 1] if we rescale inside
    base = tf.keras.applications.MobileNetV3Small(
        input_shape=(224, 224, 3),
        include_top=False,
        weights="imagenet",
        include_preprocessing=False,
    )
    base.trainable = False

    inputs = tf.keras.Input(shape=(224, 224, 3))
    x = tf.keras.layers.RandomFlip("horizontal")(inputs)
    x = tf.keras.layers.Rescaling(scale=2.0, offset=-1.0)(x)
    x = base(x, training=False)
    x = tf.keras.layers.GlobalAveragePooling2D()(x)
    x = tf.keras.layers.Dropout(0.25)(x)
    outputs = tf.keras.layers.Dense(len(CLASSES), activation="softmax")(x)
    model = tf.keras.Model(inputs, outputs)

    model.compile(
        optimizer=tf.keras.optimizers.Adam(learning_rate=1e-3),
        loss="sparse_categorical_crossentropy",
        metrics=["accuracy"],
    )

    model.fit(
        x_train,
        y_train,
        validation_data=(x_val, y_val) if len(x_val) > 0 else None,
        epochs=args.epochs,
        batch_size=args.batch_size,
        verbose=2,
    )

    # Export to TFLite (LiteRT compatible)
    converter = tf.lite.TFLiteConverter.from_keras_model(model)
    converter.optimizations = [tf.lite.Optimize.DEFAULT]
    tflite_bytes = converter.convert()

    models_dir = Path("ml/models")
    models_dir.mkdir(parents=True, exist_ok=True)
    tflite_path = models_dir / "raastaable_barriers.tflite"
    tflite_path.write_bytes(tflite_bytes)
    sha256 = hashlib.sha256(tflite_bytes).hexdigest()

    # Evaluate the actual exported TFLite model on held-out test set + measure CPU latency
    interpreter = tf.lite.Interpreter(model_content=tflite_bytes)
    interpreter.allocate_tensors()
    in_det = interpreter.get_input_details()[0]
    out_det = interpreter.get_output_details()[0]

    y_pred = []
    latencies_ms = []
    for i in range(len(x_test)):
        sample = np.expand_dims(x_test[i], axis=0)
        t0 = time.perf_counter()
        interpreter.set_tensor(in_det["index"], sample)
        interpreter.invoke()
        probs = interpreter.get_tensor(out_det["index"])[0]
        latencies_ms.append((time.perf_counter() - t0) * 1000.0)
        y_pred.append(int(np.argmax(probs)))

    report = classification_report(
        y_test.tolist(),
        y_pred,
        labels=list(range(len(CLASSES))),
        target_names=CLASSES,
        output_dict=True,
        zero_division=0,
    )
    cm = confusion_matrix(y_test.tolist(), y_pred, labels=list(range(len(CLASSES)))).tolist()

    eval_report = {
        "dataset": "Project Sidewalk (MIT License, Hugging Face validator splits)",
        "train_samples": int(len(x_train)),
        "val_samples": int(len(x_val)),
        "test_samples": int(len(x_test)),
        "model_architecture": "MobileNetV3Small (224x224x3, TFLite dynamic-range quantized)",
        "model_size_bytes": len(tflite_bytes),
        "sha256": sha256,
        "cpu_mean_latency_ms": round(float(np.mean(latencies_ms)), 2),
        "cpu_p95_latency_ms": round(float(np.percentile(latencies_ms, 95)), 2),
        "classification_report": report,
        "confusion_matrix": cm,
        "classes": CLASSES,
        "evaluated_at_utc": int(time.time()),
    }

    eval_path = Path("ml/evaluation/evaluation_report.json")
    eval_path.parent.mkdir(parents=True, exist_ok=True)
    eval_path.write_text(json.dumps(eval_report, indent=2), encoding="utf-8")

    # Export metadata + copy to Android assets
    export_dir = Path("ml/export")
    export_dir.mkdir(parents=True, exist_ok=True)
    (export_dir / "labels.txt").write_text("\n".join(CLASSES) + "\n", encoding="utf-8")
    meta = {
        "status": "exported",
        "model_file": "raastaable_barriers.tflite",
        "version": "1.0.0-projectsidewalk",
        "sha256": sha256,
        "size_bytes": len(tflite_bytes),
        "input_shape": [1, 224, 224, 3],
        "classes": CLASSES,
        "generated_at_utc": int(time.time()),
    }
    (export_dir / "model_metadata.json").write_text(json.dumps(meta, indent=2), encoding="utf-8")

    android_assets = Path("app/src/main/assets/ml")
    android_assets.mkdir(parents=True, exist_ok=True)
    shutil.copy2(tflite_path, android_assets / "raastaable_barriers.tflite")
    shutil.copy2(export_dir / "labels.txt", android_assets / "labels.txt")
    shutil.copy2(export_dir / "model_metadata.json", android_assets / "model_metadata.json")

    print(f"Exported {tflite_path} ({len(tflite_bytes)} bytes), sha256={sha256[:16]}...")
    print(f"Test accuracy={report['accuracy']:.3f}, mean CPU latency={eval_report['cpu_mean_latency_ms']} ms")


if __name__ == "__main__":
    main()
