const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ADMIN_HASH = "6a9fb43ebe277bd8218841047db1a04551d505a2f89c8ed2578da0b2df6bd0db";
const WRONG_HASH = "0000000000000000000000000000000000000000000000000000000000000000";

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

async function seedInitialDatabase() {
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  const batch = db.batch();

  batch.set(db.collection("admin_config").doc("credentials"), {
    username: "Syair",
    passwordHash: ADMIN_HASH,
    createdAt: now,
  });

  batch.set(db.collection("bacaan").doc("maulid_1_dibai"), {
    category: "maulid",
    title: "Maulid Diba'i",
    subtitle: "Al-Imam Abdurrahman Ad-Diba'i",
    orderIndex: 1,
    arabicText: "يَا رَبِّ صَلِّ عَلَى مُحَمَّدٍ",
    latinText: "Ya Robbi sholli 'ala Muhammad",
    translationText: "Ya Tuhan kami, limpahkanlah rahmat kepada Nabi Muhammad",
    attachmentUrl: "",
    attachmentType: "",
    attachmentName: "",
    pendingDelete: false,
    createdAt: now,
    updatedAt: now,
  });

  batch.set(db.collection("majelis_config").doc("settings"), {
    majelisName: "Majelis Ta'lim & Sholawat",
    subtitle: "Kumpulan Maulid, Surah Pilihan & Do'a",
    createdAt: now,
    updatedAt: now,
  });

  await assertSucceeds(batch.commit());
}

test("Initial seed batch succeeds once and blocks duplicate credential overwrite", async () => {
  await seedInitialDatabase();
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  // Regular user cannot read or list admin_config
  await assertFails(db.collection("admin_config").doc("credentials").get());
  await assertFails(db.collection("admin_config").get());

  // Regular user cannot overwrite admin_config
  await assertFails(
    db.collection("admin_config").doc("credentials").set({
      username: "Hacker",
      passwordHash: WRONG_HASH,
      createdAt: now,
    })
  );
});

test("Admin credential verification succeeds only for exact hash match", async () => {
  await seedInitialDatabase();
  const db = testEnv.unauthenticatedContext().firestore();

  await assertSucceeds(db.collection("admin_verify").doc(ADMIN_HASH).get());
  await assertFails(db.collection("admin_verify").doc(WRONG_HASH).get());
  await assertFails(db.collection("admin_verify").get());
});

test("Jamaah can read Majelis config and Bacaan list without login, but cannot mutate them", async () => {
  await seedInitialDatabase();
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(db.collection("majelis_config").doc("settings").get());
  await assertSucceeds(db.collection("bacaan").orderBy("orderIndex").get());
  await assertSucceeds(db.collection("bacaan").doc("maulid_1_dibai").get());

  // Unauthenticated mutation without admin batch gate must fail
  await assertFails(
    db.collection("majelis_config").doc("settings").update({
      majelisName: "Majelis Palsu",
      updatedAt: now,
    })
  );
  await assertFails(
    db.collection("bacaan").doc("custom_item").set({
      category: "maulid",
      title: "Unauthorized Item",
      orderIndex: 10,
      arabicText: "",
      latinText: "",
      translationText: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(db.collection("bacaan").doc("maulid_1_dibai").delete());
});

test("Authorized admin batch writes can create, update, edit Majelis name, and delete items", async () => {
  await seedInitialDatabase();
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);

  // 1. Update Majelis name
  const w1 = "write_majelis_1";
  const b1 = db.batch();
  b1.set(db.collection("admin_writes").doc(w1), {
    token: ADMIN_HASH,
    createdAt: now,
  });
  b1.update(db.collection("majelis_config").doc("settings"), {
    majelisName: "Majelis Nurul Musthofa",
    subtitle: "Malam Jumat",
    lastWriteId: w1,
    updatedAt: now,
  });
  await assertSucceeds(b1.commit());

  // 2. Create new Bacaan item
  const w2 = "write_create_2";
  const b2 = db.batch();
  b2.set(db.collection("admin_writes").doc(w2), {
    token: ADMIN_HASH,
    createdAt: now,
  });
  b2.set(db.collection("bacaan").doc("maulid_custom_2"), {
    category: "maulid",
    title: "Sholawat Busyro",
    subtitle: "Ijazah",
    orderIndex: 7,
    arabicText: "اَللّهُمَّ صَلِّ وَسَلِّمْ عَلَى سَيِّدِنَا مُحَمَّدٍ",
    latinText: "Allahumma sholli wa sallim 'ala Sayyidina Muhammad",
    translationText: "Ya Allah limpahkan sholawat dan salam atas Nabi Muhammad",
    attachmentUrl: "https://firebasestorage.googleapis.com/v0/b/demo/o/test.pdf",
    attachmentType: "pdf",
    attachmentName: "sholawat.pdf",
    pendingDelete: false,
    lastWriteId: w2,
    createdAt: now,
    updatedAt: now,
  });
  await assertSucceeds(b2.commit());

  // 3. Reject invalid attachment scheme (javascript: or http:)
  const wBad = "write_bad_url";
  const bBad = db.batch();
  bBad.set(db.collection("admin_writes").doc(wBad), {
    token: ADMIN_HASH,
    createdAt: now,
  });
  bBad.update(db.collection("bacaan").doc("maulid_custom_2"), {
    attachmentUrl: "javascript:alert(1)",
    lastWriteId: wBad,
    updatedAt: now,
  });
  await assertFails(bBad.commit());

  // 4. Reject extra ghost field or @DocumentId `id` field
  const wGhost = "write_ghost";
  const bGhost = db.batch();
  bGhost.set(db.collection("admin_writes").doc(wGhost), {
    token: ADMIN_HASH,
    createdAt: now,
  });
  bGhost.set(db.collection("bacaan").doc("maulid_ghost"), {
    id: "maulid_ghost",
    category: "maulid",
    title: "Ghost",
    orderIndex: 8,
    arabicText: "",
    latinText: "",
    translationText: "",
    lastWriteId: wGhost,
    createdAt: now,
    updatedAt: now,
  });
  await assertFails(bGhost.commit());

  // 5. Authorized two-step delete
  const w3 = "write_delete_3";
  const b3 = db.batch();
  b3.set(db.collection("admin_writes").doc(w3), {
    token: ADMIN_HASH,
    createdAt: now,
  });
  b3.update(db.collection("bacaan").doc("maulid_custom_2"), {
    pendingDelete: true,
    lastWriteId: w3,
    updatedAt: now,
  });
  await assertSucceeds(b3.commit());
  await assertSucceeds(db.collection("bacaan").doc("maulid_custom_2").delete());
});

test("Reject forged admin write gate token and future timestamps", async () => {
  await seedInitialDatabase();
  const db = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  const future = new Date(Date.now() + 60000);

  const bForged = db.batch();
  bForged.set(db.collection("admin_writes").doc("forged_1"), {
    token: WRONG_HASH,
    createdAt: now,
  });
  bForged.update(db.collection("majelis_config").doc("settings"), {
    majelisName: "Hacked",
    lastWriteId: "forged_1",
    updatedAt: now,
  });
  await assertFails(bForged.commit());

  const bFuture = db.batch();
  bFuture.set(db.collection("admin_writes").doc("future_1"), {
    token: ADMIN_HASH,
    createdAt: future,
  });
  bFuture.update(db.collection("majelis_config").doc("settings"), {
    majelisName: "Future",
    lastWriteId: "future_1",
    updatedAt: future,
  });
  await assertFails(bFuture.commit());
});
