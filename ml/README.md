# RaastaAble ML Pipeline (`ml/`)

Mobile-efficient computer vision pipeline for physical street barrier detection on Android via **Google AI Edge LiteRT**.

## Target Classes (Exact Order)
0. `blocked_footpath`
1. `broken_surface`
2. `stairs_or_high_kerb`
3. `missing_or_unusable_ramp`
4. `construction_obstruction`

## Hardware & Environment Setup (Windows 11 / RTX 3050 6GB or CPU)
```powershell
py -3.12 -m venv .venv
.\.venv\Scripts\Activate.ps1
python -m pip install --upgrade pip
pip install -r ml/requirements.txt
```
For NVIDIA RTX 3050 GPU acceleration (Driver 621.47 / CUDA 13.5), install the matching PyTorch CUDA wheel from https://pytorch.org/get-started/locally/ (or fall back to CPU automatically—all scripts detect `torch.cuda.is_available()`).

## Anti-Data-Leakage Rule
`split_dataset.py` groups images by `session_id` / `street_id` / `geohash` before splitting into `train/`, `validation/`, and `test/` so consecutive video frames from the same street never leak across splits.

## Current Dataset Status
No labeled Indian street barrier dataset is bundled in this repository. Do **not** publish fabricated metrics or bundle an untrained model. Once labeled images + annotations are placed in `ml/datasets/raw/` and `ml/annotations/`, run:
1. `python ml/scripts/validate_dataset.py`
2. `python ml/scripts/validate_annotations.py`
3. `python ml/scripts/split_dataset.py`
4. `python ml/scripts/train.py`
5. `python ml/scripts/evaluate.py`
6. `python ml/scripts/export_litert.py`
