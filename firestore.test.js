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
const ADMIN_UID = "owner_admin_uid";
const TEAM_UID = "team_editor_uid";
const ADMIN_EMAIL = "mk68990867@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated users cannot read or write orders, profiles, or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("orders").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("contact_messages").get());
  await assertFails(unauthDb.collection("pro_subscriptions").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("app_config").doc("pro_support").get());
});

test("User profile create, free video one-way ratchet, and PII isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const t = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Creator",
      email: "alice@example.com",
      firstVideoUsed: false,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Cross-user read denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // One-way ratchet false -> true succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      firstVideoUsed: true,
      updatedAt: pastDate(1000),
    })
  );

  // Resetting true -> false denied
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      firstVideoUsed: false,
      updatedAt: pastDate(500),
    })
  );
});

test("Orders enforce exact pricing, first free video eligibility, and admin-only remarks/delivery updates", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false }).firestore();
  const t = pastDate();

  // Seed Alice profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice",
      email: "alice@example.com",
      firstVideoUsed: false,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Valid FREE first video order
  await assertSucceeds(
    aliceDb.collection("orders").doc("order_free_1").set({
      userId: ALICE_UID,
      clientName: "Alice",
      clientEmail: "alice@example.com",
      videoType: "SHORT",
      priceTier: "FIRST_FREE",
      amountUsd: 0,
      videoLink: "https://drive.google.com/file/d/abc123",
      details: "Fast paced highlight reel with captions.",
      paymentMethod: "GOOGLE_PAY",
      paymentRef: "",
      paymentStatus: "FREE_CLAIM",
      status: "PENDING",
      deliveryTime: "",
      teamRemarks: "",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Reject price tampering ($0 on SHORT_2)
  await assertFails(
    aliceDb.collection("orders").doc("order_bad_price").set({
      userId: ALICE_UID,
      clientName: "Alice",
      clientEmail: "alice@example.com",
      videoType: "SHORT",
      priceTier: "SHORT_2",
      amountUsd: 0,
      videoLink: "https://drive.google.com/file/d/bad",
      details: "Attempting tampered price.",
      paymentMethod: "GOOGLE_PAY",
      paymentRef: "GP123",
      paymentStatus: "PAID_SUBMITTED",
      status: "PENDING",
      deliveryTime: "",
      teamRemarks: "",
      createdAt: t,
      updatedAt: t,
    })
  );

  // Reject @DocumentId `id` field in payload
  await assertFails(
    aliceDb.collection("orders").doc("order_extra_id").set({
      id: "order_extra_id",
      userId: ALICE_UID,
      clientName: "Alice",
      clientEmail: "alice@example.com",
      videoType: "GAMING",
      priceTier: "LONG_6",
      amountUsd: 6,
      videoLink: "https://drive.google.com/file/d/extra",
      details: "Montage with extra id key.",
      paymentMethod: "GOOGLE_PAY",
      paymentRef: "GP999",
      paymentStatus: "PAID_SUBMITTED",
      status: "PENDING",
      deliveryTime: "",
      teamRemarks: "",
      createdAt: t,
      updatedAt: t,
    })
  );

  // User cannot write deliveryTime or teamRemarks
  await assertFails(
    aliceDb.collection("orders").doc("order_free_1").update({
      deliveryTime: "10 Minutes",
      teamRemarks: "Self-approved",
      updatedAt: pastDate(1000),
    })
  );

  // Unverified admin email spoof rejected
  await assertFails(
    spoofDb.collection("orders").doc("order_free_1").update({
      status: "COMPLETED",
      updatedAt: pastDate(1000),
    })
  );

  // Cross-user read & unfiltered query rejected
  await assertFails(bobDb.collection("orders").doc("order_free_1").get());
  await assertFails(aliceDb.collection("orders").get());

  // Filtered owner query succeeds
  await assertSucceeds(
    aliceDb.collection("orders").where("userId", "==", ALICE_UID).get()
  );

  // Admin can list all and update status, deliveryTime, teamRemarks
  await assertSucceeds(adminDb.collection("orders").get());
  await assertSucceeds(
    adminDb.collection("orders").doc("order_free_1").update({
      status: "IN_PROGRESS",
      deliveryTime: "24 Hours",
      teamRemarks: "Cutting timeline and adding synced SFX.",
      updatedAt: pastDate(1000),
    })
  );
});

test("Pro subscription unlocks protected support email and allowlisted team admin works", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const teamDb = testEnv.authenticatedContext(TEAM_UID, { email: "editor@team.com", email_verified: true }).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const t = pastDate();

  // Admin seeds pro_support email
  await assertSucceeds(
    adminDb.collection("app_config").doc("pro_support").set({
      urgentEmail: ADMIN_EMAIL,
      slaNote: "Priority response under 2 hours",
      updatedAt: t,
    })
  );

  // Non-pro user cannot read pro_support email
  await assertFails(aliceDb.collection("app_config").doc("pro_support").get());

  // Alice purchases Monthly Pro plan
  await assertSucceeds(
    aliceDb.collection("pro_subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      userName: "Alice",
      userEmail: "alice@example.com",
      planType: "MONTHLY",
      priceDisplay: "$5.99/month",
      paymentMethod: "GOOGLE_PAY",
      paymentRef: "GP-PRO-100",
      planStatus: "ACTIVE",
      prioritySupport: true,
      createdAt: t,
      updatedAt: t,
    })
  );

  // Active Pro user CAN now read pro_support urgent email
  await assertSucceeds(aliceDb.collection("app_config").doc("pro_support").get());

  // Owner adds team editor UID to /admins
  await assertSucceeds(
    adminDb.collection("admins").doc(TEAM_UID).set({
      adminUid: TEAM_UID,
      label: "Lead Editor",
      addedBy: ADMIN_UID,
      createdAt: t,
    })
  );

  // Allowlisted teammate can list pro_subscriptions and contact_messages
  await assertSucceeds(teamDb.collection("pro_subscriptions").get());
  await assertSucceeds(teamDb.collection("contact_messages").get());
});
