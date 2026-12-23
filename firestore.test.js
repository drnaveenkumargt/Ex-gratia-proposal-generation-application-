const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "officer_alice_123";
const BOB_UID = "officer_bob_456";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

function buildProposalPayload(uid, overrides = {}) {
  const ts = new Date(Date.now() - 5000);
  return {
    userId: uid,
    schemeType: "SHEEP_GOAT",
    beneficiaryName: "ಮಂಜಪ್ಪ ಸಿ",
    village: "ನೆಲಹೊನ್ನೆ",
    category: "SC",
    valuationAmount: 7500,
    proposalDate: "22-12-2026",
    officer: {
      institutionName: "ಪಶು ಚಿಕಿತ್ಸಾಲಯ, ಕುಂದೂರು",
      institutionTaluk: "ಹೊನ್ನಾಳಿ",
      institutionDistrict: "ದಾವಣಗೆರೆ",
      vetOfficerName: "Dr. Naveenkumar G T, BVSc & AH",
      vetOfficerKvc: "KVC-4065",
      vetOfficerMobile: "9886418906",
      financialYear: "2026-27",
    },
    beneficiary: {
      title: "ಶ್ರೀ",
      relationPrefix: "ಬಿನ್",
      fatherSpouseName: "ಚಂದ್ರಪ್ಪ",
      taluk: "ಹೊನ್ನಾಳಿ",
      district: "ದಾವಣಗೆರೆ",
      assemblyConstituency: "ಹೊನ್ನಾಳಿ",
      pinCode: "577219",
      mobileNumber: "9964793160",
      aadhaarNumber: "851068986352",
      fruitsId: "FID1405000038176",
    },
    bank: {
      bankName: "Karnataka Gramin Bank",
      bankBranch: "Kumbalur",
      accountNumber: "10892101003606",
      ifscCode: "PKGB0010892",
      ridNumber: "",
    },
    incident: {
      dateOfDeath: "05-05-2026",
      placeOfDeath: "ನೆಲಹೊನ್ನೆ",
      timeOfDeath: "08:30",
      postmortemDate: "05-05-2026",
      postmortemPlace: "ನೆಲಹೊನ್ನೆ",
      postmortemTime: "10:15",
      causeOfDeath: "Acute Pneumonia",
      animalCount: 1,
      lambCount3To6: 0,
      adultCountAbove6: 1,
      speciesBreed: "ಕುರಿ (Local)",
      sex: "ಹೆಣ್ಣು",
      age: "14 ತಿಂಗಳು",
      identificationMarks: "White coat, brown ears",
      earTagNumber: "",
      estimatedMarketValue: 7500,
      valuationAmountKannada: "ಏಳು ಸಾವಿರದ ಐದು ನೂರು ರೂಪಾಯಿಗಳು",
    },
    flags: {
      firAttached: false,
      compensationElsewhere: false,
      compensationElsewhereDetails: "",
      notInsuredConfirmed: true,
      noEarTagDeclaration: true,
      bharatPashudhanVerified: false,
      ahvsFormat10Filled: false,
      labReportAttached: false,
      otherDetails: "",
    },
    postmortem: {
      generalCondition: "Fair body condition",
      externalExam: "No external injury",
      internalExam: "Congested lungs",
      opinion: "Acute Pneumonia",
      beforePmLat: 14.23456,
      beforePmLon: 75.65432,
      beforePmTime: "05-05-2026 10:05:00",
      afterPmLat: 14.23456,
      afterPmLon: 75.65432,
      afterPmTime: "05-05-2026 10:35:00",
    },
    mediaFlags: {
      hasBeforePmPhoto: true,
      hasAfterPmPhoto: true,
      hasPassbookPhoto: false,
      hasAadhaarPhoto: false,
      hasCasteCertPhoto: false,
      hasFirPhoto: false,
      hasLabReportPhoto: false,
    },
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

test("Unauthenticated user cannot read or write proposals", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("proposals").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("proposals")
      .doc("prop_1")
      .set(buildProposalPayload(ALICE_UID))
  );
});

test("Owner can create, list, read, partially update, and delete own proposal", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const ref = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("proposals")
    .doc("prop_101");

  await assertSucceeds(ref.set(buildProposalPayload(ALICE_UID)));
  await assertSucceeds(ref.get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("proposals").get()
  );
  await assertSucceeds(
    ref.update({
      valuationAmount: 15000,
      updatedAt: new Date(Date.now() - 1000),
    })
  );
  await assertSucceeds(ref.delete());
});

test("Cross-user access to proposals and attachments is denied", async () => {
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("proposals")
      .doc("bob_prop_1")
      .set(buildProposalPayload(BOB_UID));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRef = aliceDb
    .collection("users")
    .doc(BOB_UID)
    .collection("proposals")
    .doc("bob_prop_1");
  await assertFails(bobRef.get());
  await assertFails(bobRef.update({ beneficiaryName: "Hijacked" }));
  await assertFails(bobRef.delete());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("proposals").get()
  );
});

test("Rejects ghost fields, invalid scheme, future timestamp, and immutable createdAt change", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("proposals");

  await assertFails(
    col.doc("bad_ghost").set(buildProposalPayload(ALICE_UID, { isAdmin: true }))
  );
  await assertFails(
    col.doc("bad_scheme").set(buildProposalPayload(ALICE_UID, { schemeType: "HORSE" }))
  );
  await assertFails(
    col.doc("bad_id_field").set(buildProposalPayload(ALICE_UID, { id: "bad_id_field" }))
  );
  await assertFails(
    col
      .doc("bad_future_ts")
      .set(buildProposalPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 60000) }))
  );

  await assertSucceeds(col.doc("prop_immut").set(buildProposalPayload(ALICE_UID)));
  await assertFails(
    col.doc("prop_immut").update({
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can upload valid compressed attachment; mismatched doc id rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const attRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("proposals")
    .doc("prop_att_1")
    .collection("attachments")
    .doc("before_pm");

  const ts = new Date(Date.now() - 2000);
  await assertSucceeds(
    attRef.set({
      userId: ALICE_UID,
      attachmentType: "before_pm",
      mimeType: "image/jpeg",
      base64Data: "AAAAABBBBBCCCCCDDDDDEEEEE",
      latitude: 14.23456,
      longitude: 75.65432,
      capturedAt: "22-12-2026 10:15:00",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertFails(
    attRef.set({
      userId: ALICE_UID,
      attachmentType: "after_pm",
      mimeType: "image/jpeg",
      base64Data: "AAAAABBBBBCCCCCDDDDDEEEEE",
      createdAt: ts,
      updatedAt: ts,
    })
  );
});
