import argparse
import hashlib
import json
from pathlib import Path
from PIL import Image

CLASSES = [
    "blocked_footpath",
    "broken_surface",
    "stairs_or_high_kerb",
    "missing_or_unusable_ramp",
    "construction_obstruction",
]


def validate_images(raw_dir: Path) -> dict:
    valid, corrupt, duplicates = [], [], []
    seen_hashes = {}

    if not raw_dir.exists():
        return {"status": "missing_raw_dir", "valid_count": 0, "corrupt": [], "duplicates": []}

    for path in sorted(raw_dir.rglob("*")):
        if path.suffix.lower() not in {".jpg", ".jpeg", ".png", ".webp"}:
            continue
        try:
            digest = hashlib.sha256(path.read_bytes()).hexdigest()
            if digest in seen_hashes:
                duplicates.append({"file": str(path), "duplicate_of": seen_hashes[digest]})
            else:
                seen_hashes[digest] = str(path)
            with Image.open(path) as img:
                img.verify()
            valid.append(str(path))
        except Exception as exc:
            corrupt.append({"file": str(path), "error": str(exc)})

    return {
        "status": "ok" if not corrupt else "errors_found",
        "valid_count": len(valid),
        "corrupt_count": len(corrupt),
        "duplicate_count": len(duplicates),
        "corrupt": corrupt,
        "duplicates": duplicates,
    }


def main():
    parser = argparse.ArgumentParser(description="Validate raw image dataset for RaastaAble.")
    parser.add_argument("--raw-dir", type=Path, default=Path("ml/datasets/raw"))
    parser.add_argument("--out", type=Path, default=Path("ml/evaluation/dataset_validation.json"))
    args = parser.parse_args()

    report = validate_images(args.raw_dir)
    args.out.parent.mkdir(parents=True, exist_ok=True)
    args.out.write_text(json.dumps(report, indent=2), encoding="utf-8")
    print(json.dumps(report, indent=2))


if __name__ == "__main__":
    main()
