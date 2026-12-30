const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validThemePayload(now = new Date(Date.now() - 5000)) {
  return {
    name: "Prism Nocturno",
    paletteId: "aurora",
    darkMode: true,
    iconStyle: "GLASS",
    iconPackId: "prism",
    cornerStyle: "ROUNDED",
    fontStyle: "GEOMETRIC",
    clockStyle: "BOLD_STACK",
    wallpaperSource: "STATIC_ART",
    artWallpaperId: "prism",
    sceneId: "aurora",
    speed: 1.0,
    intensity: 0.72,
    glow: 0.85,
    touchEnabled: true,
    parallaxEnabled: true,
    vignetteEnabled: true,
    particlesEnabled: true,
    createdAt: now,
    updatedAt: now,
  };
}

function validSettingsPayload(now = new Date(Date.now() - 5000)) {
  return {
    soundEnabled: true,
    soundPack: "CRYSTAL",
    soundVolume: 0.65,
    hapticsEnabled: true,
    animationsEnabled: true,
    liveFpsCap: 60,
    parallaxSensitivity: 1.0,
    followSystemDark: false,
    clock24Hour: true,
    highContrastBorders: false,
    updatedAt: now,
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

test("Unauthenticated users are denied all access", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/themes`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/themes/t_1`).set(validThemePayload()));
  await assertFails(unauthDb.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/settings/preferences`).get());
  await assertFails(unauthDb.doc(`users/${ALICE_UID}/settings/preferences`).set(validSettingsPayload()));
});

test("Owner can create, read, update, list, and delete saved themes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const updated = new Date(Date.now() - 2000);
  const ref = aliceDb.collection("users").doc(ALICE_UID).collection("themes").doc("theme_01");

  await assertSucceeds(ref.set(validThemePayload(created)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("themes").orderBy("updatedAt", "desc").get()
  );

  await assertSucceeds(
    ref.update({
      name: "Prism Actualizado",
      iconPackId: "kyoto",
      updatedAt: updated,
    })
  );

  // Immutable createdAt cannot change
  await assertFails(
    ref.update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Unexpected extra @DocumentId field rejected on create
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/themes/theme_02`).set({
      ...validThemePayload(created),
      id: "theme_02",
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/themes/theme_03`).set(validThemePayload(new Date(Date.now() + 60000)))
  );

  // Invalid numeric bounds rejected
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/themes/theme_04`).set({
      ...validThemePayload(created),
      speed: 9.9,
    })
  );

  await assertSucceeds(ref.delete());
});

test("Owner can manage favorites with strict ID match and no updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const favRef = aliceDb.doc(`users/${ALICE_UID}/favorites/theme_prism`);
  const now = new Date(Date.now() - 3000);

  await assertSucceeds(favRef.set({ themeId: "theme_prism", createdAt: now }));
  await assertSucceeds(aliceDb.collection(`users/${ALICE_UID}/favorites`).get());
  await assertFails(favRef.update({ themeId: "theme_dune" }));
  await assertFails(
    aliceDb.doc(`users/${ALICE_UID}/favorites/theme_dune`).set({ themeId: "theme_wrong", createdAt: now })
  );
  await assertSucceeds(favRef.delete());
});

test("Owner can read and write settings/preferences strictly", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const prefsRef = aliceDb.doc(`users/${ALICE_UID}/settings/preferences`);

  await assertSucceeds(prefsRef.set(validSettingsPayload()));
  await assertSucceeds(prefsRef.get());
  await assertFails(aliceDb.collection(`users/${ALICE_UID}/settings`).get());
  await assertFails(aliceDb.doc(`users/${ALICE_UID}/settings/other`).set(validSettingsPayload()));
  await assertFails(prefsRef.set({ ...validSettingsPayload(), liveFpsCap: 120 }));
  await assertFails(prefsRef.set({ ...validSettingsPayload(), soundPack: "UNKNOWN" }));
});

test("Cross-user access is strictly denied across all subcollections", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.doc(`users/${BOB_UID}/themes/bob_t1`).set(validThemePayload());
    await db.doc(`users/${BOB_UID}/favorites/theme_prism`).set({
      themeId: "theme_prism",
      createdAt: new Date(Date.now() - 4000),
    });
    await db.doc(`users/${BOB_UID}/settings/preferences`).set(validSettingsPayload());
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.doc(`users/${BOB_UID}/themes/bob_t1`).get());
  await assertFails(aliceDb.collection(`users/${BOB_UID}/themes`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/themes/bob_t1`).update({ name: "Hijacked" }));
  await assertFails(aliceDb.doc(`users/${BOB_UID}/themes/bob_t1`).delete());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/favorites/theme_prism`).get());
  await assertFails(aliceDb.doc(`users/${BOB_UID}/settings/preferences`).get());
});

test("Root catch-all denies arbitrary paths", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.doc("public/config").get());
  await assertFails(aliceDb.doc("public/config").set({ hack: true }));
});
