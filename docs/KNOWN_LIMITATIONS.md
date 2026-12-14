# RaastaAble — Known Limitations

1. **Firebase Project Config**: `app/google-services.json` is not bundled; cloud authentication and Firestore sync remain inactive (returning honest local-only status) until configured.
2. **Trained LiteRT Model**: No labeled Indian street barrier dataset or trained `.tflite` weights are bundled; the Camera Scanner operates in `ModelNotInstalled` mode with manual barrier reporting fallback until a model is trained via `ml/` and exported to `app/src/main/assets/ml/raastaable_barriers.tflite`.
3. **Map Routing Graph**: Initial seeded `route_segments` cover a sample Connaught Place / Janpath corridor for offline demonstration; city-wide OSM pedestrian graph import requires an offline routing tile/graph pipeline.
4. **Live Traffic / Real-Time Conditions**: Not claimed; accessibility scores reflect locally cached and community-verified observations with explicit freshness decay.
