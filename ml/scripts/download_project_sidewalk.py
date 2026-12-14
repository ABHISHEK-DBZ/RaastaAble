import argparse
import concurrent.futures
import json
import urllib.request
from pathlib import Path

HF_DATASETS = {
    "blocked_footpath": "projectsidewalk/sidewalk-validator-ai-dataset-obstacle",
    "broken_surface": "projectsidewalk/sidewalk-validator-ai-dataset-surfaceproblem",
    "missing_or_unusable_ramp": "projectsidewalk/sidewalk-validator-ai-dataset-nocurbramp",
    "accessible_curb_ramp": "projectsidewalk/sidewalk-validator-ai-dataset-curbramp",
}


def list_files(repo: str, split: str, limit: int) -> list[str]:
    url = f"https://huggingface.co/api/datasets/{repo}/tree/main/{split}/correct"
    req = urllib.request.Request(url, headers={"User-Agent": "RaastaAble-ML/1.0"})
    with urllib.request.urlopen(req, timeout=20) as resp:
        items = json.loads(resp.read().decode("utf-8"))
    paths = [item["path"] for item in items if item.get("type") == "file"]
    return paths[:limit]


def download_one(repo: str, remote_path: str, dest: Path) -> bool:
    if dest.exists() and dest.stat().st_size > 0:
        return True
    url = f"https://huggingface.co/datasets/{repo}/resolve/main/{remote_path}"
    req = urllib.request.Request(url, headers={"User-Agent": "RaastaAble-ML/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            dest.parent.mkdir(parents=True, exist_ok=True)
            dest.write_bytes(resp.read())
        return True
    except Exception:
        return False


def main():
    parser = argparse.ArgumentParser(description="Download balanced MIT-licensed Project Sidewalk subset.")
    parser.add_argument("--train-per-class", type=int, default=120)
    parser.add_argument("--val-per-class", type=int, default=30)
    parser.add_argument("--test-per-class", type=int, default=30)
    parser.add_argument("--out-dir", type=Path, default=Path("ml/datasets/raw"))
    args = parser.parse_args()

    limits = {"train": args.train_per_class, "val": args.val_per_class, "test": args.test_per_class}
    summary = {"source": "Project Sidewalk (Hugging Face, MIT License)", "counts": {}}

    for class_name, repo in HF_DATASETS.items():
        summary["counts"][class_name] = {}
        for split, limit in limits.items():
            remote_paths = list_files(repo, split, limit)
            tasks = []
            with concurrent.futures.ThreadPoolExecutor(max_workers=8) as pool:
                for rp in remote_paths:
                    fname = Path(rp).name
                    dest = args.out_dir / split / class_name / fname
                    tasks.append(pool.submit(download_one, repo, rp, dest))
                ok_count = sum(1 for f in concurrent.futures.as_completed(tasks) if f.result())
            summary["counts"][class_name][split] = ok_count
            print(f"{class_name} [{split}]: {ok_count}/{len(remote_paths)} downloaded")

    manifest_path = Path("ml/datasets/dataset_source_summary.json")
    manifest_path.parent.mkdir(parents=True, exist_ok=True)
    manifest_path.write_text(json.dumps(summary, indent=2), encoding="utf-8")
    print(json.dumps(summary, indent=2))


if __name__ == "__main__":
    main()
