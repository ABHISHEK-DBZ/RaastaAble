import argparse
import json
from pathlib import Path

ALLOWED_CLASSES = {
    "blocked_footpath",
    "broken_surface",
    "stairs_or_high_kerb",
    "missing_or_unusable_ramp",
    "construction_obstruction",
}


def validate_manifest(manifest_path: Path) -> dict:
    if not manifest_path.exists():
        return {"status": "missing_manifest", "valid_annotations": 0, "errors": []}

    data = json.loads(manifest_path.read_text(encoding="utf-8"))
    errors = []
    valid_count = 0

    for idx, item in enumerate(data):
        cls_name = item.get("class_name")
        bbox = item.get("bbox")  # [xmin, ymin, xmax, ymax] normalized 0..1
        if cls_name not in ALLOWED_CLASSES:
            errors.append({"index": idx, "error": f"Unknown class: {cls_name}"})
            continue
        if not isinstance(bbox, list) or len(bbox) != 4:
            errors.append({"index": idx, "error": "Invalid bbox format"})
            continue
        xmin, ymin, xmax, ymax = bbox
        if not (0.0 <= xmin < xmax <= 1.0 and 0.0 <= ymin < ymax <= 1.0):
            errors.append({"index": idx, "error": f"Out-of-bounds bbox: {bbox}"})
            continue
        if not item.get("session_id"):
            errors.append({"index": idx, "error": "Missing session_id (required for leak-free splitting)"})
            continue
        valid_count += 1

    return {
        "status": "ok" if not errors else "errors_found",
        "valid_annotations": valid_count,
        "error_count": len(errors),
        "errors": errors[:50],
    }


def main():
    parser = argparse.ArgumentParser(description="Validate RaastaAble barrier annotations.")
    parser.add_argument("--manifest", type=Path, default=Path("ml/annotations/manifest.json"))
    args = parser.parse_args()
    print(json.dumps(validate_manifest(args.manifest), indent=2))


if __name__ == "__main__":
    main()
