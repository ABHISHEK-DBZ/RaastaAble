import argparse
import json
from pathlib import Path
import numpy as np
from sklearn.metrics import classification_report, confusion_matrix

CLASSES = [
    "blocked_footpath",
    "broken_surface",
    "stairs_or_high_kerb",
    "missing_or_unusable_ramp",
    "construction_obstruction",
]


def evaluate_predictions(y_true: list[int], y_pred: list[int]) -> dict:
    report = classification_report(
        y_true,
        y_pred,
        labels=list(range(len(CLASSES))),
        target_names=CLASSES,
        output_dict=True,
        zero_division=0,
    )
    cm = confusion_matrix(y_true, y_pred, labels=list(range(len(CLASSES)))).tolist()
    return {
        "classification_report": report,
        "confusion_matrix": cm,
        "classes": CLASSES,
    }


def main():
    parser = argparse.ArgumentParser(description="Evaluate RaastaAble barrier detector predictions.")
    parser.add_argument("--predictions-json", type=Path, default=Path("ml/evaluation/predictions.json"))
    parser.add_argument("--out", type=Path, default=Path("ml/evaluation/evaluation_report.json"))
    args = parser.parse_args()

    if not args.predictions_json.exists():
        report = {
            "status": "not_evaluated",
            "reason": "No predictions file found. Run inference on ml/datasets/processed/test.json after training.",
        }
    else:
        data = json.loads(args.predictions_json.read_text(encoding="utf-8"))
        report = evaluate_predictions(data["y_true"], data["y_pred"])

    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    main()
