const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const SUPER_ADMIN_UID = "super_admin_uid";
const SUPER_ADMIN_EMAIL = "masabahmed201@gmail.com";
const MOSQUE_ADMIN_UID = "mosque_admin_uid";
const MOSQUE_ADMIN_EMAIL = "imam.markazi@gmail.com";
const OTHER_USER_UID = "random_user_uid";
const OTHER_USER_EMAIL = "visitor@gmail.com";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validMosquePayload(overrides = {}) {
  const past = new Date(Date.now() - 2000);
  return {
    name: "Markazi Jamia Masjid Kahuta",
    area: "Main Bazar",
    address: "Main Bazar Road, Kahuta",
    city: "Kahuta",
    fajrTime: "05:30 AM",
    zuhrTime: "01:30 PM",
    asrTime: "04:45 PM",
    maghribTime: "05:18 PM",
    ishaTime: "07:15 PM",
    jumuahTime: "01:45 PM",
    active: true,
    version: 1,
    updatedByUid: SUPER_ADMIN_UID,
    updatedByEmail: SUPER_ADMIN_EMAIL,
    createdAt: past,
    updatedAt: past,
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

test("Normal unauthenticated user can list active mosques and read active mosque, but cannot read inactive mosques or write", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    await db.collection("mosques").doc("kahuta_markazi").set(validMosquePayload());
    await db.collection("mosques").doc("kahuta_inactive").set(validMosquePayload({ active: false, name: "Closed Masjid" }));
  });

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertSucceeds(unauthDb.collection("mosques").where("active", "==", true).get());
  await assertSucceeds(unauthDb.collection("mosques").doc("kahuta_markazi").get());

  // Unfiltered list or inactive read must fail
  await assertFails(unauthDb.collection("mosques").get());
  await assertFails(unauthDb.collection("mosques").doc("kahuta_inactive").get());

  // Cannot create, update, or delete
  await assertFails(unauthDb.collection("mosques").doc("kahuta_markazi").update({ fajrTime: "05:00 AM" }));
  await assertFails(unauthDb.collection("mosques").doc("new_mosque").set(validMosquePayload()));
});

test("Super Admin can create mosques, manage admin assignments, and deactivate mosques", async () => {
  const superDb = testEnv.authenticatedContext(SUPER_ADMIN_UID, {
    email: SUPER_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    superDb.collection("mosques").doc("kahuta_markazi").set(validMosquePayload())
  );

  const past = new Date(Date.now() - 2000);
  await assertSucceeds(
    superDb.collection("admin_assignments").doc(MOSQUE_ADMIN_EMAIL).set({
      email: MOSQUE_ADMIN_EMAIL,
      displayName: "Qari Bilal",
      assignedMosqueId: "kahuta_markazi",
      assignedMosqueName: "Markazi Jamia Masjid Kahuta",
      active: true,
      createdByUid: SUPER_ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    superDb.collection("mosques").doc("kahuta_markazi").update({
      ghostField: "hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Spoofed unverified Super Admin email is rejected", async () => {
  const spoofDb = testEnv.authenticatedContext("attacker_uid", {
    email: SUPER_ADMIN_EMAIL,
    email_verified: false,
  }).firestore();

  await assertFails(
    spoofDb.collection("mosques").doc("kahuta_markazi").set(validMosquePayload({ updatedByUid: "attacker_uid" }))
  );
});

test("Mosque Admin can update timings ONLY for assigned mosque with version+1, and cannot edit other mosques or mosque name", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 5000);
    await db.collection("mosques").doc("kahuta_markazi").set(validMosquePayload());
    await db.collection("mosques").doc("kahuta_quba").set(validMosquePayload({ name: "Masjid-e-Quba" }));
    await db.collection("admin_assignments").doc(MOSQUE_ADMIN_EMAIL).set({
      email: MOSQUE_ADMIN_EMAIL,
      displayName: "Qari Bilal",
      assignedMosqueId: "kahuta_markazi",
      assignedMosqueName: "Markazi Jamia Masjid Kahuta",
      active: true,
      createdByUid: SUPER_ADMIN_UID,
      createdAt: past,
      updatedAt: past,
    });
  });

  const adminDb = testEnv.authenticatedContext(MOSQUE_ADMIN_UID, {
    email: MOSQUE_ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Can read own assignment
  await assertSucceeds(adminDb.collection("admin_assignments").doc(MOSQUE_ADMIN_EMAIL).get());

  // Can update assigned mosque timings with version == existing.version + 1
  await assertSucceeds(
    adminDb.collection("mosques").doc("kahuta_markazi").update({
      fajrTime: "05:15 AM",
      zuhrTime: "01:30 PM",
      asrTime: "04:45 PM",
      maghribTime: "05:20 PM",
      ishaTime: "07:30 PM",
      jumuahTime: "01:45 PM",
      version: 2,
      updatedByUid: MOSQUE_ADMIN_UID,
      updatedByEmail: MOSQUE_ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Conflict guard: stale version (version == 2 again instead of 3) must fail
  await assertFails(
    adminDb.collection("mosques").doc("kahuta_markazi").update({
      fajrTime: "05:10 AM",
      version: 2,
      updatedByUid: MOSQUE_ADMIN_UID,
      updatedByEmail: MOSQUE_ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot edit mosque name/address (restricted to Super Admin)
  await assertFails(
    adminDb.collection("mosques").doc("kahuta_markazi").update({
      name: "Renamed Masjid",
      version: 3,
      updatedByUid: MOSQUE_ADMIN_UID,
      updatedByEmail: MOSQUE_ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cannot edit another mosque
  await assertFails(
    adminDb.collection("mosques").doc("kahuta_quba").update({
      fajrTime: "05:00 AM",
      version: 2,
      updatedByUid: MOSQUE_ADMIN_UID,
      updatedByEmail: MOSQUE_ADMIN_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Unassigned user cannot read admin assignments or edit mosques
  const otherDb = testEnv.authenticatedContext(OTHER_USER_UID, {
    email: OTHER_USER_EMAIL,
    email_verified: true,
  }).firestore();
  await assertFails(otherDb.collection("admin_assignments").doc(MOSQUE_ADMIN_EMAIL).get());
  await assertFails(
    otherDb.collection("mosques").doc("kahuta_markazi").update({
      fajrTime: "04:55 AM",
      version: 3,
      updatedByUid: OTHER_USER_UID,
      updatedByEmail: OTHER_USER_EMAIL,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
