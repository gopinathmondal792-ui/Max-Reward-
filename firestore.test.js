const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_101";
const BOB_UID = "bob_uid_202";
const ADMIN_UID = "admin_uid_999";
const BOOTSTRAP_ADMIN_EMAIL = "gopinathmondal792@gmail.com";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validUserPayload(uid, email = "alice@example.com") {
  const now = new Date(Date.now() - 2000);
  return {
    userId: uid,
    displayName: "Alice",
    email,
    referralCode: "MAX101",
    coins: 0,
    diamonds: 0,
    lifetimeCoins: 0,
    streakDays: 0,
    lastCheckInDay: "",
    lastChestDay: "",
    spinsRemaining: 5,
    totalSpinsCount: 0,
    totalTasksCompleted: 0,
    completedVideoIds: [],
    completedOfferIds: [],
    claimedPartnerGameIds: [],
    claimedDiamondQuestIds: [],
    accountStatus: "ACTIVE",
    createdAt: now,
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

test("Unauthenticated users are denied across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID)));
  await assertFails(unauthDb.collection("withdrawal_requests").get());
  await assertFails(unauthDb.collection("platform_ledger").get());
  await assertFails(unauthDb.collection("admins").doc(ALICE_UID).get());
});

test("User account creation enforces starter limits, ACTIVE status, and rejects shadow fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  // Reject minting excessive coins on create
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validUserPayload(BOB_UID),
      userId: ALICE_UID,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc("alice_2").set({
      ...validUserPayload("alice_2"),
      userId: ALICE_UID,
      coins: 5000,
    })
  );

  // Reject shadow/ghost field (role/isAdmin)
  await assertFails(
    aliceDb.collection("users").doc("alice_3").set({
      ...validUserPayload("alice_3"),
      userId: ALICE_UID,
      isAdmin: true,
    })
  );
});

test("User PII isolation and partial update invariants", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  // Bob cannot read Alice's PII or list all users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Alice can do a valid reward update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 50,
      lifetimeCoins: 50,
      streakDays: 1,
      lastCheckInDay: "2026-12-13",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice cannot modify accountStatus or createdAt or jump coins by 10,000
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 10000,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 100),
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Transactions subcollection enforces owner/admin rules and immutability", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  const txPayload = {
    userId: ALICE_UID,
    titleEn: "Daily Check-In",
    titleBn: "দৈনিক চেক-ইন",
    titleHi: "दैनिक चेक-इन",
    coinsDelta: 50,
    diamondsDelta: 0,
    txType: "EARNED",
    createdAt: new Date(Date.now() - 1000),
  };

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").set(txPayload)
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").get()
  );

  // Bob cannot read or write Alice's transactions
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("transactions").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_2").set({
      ...txPayload,
      userId: ALICE_UID,
    })
  );

  // Immutable: even Alice cannot edit or delete her transaction
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").update({
      coinsDelta: 5000,
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("transactions").doc("tx_1").delete()
  );
});

test("Withdrawal requests enforce PENDING creation, scoped queries, and Admin-only approval", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  const now = new Date(Date.now() - 1000);
  const reqPayload = {
    userId: ALICE_UID,
    userName: "Alice",
    userEmail: "alice@example.com",
    method: "UPI",
    coinsAmount: 500,
    estimatedValueInr: 5.0,
    destinationId: "alice@upi",
    status: "PENDING",
    createdAt: now,
    updatedAt: now,
  };

  // Alice cannot create an already-APPROVED request
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_bad").set({
      ...reqPayload,
      status: "APPROVED",
    })
  );

  // Valid PENDING withdrawal request succeeds
  await assertSucceeds(
    aliceDb.collection("withdrawal_requests").doc("wd_1").set(reqPayload)
  );

  // Scoped query succeeds; unfiltered query fails for Alice
  await assertSucceeds(
    aliceDb.collection("withdrawal_requests").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(aliceDb.collection("withdrawal_requests").get());

  // Bob cannot read or approve Alice's withdrawal
  await assertFails(bobDb.collection("withdrawal_requests").doc("wd_1").get());
  await assertFails(
    bobDb.collection("withdrawal_requests").doc("wd_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice cannot self-approve her withdrawal
  await assertFails(
    aliceDb.collection("withdrawal_requests").doc("wd_1").update({
      status: "APPROVED",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Spoofed unverified admin email fails
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  await assertFails(spoofedAdminDb.collection("withdrawal_requests").get());

  // Verified Admin can list all requests and approve PENDING -> APPROVED
  await assertSucceeds(adminDb.collection("withdrawal_requests").get());
  await assertSucceeds(
    adminDb.collection("withdrawal_requests").doc("wd_1").update({
      status: "APPROVED",
      adminNote: "Approved payout",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Terminal state lock: once APPROVED, cannot be modified again
  await assertFails(
    adminDb.collection("withdrawal_requests").doc("wd_1").update({
      status: "REJECTED",
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Admin Panel: P&L ledger and User Management are strictly Admin-only", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: BOOTSTRAP_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validUserPayload(ALICE_UID))
  );

  // Admin can bootstrap /admins/{uid}
  await assertSucceeds(
    adminDb.collection("admins").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      email: BOOTSTRAP_ADMIN_EMAIL,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Non-admin cannot create an admin doc or read/write P&L ledger
  await assertFails(
    aliceDb.collection("admins").doc(ALICE_UID).set({
      uid: ALICE_UID,
      email: "alice@example.com",
      createdAt: new Date(Date.now() - 1000),
    })
  );
  await assertFails(aliceDb.collection("platform_ledger").get());
  await assertFails(
    aliceDb.collection("platform_ledger").doc("pnl_1").set({
      title: "Fake Revenue",
      category: "AD_REVENUE",
      entryType: "REVENUE",
      amountUsd: 100.0,
      createdByUid: ALICE_UID,
      createdAt: new Date(Date.now() - 1000),
    })
  );

  // Admin can list users, adjust user balance/status, and add/delete P&L ledger entries
  await assertSucceeds(adminDb.collection("users").get());
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      coins: 900,
      accountStatus: "SUSPENDED",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    adminDb.collection("platform_ledger").doc("pnl_1").set({
      title: "AdMob Daily Revenue",
      category: "AD_REVENUE",
      entryType: "REVENUE",
      amountUsd: 125.5,
      createdByUid: ADMIN_UID,
      createdAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("platform_ledger").get());
  await assertSucceeds(adminDb.collection("platform_ledger").doc("pnl_1").delete());
});
