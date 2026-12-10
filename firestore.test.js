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

function validSigilPayload(uid, ts) {
  return {
    userId: uid,
    intent: "I WALK WITH CALM CLARITY",
    reducedLetters: "WLKCHMRTY",
    style: "CHAOSPHERE",
    inkColor: "GOLD",
    seed: 418,
    showOuterRing: true,
    charged: false,
    notes: "Waxing crescent draft",
    createdAt: ts,
    updatedAt: ts,
  };
}

function validServitorPayload(uid, ts, polarity = "BENEVOLENT") {
  return {
    userId: uid,
    name: "Aegis Lantern",
    polarity,
    purpose: "Maintain studio focus and clear distractions.",
    sustenance: "Beeswax candle flame",
    vessel: "Obsidian pocket stone",
    dissolutionTrigger: "Burn sigil card when milestone completes",
    status: "ACTIVE",
    energyLevel: 80,
    feedCount: 1,
    threefoldAcknowledged: true,
    lastLogNote: "Activated in circle",
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user: cannot read or write sigils or servitors", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("sigils").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_1")
      .set(validSigilPayload(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("servitors").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("servitors")
      .doc("serv_1")
      .set(validServitorPayload(ALICE_UID, past))
  );
});

test("Sigils: owner create, list, partial update, delete succeed; ghost fields & future timestamps fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_1")
      .set(validSigilPayload(ALICE_UID, past))
  );

  // Subcollection list without extra filter succeeds for owner
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("sigils").get()
  );

  // Partial update on charged/notes/updatedAt succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_1")
      .update({
        charged: true,
        notes: "Charged via inhibitory gnosis",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject ghost field `id`
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_2")
      .set({
        id: "sigil_2",
        ...validSigilPayload(ALICE_UID, past),
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_3")
      .set(validSigilPayload(ALICE_UID, new Date(Date.now() + 60000)))
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_1")
      .update({
        createdAt: new Date(Date.now() - 500),
        updatedAt: new Date(Date.now() - 500),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("sigil_1")
      .delete()
  );
});

test("Servitors: owner lifecycle (create, feed, dormant, dissolve) & terminal state lock", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 10000);
  const servRef = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("servitors")
    .doc("serv_1");

  // Require threefoldAcknowledged == true
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("servitors")
      .doc("serv_unack")
      .set({
        ...validServitorPayload(ALICE_UID, past),
        threefoldAcknowledged: false,
      })
  );

  await assertSucceeds(servRef.set(validServitorPayload(ALICE_UID, past)));

  // Feed update
  await assertSucceeds(
    servRef.update({
      status: "ACTIVE",
      energyLevel: 100,
      feedCount: 2,
      lastLogNote: "Ritual feeding logged.",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  // Toggle dormant
  await assertSucceeds(
    servRef.update({
      status: "DORMANT",
      lastLogNote: "Placed into dormant standby.",
      updatedAt: new Date(Date.now() - 1500),
    })
  );

  // Dissolve (terminal state) requires energyLevel == 0
  await assertFails(
    servRef.update({
      status: "DISSOLVED",
      energyLevel: 50,
      lastLogNote: "Trying invalid dissolve",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    servRef.update({
      status: "DISSOLVED",
      energyLevel: 0,
      lastLogNote: "Dissolved cleanly.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Once DISSOLVED, further updates must be rejected
  await assertFails(
    servRef.update({
      status: "ACTIVE",
      energyLevel: 50,
      feedCount: 3,
      lastLogNote: "Trying to resurrect",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Cross-user isolation: Bob cannot read or mutate Alice's sigils or servitors", async () => {
  const past = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const adminDb = context.firestore();
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("alice_sigil")
      .set(validSigilPayload(ALICE_UID, past));
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("servitors")
      .doc("alice_serv")
      .set(validServitorPayload(ALICE_UID, past, "MALEVOLENT"));
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("sigils").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sigils")
      .doc("alice_sigil")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("servitors")
      .doc("alice_serv")
      .update({
        status: "DORMANT",
        updatedAt: new Date(Date.now() - 1000),
      })
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("servitors")
      .doc("alice_serv")
      .delete()
  );
});
