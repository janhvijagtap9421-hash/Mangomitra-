const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_nashik_01";
const BOB_UID = "bob_niphad_02";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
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

test("Unauthenticated user cannot read or write any MangoMitra data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("diseaseReports").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      farmerName: "Ramesh Patil",
      village: "Dindori",
      district: "Nashik",
      preferredLanguage: "mr",
      orchardAreaAcres: 4.5,
      mangoVariety: "Kesar",
      orchardAgeYears: 8,
      createdAt: past,
      updatedAt: past,
    })
  );
});

test("Farmer profile create, partial update, shadow field rejection, and cross-user isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);

  // Valid create (no id field)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      farmerName: "Ramesh Patil",
      mobileNumber: "9822012345",
      email: "ramesh@example.com",
      village: "Dindori",
      district: "Nashik",
      preferredLanguage: "mr",
      orchardAreaAcres: 4.5,
      mangoVariety: "Kesar",
      orchardAgeYears: 8,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      orchardAreaAcres: 5.0,
      preferredLanguage: "en",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject Bob reading or updating Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      farmerName: "Bob Hijack",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Disease reports subcollection: valid create/list/delete and isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("diseaseReports").doc("rep_001").set({
      userId: ALICE_UID,
      detectedDisease: "Mango Anthracnose",
      confidence: 0.89,
      uncertain: false,
      plantPart: "Leaf",
      description: "Dark sunken lesions on mango leaf",
      symptoms: ["Dark brown spots", "Leaf tip necrosis"],
      causes: ["Colletotrichum gloeosporioides"],
      prevention: ["Prune dense canopy"],
      treatment: ["Copper Oxychloride 50% WP"],
      precautions: ["Wear gloves and mask"],
      language: "en",
      createdAt: past,
      updatedAt: past,
    })
  );

  // List subcollection (even without extra filter) succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("diseaseReports").get()
  );

  // Reject including @DocumentId `id` inside payload
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("diseaseReports").doc("rep_002").set({
      id: "rep_002",
      userId: ALICE_UID,
      detectedDisease: "Powdery Mildew",
      confidence: 0.8,
      uncertain: false,
      plantPart: "Flower",
      description: "White powdery growth",
      symptoms: ["White powder"],
      causes: ["Oidium mangiferae"],
      prevention: ["Monitor during cool nights"],
      treatment: ["Wettable Sulphur 80% WP"],
      precautions: ["Avoid noon spray"],
      language: "en",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot list or read Alice's disease reports
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("diseaseReports").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("diseaseReports").doc("rep_001").delete()
  );

  // Alice can delete her own report
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("diseaseReports").doc("rep_001").delete()
  );
});

test("Fertilizer plans, pesticide calcs, chat messages, and farming notes CRUD", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 2000);

  // Fertilizer plan without optional soilPh / soilTestSummary
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("fertilizerPlans").doc("fert_1").set({
      userId: ALICE_UID,
      orchardAgeYears: 8,
      variety: "Kesar",
      soilType: "Medium Black",
      orchardAreaAcres: 3.0,
      growthStage: "Post-harvest",
      nutrientSummary: "N: 1000g, P2O5: 500g, K2O: 1000g per tree",
      fertilizerOptions: "FYM 50 kg + Urea + SSP + MOP",
      applicationTiming: "June-July onset of monsoon",
      applicationMethod: "Ring basin method 1.5m from trunk",
      precautions: "Ensure soil moisture before application",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Pesticide calc
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("pesticideCalcs").doc("pest_1").set({
      userId: ALICE_UID,
      targetPestOrDisease: "Powdery Mildew",
      productName: "Wettable Sulphur 80% WP",
      labelDosage: 2.0,
      dosageUnit: "g/L",
      inputMode: "TANK",
      inputQuantity: 200.0,
      requiredPesticideAmount: 400.0,
      requiredPesticideUnit: "g",
      requiredWaterLiters: 200.0,
      explanation: "2.0 g/L x 200 L = 400 g",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Chat message
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("chatMessages").doc("msg_1").set({
      userId: ALICE_UID,
      sender: "user",
      text: "When should I spray for mango hopper in Nashik?",
      language: "en",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Farming note
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("farmingNotes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Flowering check",
      content: "Good mohar emergence on Kesar block A",
      category: "Flowering",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob cannot list any of Alice's subcollections
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("fertilizerPlans").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("pesticideCalcs").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("chatMessages").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("farmingNotes").get());
});
