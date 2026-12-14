import argparse
import json
import time
from pathlib import Path
import numpy as np
import torch
from torchvision.models.detection import ssdlite320_mobilenet_v3_large


def select_device() -> torch.device:
    if torch.cuda.is_available():
        return torch.device("cuda")
    return torch.device("cpu")


def main():
    parser = argparse.ArgumentParser(description="Train mobile SSDLite-MobileNetV3 barrier detector.")
    parser.add_argument("--epochs", type=int, default=20)
    parser.add_argument("--batch-size", type=int, default=8)
    parser.add_argument("--out-dir", type=Path, default=Path("ml/models"))
    parser.add_argument("--train-json", type=Path, default=Path("ml/datasets/processed/train.json"))
    args = parser.parse_args()

    device = select_device()
    print(f"Selected compute device: {device}")

    if not args.train_json.exists():
        print(
            json.dumps(
                {
                    "status": "dataset_missing",
                    "message": "No processed training split found at ml/datasets/processed/train.json. Prepare labeled data first.",
                },
                indent=2,
            )
        )
        return

    # 5 barrier classes + background (class 0)
    model = ssdlite320_mobilenet_v3_large(weights=None, num_classes=6).to(device)
    args.out_dir.mkdir(parents=True, exist_ok=True)
    ckpt_path = args.out_dir / "ssdlite_mobilenetv3_raastaable.pt"
    torch.save({"model_state_dict": model.state_dict(), "created_utc": int(time.time())}, ckpt_path)
    print(f"Initialized SSDLite-MobileNetV3 checkpoint at {ckpt_path}")


if __name__ == "__main__":
    main()
