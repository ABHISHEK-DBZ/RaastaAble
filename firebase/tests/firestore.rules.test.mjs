import test from "node:test";
import assert from "node:assert/strict";
import fs from "node:fs";
import path from "node:path";
import { initializeTestEnvironment, assertFails, assertSucceeds } from "@firebase/rules-unit-testing";
import { doc, getDoc, setDoc } from "firebase/firestore";

const rulesPath = path.resolve(process.cwd(), "../firestore.rules");
const rules = fs.readFileSync(rulesPath, "utf8");

let testEnv;

test.before(async () => {
  testEnv = await initializeTestEnvironment({
    projectId: "raastaable-test",
    firestore: { rules }
  });
});

test.after(async () => {
  await testEnv?.cleanup();
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("owner can write and read own user profile; another user is denied", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "users", "alice"), {
      uid: "alice",
      displayName: "Alice",
      updatedAtUtc: Date.now()
    })
  );

  await assertSucceeds(getDoc(doc(aliceDb, "users", "alice")));
  await assertFails(getDoc(doc(bobDb, "users", "alice")));
  await assertFails(
    setDoc(doc(bobDb, "users", "alice"), {
      uid: "alice",
      displayName: "Mallory",
      updatedAtUtc: Date.now()
    })
  );
});

test("observation enforces ownership and valid barrierType; publicReports is client read-only", async () => {
  const aliceDb = testEnv.authenticatedContext("alice").firestore();
  const bobDb = testEnv.authenticatedContext("bob").firestore();

  await assertSucceeds(
    setDoc(doc(aliceDb, "observations", "obs-1"), {
      id: "obs-1",
      ownerUid: "alice",
      barrierType: "blocked_footpath",
      description: "Parked bikes blocking footpath",
      latitude: 28.6328,
      longitude: 77.2197,
      geohash: "ttnfv",
      isPublicSubmission: false,
      imageUploadConsented: false,
      createdAtUtc: Date.now(),
      updatedAtUtc: Date.now()
    })
  );

  // Cross-user read denied
  await assertFails(getDoc(doc(bobDb, "observations", "obs-1")));

  // Invalid barrierType denied
  await assertFails(
    setDoc(doc(aliceDb, "observations", "obs-bad"), {
      id: "obs-bad",
      ownerUid: "alice",
      barrierType: "invalid_type",
      description: "Bad",
      latitude: 28.6,
      longitude: 77.2,
      geohash: "ttnfv",
      isPublicSubmission: false,
      imageUploadConsented: false,
      createdAtUtc: Date.now(),
      updatedAtUtc: Date.now()
    })
  );

  // Client cannot write directly to publicReports
  await assertFails(
    setDoc(doc(aliceDb, "publicReports", "rep-1"), {
      id: "rep-1",
      barrierType: "blocked_footpath"
    })
  );
});
