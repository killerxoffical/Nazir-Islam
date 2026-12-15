const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_tropical_123";
const BOB_UID = "bob_lagoon_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, timestamp = new Date(Date.now() - 5000)) {
  return {
    userId: uid,
    displayName: "Island Explorer",
    coins: 250,
    highestUnlockedLevel: 1,
    totalStars: 0,
    streakDay: 0,
    lastDailyClaimDate: "",
    lastSpinDate: "",
    selectedThemeId: "lagoon",
    unlockedThemes: ["lagoon"],
    sfxEnabled: true,
    hapticsEnabled: true,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

function validLevelPayload(levelNum, timestamp = new Date(Date.now() - 5000)) {
  return {
    levelNumber: levelNum,
    bestScore: 3400,
    stars: 3,
    completed: true,
    createdAt: timestamp,
    updatedAt: timestamp,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated user: denied reading or writing profiles and levels", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .set(validLevelPayload(1))
  );
});

test("Owner: create profile and execute all 5 allowed action-based updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));
  await assertSucceeds(profileRef.get());

  // Action 1: Level progress & coins update
  await assertSucceeds(
    profileRef.update({
      coins: 375,
      highestUnlockedLevel: 2,
      totalStars: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 2: 7-day daily streak claim
  await assertSucceeds(
    profileRef.update({
      coins: 475,
      streakDay: 1,
      lastDailyClaimDate: "2026-12-15",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 3: Daily lucky spin wheel
  await assertSucceeds(
    profileRef.update({
      coins: 625,
      lastSpinDate: "2026-12-15",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 4: Unlock & select island theme
  await assertSucceeds(
    profileRef.update({
      coins: 325,
      selectedThemeId: "sunset",
      unlockedThemes: ["lagoon", "sunset"],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Action 5: Settings & displayName update
  await assertSucceeds(
    profileRef.update({
      displayName: "Mango Master",
      sfxEnabled: false,
      hapticsEnabled: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Security bounds: reject shadow fields, immutable changes, future timestamps, and invalid values", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Shadow ghost field on create rejected
  await assertFails(
    profileRef.set({
      ...validProfilePayload(ALICE_UID),
      isAdmin: true,
    })
  );

  // Future timestamp rejected
  await assertFails(
    profileRef.set(validProfilePayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Create valid profile first
  await assertSucceeds(profileRef.set(validProfilePayload(ALICE_UID)));

  // Immutable createdAt mutation rejected
  await assertFails(
    profileRef.update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-action key mixing rejected (cannot combine streakDay + selectedThemeId)
  await assertFails(
    profileRef.update({
      streakDay: 2,
      selectedThemeId: "sunset",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Invalid theme ID rejected
  await assertFails(
    profileRef.update({
      selectedThemeId: "hacked_theme",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Negative coins rejected
  await assertFails(
    profileRef.update({
      coins: -10,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's profile or levels", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID));
    await db
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .set(validLevelPayload(1));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      coins: 999999,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("levels").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("levels")
      .doc("level_1")
      .update({
        stars: 3,
        updatedAt: new Date(Date.now() - 1000),
      })
  );
});

test("Levels subcollection: owner list, create, update succeed; invalid levelNumber or id field rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const levelsCol = aliceDb.collection("users").doc(ALICE_UID).collection("levels");

  // Listing empty user-scoped subcollection succeeds (no existing() access in allow list)
  await assertSucceeds(levelsCol.get());

  // Valid create
  await assertSucceeds(levelsCol.doc("level_1").set(validLevelPayload(1)));

  // Valid partial update
  await assertSucceeds(
    levelsCol.doc("level_1").update({
      bestScore: 5200,
      stars: 3,
      completed: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable levelNumber change rejected
  await assertFails(
    levelsCol.doc("level_1").update({
      levelNumber: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Extra @DocumentId 'id' key rejected on create
  await assertFails(
    levelsCol.doc("level_2").set({
      id: "level_2",
      ...validLevelPayload(2),
    })
  );

  // Out-of-bounds stars rejected
  await assertFails(
    levelsCol.doc("level_1").update({
      stars: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});
