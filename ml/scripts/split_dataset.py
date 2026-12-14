import argparse
import json
from pathlib import Path
import pandas as pd
from sklearn.model_selection import GroupShuffleSplit


def split_grouped(manifest_path: Path, out_dir: Path, seed: int = 42) -> dict:
    if not manifest_path.exists():
        return {"status": "missing_manifest", "counts": {}}

    df = pd.read_json(manifest_path)
    if df.empty or "session_id" not in df.columns:
        return {"status": "invalid_or_empty_manifest", "counts": {}}

    gss_test = GroupShuffleSplit(n_splits=1, test_size=0.15, random_state=seed)
    train_val_idx, test_idx = next(gss_test.split(df, groups=df["session_id"]))
    train_val_df = df.iloc[train_val_idx].reset_index(drop=True)
    test_df = df.iloc[test_idx].reset_index(drop=True)

    gss_val = GroupShuffleSplit(n_splits=1, test_size=0.1765, random_state=seed)
    train_idx, val_idx = next(gss_val.split(train_val_df, groups=train_val_df["session_id"]))
    train_df = train_val_df.iloc[train_idx].reset_index(drop=True)
    val_df = train_val_df.iloc[val_idx].reset_index(drop=True)

    out_dir.mkdir(parents=True, exist_ok=True)
    train_df.to_json(out_dir / "train.json", orient="records", indent=2)
    val_df.to_json(out_dir / "val.json", orient="records", indent=2)
    test_df.to_json(out_dir / "test.json", orient="records", indent=2)

    return {
        "status": "ok",
        "counts": {"train": len(train_df), "validation": len(val_df), "test": len(test_df)},
        "unique_sessions": {
            "train": int(train_df["session_id"].nunique()),
            "validation": int(val_df["session_id"].nunique()),
            "test": int(test_df["session_id"].nunique()),
        },
    }


def main():
    parser = argparse.ArgumentParser(description="Group-aware train/val/test split preventing street leakage.")
    parser.add_argument("--manifest", type=Path, default=Path("ml/annotations/manifest.json"))
    parser.add_argument("--out-dir", type=Path, default=Path("ml/datasets/processed"))
    args = parser.parse_args()
    print(json.dumps(split_grouped(args.manifest, args.out_dir), indent=2))


if __name__ == "__main__":
    main()
