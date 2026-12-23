const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_1";
const BOB_UID = "bob_user_2";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserAccount(uid, ts) {
  return {
    userId: uid,
    displayName: "Raihanuzzaman Raihan",
    phoneNumber: "01575880456",
    email: "raihan@example.com",
    gender: "Male",
    birthday: "26 Nov, 2009",
    address: "Jashore, Bangladesh",
    balance: 150.0,
    dataMb: 1263.91,
    minutes: 0.0,
    smsCount: 0,
    telePoints: 250,
    languageCode: "en",
    referralCode: "TT-RAIHAN",
    createdAt: ts,
    updatedAt: ts,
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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write any My Teletalk data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserAccount(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("activePacks").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notifications").get());
});

test("Owner can create, read, and perform allowlisted updates on UserAccount", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);
  const updated = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserAccount(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Listing users collection must be forbidden (PII protection)
  await assertFails(aliceDb.collection("users").get());

  // Profile update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Md. Raihan",
      address: "Dhaka, Bangladesh",
      updatedAt: updated,
    })
  );

  // Language toggle update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "bn",
      updatedAt: updated,
    })
  );

  // Wallet balance update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      balance: 200.0,
      dataMb: 2287.91,
      minutes: 75.0,
      smsCount: 50,
      telePoints: 280,
      updatedAt: updated,
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: updated,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: updated,
      updatedAt: updated,
    })
  );

  // Reject negative balance
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      balance: -10.0,
      updatedAt: updated,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      languageCode: "en",
      updatedAt: new Date(Date.now() + 120000),
    })
  );
});

test("Cross-user access to profiles, transactions, packs, and notifications is denied", async () => {
  const past = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(BOB_UID).set(validUserAccount(BOB_UID, past));
    await db.collection("users").doc(BOB_UID).collection("transactions").doc("tx_1").set({
      userId: BOB_UID,
      type: "RECHARGE",
      title: "Recharge 50 Tk",
      subtitle: "01575880456",
      amount: 50.0,
      pointsDelta: 5,
      targetPhone: "01575880456",
      dataMbDelta: 0.0,
      minutesDelta: 0.0,
      smsDelta: 0,
      validityDays: 0,
      createdAt: past,
    });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).update({ balance: 9999.0, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").get());
  await assertFails(aliceDb.collection("users").doc(BOB_UID).collection("transactions").doc("tx_1").get());
});

test("Owner can manage transactions, activePacks, and notifications per rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 3000);

  // Transactions create & list succeed; update fails (immutable); extra `id` fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_ok").set({
      userId: ALICE_UID,
      type: "OFFER",
      title: "20 GB Internet",
      subtitle: "30 DAY",
      amount: 229.0,
      pointsDelta: 23,
      targetPhone: "01575880456",
      dataMbDelta: 20480.0,
      minutesDelta: 0.0,
      smsDelta: 0,
      validityDays: 30,
      createdAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_ok").update({ amount: 0.0 })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_bad").set({
      id: "tx_bad",
      userId: ALICE_UID,
      type: "OFFER",
      title: "Invalid",
      subtitle: "",
      amount: 10.0,
      pointsDelta: 1,
      targetPhone: "",
      dataMbDelta: 0.0,
      minutesDelta: 0.0,
      smsDelta: 0,
      validityDays: 7,
      createdAt: past,
    })
  );

  // ActivePacks create & list succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("activePacks").doc("pack_1").set({
      userId: ALICE_UID,
      name: "5 GB + 250 Min + 50 SMS",
      category: "Bundle",
      dataMb: 5120.0,
      minutes: 250.0,
      smsCount: 50,
      validityLabel: "7 DAY",
      price: 167.0,
      activatedAt: past,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("activePacks").get());

  // Notifications create, mark seen, list succeed; mutating body fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").set({
      userId: ALICE_UID,
      title: "Welcome to My Teletalk",
      body: "Your cloud-synced telecom hub is ready.",
      category: "SYSTEM",
      seen: false,
      createdAt: past,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({ seen: true })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("notif_1").update({ body: "Tampered" })
  );
});
