import argparse
import hashlib
import json
import time
from pathlib import Path

CLASSES = [
    "blocked_footpath",
    "broken_surface",
    "stairs_or_high_kerb",
    "missing_or_unusable_ramp",
    "construction_obstruction",
]


def main():
    parser = argparse.ArgumentParser(description="Export LiteRT metadata and labels for Android.")
    parser.add_argument("--model-path", type=Path, default=Path("ml/models/raastaable_barriers.tflite"))
    parser.add_argument("--out-dir", type=Path, default=Path("ml/export"))
    args = parser.parse_args()

    args.out_dir.mkdir(parents=True, exist_ok=True)
    labels_path = args.out_dir / "labels.txt"
    labels_path.write_text("\n".join(CLASSES) + "\n", encoding="utf-8")

    if args.model_path.exists():
        sha256 = hashlib.sha256(args.model_path.read_bytes()).hexdigest()
        size_bytes = args.model_path.stat().st_size
        status = "exported"
    else:
        sha256 = None
        size_bytes = 0
        status = "model_not_trained"

    metadata = {
        "status": status,
        "model_file": args.model_path.name,
        "version": "1.0.0",
        "sha256": sha256,
        "size_bytes": size_bytes,
        "input_shape": [1, 320, 320, 3],
        "classes": CLASSES,
        "generated_at_utc": int(time.time()),
    }
    meta_path = args.out_dir / "model_metadata.json"
    meta_path.write_text(json.dumps(metadata, indent=2), encoding="utf-8")
    print(json.dumps(metadata, indent=2))


if __name__ == "__main__":
    main()
