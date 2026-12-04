const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_president_01";
const BOB_UID = "bob_rival_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validCampaignPayload(uid, overrides = {}) {
  const nowMinus1s = new Date(Date.now() - 1000);
  return {
    userId: uid,
    monthNumber: 1,
    monthLabel: "يناير 2026",
    treasuryMillions: 1850,
    monthlyIncomeMillions: 1020,
    monthlyExpenseMillions: 740,
    soldiersCount: 85000,
    tanksCount: 320,
    militaryReadinessPercent: 72,
    securityPercent: 68,
    stabilityPercent: 62,
    satisfactionPercent: 57,
    peacePercent: 44,
    electricityPercent: 48,
    waterPercent: 61,
    healthPercent: 54,
    educationPercent: 59,
    servicesPercent: 52,
    economyGrowthPercent: 63,
    oilProductionBarrelsK: 65,
    spentMillions: 1.24,
    earnedMillions: 3.8,
    lostMillions: 0.56,
    successRatePercent: 78,
    activeProjectName: "مشروع التنقيب النفطي مع شركة أجنبية",
    activeProjectStopped: false,
    activeExplorationPlan: "شركة أجنبية (قيد المراجعة)",
    campaignStatus: "ACTIVE",
    controlledCityIds: ["aden", "marib", "mukalla", "hadhramaut"],
    contestedCityIds: ["taiz", "hudaydah"],
    opponentCityIds: ["sanaa"],
    builtProjectKeys: [],
    createdAt: nowMinus1s,
    updatedAt: nowMinus1s,
    ...overrides,
  };
}

function validChroniclePayload(uid, campaignId, overrides = {}) {
  return {
    userId: uid,
    campaignId,
    monthNumber: 1,
    monthLabel: "يناير 2026",
    category: "DECISION",
    title: "قرار رئاسي عاجل",
    summary: "تم اعتماد خطة دعم شبكة الكهرباء الوطنية.",
    impactSummary: "الكهرباء +8% • الخزينة -150 مليون",
    createdAt: new Date(Date.now() - 1000),
    ...overrides,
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

test("Unauthenticated user: cannot list, get, or create campaigns or chronicle entries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("campaigns").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_1")
      .set(validCampaignPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_1")
      .collection("chronicle")
      .doc("entry_1")
      .set(validChroniclePayload(ALICE_UID, "camp_1"))
  );
});

test("Authenticated owner: valid Kotlin campaign create, list, partial update, and terminal lock succeed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const campRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("campaigns")
    .doc("camp_1");

  // Create valid campaign
  await assertSucceeds(campRef.set(validCampaignPayload(ALICE_UID)));

  // List query matching Kotlin CampaignRepository.observeCampaigns()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("campaigns").get()
  );

  // Partial update: advance month, trigger crisis, capture city, add project
  await assertSucceeds(
    campRef.update({
      monthNumber: 2,
      monthLabel: "فبراير 2026",
      treasuryMillions: 1930,
      peacePercent: 52,
      pendingCrisisId: "crisis_power_outage",
      controlledCityIds: ["aden", "marib", "mukalla", "hadhramaut", "taiz"],
      contestedCityIds: ["hudaydah"],
      builtProjectKeys: ["aden:port_upgrade"],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Transition campaign to terminal ENDED state
  await assertSucceeds(
    campRef.update({
      peacePercent: 92,
      campaignStatus: "ENDED",
      endingCode: "PEACE_VICTORY",
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Terminal state lock: subsequent updates to ENDED campaign MUST fail
  await assertFails(
    campRef.update({
      treasuryMillions: 2000,
      updatedAt: new Date(Date.now() - 100),
    })
  );
});

test("Security bounds: reject @DocumentId key, ghost fields, future timestamps, invalid percent, and cross-user access", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Reject @DocumentId 'id' inside payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_bad_id")
      .set(validCampaignPayload(ALICE_UID, { id: "camp_bad_id" }))
  );

  // Reject ghost field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_ghost")
      .set(validCampaignPayload(ALICE_UID, { isAdmin: true }))
  );

  // Reject out-of-range percentage
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_pct")
      .set(validCampaignPayload(ALICE_UID, { peacePercent: 140 }))
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_future")
      .set(
        validCampaignPayload(ALICE_UID, {
          createdAt: new Date(Date.now() + 60000),
          updatedAt: new Date(Date.now() + 60000),
        })
      )
  );

  // Create valid Alice campaign and verify Bob cannot read, list, update, or delete
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_alice")
      .set(validCampaignPayload(ALICE_UID))
  );

  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("campaigns").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_alice")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_alice")
      .update({ treasuryMillions: 9999, updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("campaigns")
      .doc("camp_alice")
      .delete()
  );
});

test("Chronicle subcollection: append-only creation requires parent campaign, rejects updates and orphaned entries", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const campRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("campaigns")
    .doc("camp_1");

  // Orphaned chronicle entry without parent campaign must fail
  await assertFails(
    campRef
      .collection("chronicle")
      .doc("entry_orphan")
      .set(validChroniclePayload(ALICE_UID, "camp_1"))
  );

  // Create parent campaign then append chronicle entry
  await assertSucceeds(campRef.set(validCampaignPayload(ALICE_UID)));
  const entryRef = campRef.collection("chronicle").doc("entry_1");
  await assertSucceeds(entryRef.set(validChroniclePayload(ALICE_UID, "camp_1")));

  // List chronicle entries matching Kotlin query
  await assertSucceeds(campRef.collection("chronicle").get());

  // Append-only: updates to chronicle entries must fail
  await assertFails(
    entryRef.update({
      title: "عنوان معدل",
    })
  );

  // Invalid category or mismatched campaignId must fail
  await assertFails(
    campRef
      .collection("chronicle")
      .doc("entry_bad")
      .set(validChroniclePayload(ALICE_UID, "other_camp"))
  );
  await assertFails(
    campRef
      .collection("chronicle")
      .doc("entry_bad_cat")
      .set(validChroniclePayload(ALICE_UID, "camp_1", { category: "HACK" }))
  );
});
