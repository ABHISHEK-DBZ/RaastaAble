# RaastaAble — AI Model & LiteRT Integration

## Architecture
- Interface: `com.raastaable.core.ai.BarrierDetectionEngine` (`initialize()`, `detect(bitmap)`, `getModelInfo()`, `close()`).
- Implementation: `LiteRtBarrierDetectionEngine` (`com.google.ai.edge.litert:litert:1.0.1`).
- Expected asset path: `app/src/main/assets/ml/raastaable_barriers.tflite` with `app/src/main/assets/ml/labels.txt`.
- Input tensor validation: `[1, H, W, 3]`; output tensor validation: `>= 3` detection tensors (`boxes`, `classes`, `scores`).

## Honest Uninstalled State
Because no labeled Indian street barrier dataset is bundled in the repo, `raastaable_barriers.tflite` is not included. `initialize()` returns `ModelRuntimeState.ModelNotInstalled`, and the UI directs users to the manual barrier reporting fallback without fabricating predictions or confidence scores.
