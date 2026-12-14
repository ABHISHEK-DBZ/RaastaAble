"use strict";
Object.defineProperty(exports, "__esModule", { value: true });
exports.moderateObservation = void 0;
const admin = require("firebase-admin");
const firestore_1 = require("firebase-functions/v2/firestore");
admin.initializeApp();
const db = admin.firestore();
const ALLOWED_BARRIER_TYPES = new Set([
    "blocked_footpath",
    "broken_surface",
    "stairs_or_high_kerb",
    "missing_or_unusable_ramp",
    "construction_obstruction",
    "other",
]);
/**
 * Validates and moderates user observations opted into public submission
 * before promoting sanitized fields into `publicReports/{reportId}`.
 * Private observations (`isPublicSubmission !== true`) are never published.
 */
exports.moderateObservation = (0, firestore_1.onDocumentWritten)("observations/{observationId}", async (event) => {
    const after = event.data?.after;
    if (!after || !after.exists) {
        return;
    }
    const data = after.data();
    if (!data || data.isDeleted === true || data.isPublicSubmission !== true) {
        return;
    }
    if (!ALLOWED_BARRIER_TYPES.has(data.barrierType)) {
        await after.ref.update({ verificationStatus: "REJECTED" });
        return;
    }
    const lat = Number(data.latitude);
    const lon = Number(data.longitude);
    if (!Number.isFinite(lat) || !Number.isFinite(lon) || lat < -90 || lat > 90 || lon < -180 || lon > 180) {
        await after.ref.update({ verificationStatus: "REJECTED" });
        return;
    }
    const reportPayload = {
        id: after.id,
        barrierType: data.barrierType,
        accessibilityState: data.accessibilityState ?? "REPORTED_BARRIER",
        description: String(data.description ?? "").slice(0, 500),
        latitude: lat,
        longitude: lon,
        geohash: String(data.geohash ?? ""),
        verificationStatus: "COMMUNITY_VERIFIED",
        updatedAtUtc: Date.now(),
    };
    await db.collection("publicReports").doc(after.id).set(reportPayload, { merge: true });
    await after.ref.update({ verificationStatus: "COMMUNITY_VERIFIED" });
});
//# sourceMappingURL=index.js.map