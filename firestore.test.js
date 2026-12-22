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

function makePastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

function makeProfilePayload(uid, overrides = {}) {
  const ts = makePastDate(10000);
  return {
    userId: uid,
    displayName: "Aarav Mehta",
    handle: "@aarav_jhalak",
    bio: "Short video creator",
    photoUrl: "https://example.com/avatar.jpg",
    followersCount: 1240,
    followingBaseCount: 18,
    baseLikesReceived: 8420,
    postsCount: 0,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeUserPostPayload(uid, overrides = {}) {
  const ts = makePastDate(10000);
  return {
    userId: uid,
    localPostId: 7,
    creatorName: "Aarav Mehta",
    creatorHandle: "@aarav_jhalak",
    caption: "Mumbai rain dance clip!",
    hashtags: "#Dance #Mumbai",
    category: "डांस",
    soundTitle: "Night Beat (Remix)",
    artworkKey: "dance",
    videoUri: false,
    durationSeconds: 20,
    likesCount: 1,
    commentsCount: 0,
    bookmarksCount: 0,
    sharesCount: 0,
    viewsCount: 12,
    createdAt: ts,
    updatedAt: ts,
    ...overrides,
  };
}

function makeBlockedPayload(uid, overrides = {}) {
  return {
    userId: uid,
    creatorHandle: "@spam_creator",
    creatorName: "Spam Creator",
    createdAt: makePastDate(5000),
    ...overrides,
  };
}

function makeReportPayload(uid, overrides = {}) {
  return {
    reporterId: uid,
    targetType: "video",
    targetPostId: 2,
    targetHandle: "@swad_ki_gali",
    targetCaption: "Masala chaat clip",
    reason: "spam",
    details: "Looks like repeated spam",
    status: "pending",
    createdAt: makePastDate(5000),
    ...overrides,
  };
}

// --- Unauthenticated ---

test("Unauthenticated user cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("userPosts").limit(20).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("blockedUsers").limit(50).get());
  await assertFails(unauthDb.collection("reports").limit(20).get());
  await assertFails(unauthDb.collection("reports").doc("rep_1").set(makeReportPayload(ALICE_UID)));
});

// --- /users/{userId} ---

test("User profile: owner CRUD succeeds; handle prefix, counter bounds, ghost fields, cross-user enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Backwards-compatible profile without optional postsCount
  const legacyProfile = makeProfilePayload(ALICE_UID);
  delete legacyProfile.postsCount;
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(legacyProfile));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").limit(10).get());

  // Partial update mirrors Kotlin updateProfile()
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Aarav Studio",
      handle: "@aarav_studio",
      bio: "Updated bio text",
      updatedAt: makePastDate(1000),
    })
  );

  // Reject handle without '@' prefix
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      handle: "aarav_no_at",
      updatedAt: makePastDate(500),
    })
  );

  // Reject counter exceeding upper bound
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      followersCount: 1000000001,
      updatedAt: makePastDate(500),
    })
  );

  // Reject ghost field, @DocumentId id, future timestamp, immutable createdAt/userId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ isAdmin: true, updatedAt: makePastDate(500) })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ createdAt: makePastDate(500), updatedAt: makePastDate(500) })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({ userId: BOB_UID, updatedAt: makePastDate(500) })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).delete()
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID, { id: ALICE_UID }))
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID, { createdAt: new Date(Date.now() + 60000) }))
  );
});

test("User profile age verification: 13+ enforced, underage/missing birthYear rejected, immutable once verified", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const currentYear = new Date().getUTCFullYear();
  const profileRef = aliceDb.collection("users").doc(ALICE_UID);

  // Creating profile with ageVerified: false (no birthYear yet) succeeds
  await assertSucceeds(profileRef.set(makeProfilePayload(ALICE_UID, { ageVerified: false })));

  // Reject setting ageVerified: true without birthYear
  await assertFails(
    profileRef.update({
      ageVerified: true,
      ageVerifiedAt: makePastDate(500),
      updatedAt: makePastDate(500),
    })
  );

  // Reject underage birthYear (< 13 years old)
  await assertFails(
    profileRef.update({
      birthYear: currentYear - 10,
      ageVerified: true,
      ageVerifiedAt: makePastDate(500),
      updatedAt: makePastDate(500),
    })
  );

  // Reject unrealistic birthYear (< 1900)
  await assertFails(
    profileRef.update({
      birthYear: 1899,
      ageVerified: true,
      ageVerifiedAt: makePastDate(500),
      updatedAt: makePastDate(500),
    })
  );

  // Valid 13+ birthYear succeeds (mirrors saveAgeVerification)
  const verifiedYear = currentYear - 20;
  await assertSucceeds(
    profileRef.update({
      birthYear: verifiedYear,
      ageVerified: true,
      ageVerifiedAt: makePastDate(1000),
      updatedAt: makePastDate(1000),
    })
  );

  // Normal profile edits still succeed after verification
  await assertSucceeds(
    profileRef.update({
      displayName: "Aarav Verified",
      handle: "@aarav_verified",
      bio: "Verified creator",
      updatedAt: makePastDate(500),
    })
  );

  // Reject reverting ageVerified or tampering with birthYear once verified
  await assertFails(
    profileRef.update({
      ageVerified: false,
      updatedAt: makePastDate(500),
    })
  );
  await assertFails(
    profileRef.update({
      birthYear: currentYear - 25,
      updatedAt: makePastDate(500),
    })
  );

  // Creating a profile directly with ageVerified: true and underage birthYear fails
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set(
      makeProfilePayload(BOB_UID, {
        ageVerified: true,
        birthYear: currentYear - 12,
        ageVerifiedAt: makePastDate(500),
      })
    )
  );
});

// --- /users/{userId}/userPosts/{postId} (bounded queries, composite query shape & WriteBatch) ---

test("User posts: bounded ordered queries & atomic WriteBatch with postsCount succeed; unbounded/oversized fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(makeProfilePayload(ALICE_UID)));

  // Atomic WriteBatch mirroring createUserPostWithCount()
  const batch = aliceDb.batch();
  batch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").doc("post_7"),
    makeUserPostPayload(ALICE_UID)
  );
  batch.update(aliceDb.collection("users").doc(ALICE_UID), {
    postsCount: 1,
    updatedAt: makePastDate(1000),
  });
  await assertSucceeds(batch.commit());

  // Bounded ordered list queries succeed (matches observeUserPosts & batch delete)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts")
      .where("category", "==", "डांस")
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").limit(100).get()
  );

  // Unbounded list & limit > 100 MUST fail
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").limit(101).get()
  );

  // Reject cross-user access & invalid handle/localPostId mutation
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("userPosts").limit(20).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("userPosts").doc("post_7").delete());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").doc("post_7").update({
      localPostId: 99,
      updatedAt: makePastDate(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("userPosts").doc("post_8").set(
      makeUserPostPayload(ALICE_UID, { creatorHandle: "no_at_symbol" })
    )
  );
});

// --- /users/{userId}/blockedUsers/{blockedId} ---

test("Blocked users: immutable create/delete & bounded list enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Bounded empty list succeeds; unbounded list fails
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers")
      .orderBy("createdAt", "desc")
      .limit(50)
      .get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").limit(101).get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").doc("spam_creator").set(makeBlockedPayload(ALICE_UID))
  );

  // Block records are immutable (update MUST fail)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").doc("spam_creator").update({
      creatorName: "Tampered",
    })
  );

  // Cross-user read/delete fails
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("blockedUsers").limit(50).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("blockedUsers").doc("spam_creator").delete());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").doc("spam_creator").delete()
  );
});

// --- /reports/{reportId} (bounded composite query & atomic report+block WriteBatch) ---

test("Reports: atomic report+block WriteBatch, bounded filtered query succeed; unbounded/update/cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Atomic WriteBatch mirroring reportAndBlockCreator()
  const batch = aliceDb.batch();
  batch.set(aliceDb.collection("reports").doc("rep_alice_1"), makeReportPayload(ALICE_UID));
  batch.set(
    aliceDb.collection("users").doc(ALICE_UID).collection("blockedUsers").doc("swad_ki_gali"),
    makeBlockedPayload(ALICE_UID, { creatorHandle: "@swad_ki_gali", creatorName: "Swad Ki Gali" })
  );
  await assertSucceeds(batch.commit());

  // Bounded filtered queries matching observeMyReports() and deleteAccountAndCloudData()
  await assertSucceeds(
    aliceDb.collection("reports")
      .where("reporterId", "==", ALICE_UID)
      .orderBy("createdAt", "desc")
      .limit(20)
      .get()
  );
  await assertSucceeds(
    aliceDb.collection("reports")
      .where("reporterId", "==", ALICE_UID)
      .limit(100)
      .get()
  );

  // Unfiltered, unbounded, or oversized queries MUST fail
  await assertFails(aliceDb.collection("reports").limit(20).get());
  await assertFails(aliceDb.collection("reports").where("reporterId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("reports").where("reporterId", "==", ALICE_UID).limit(101).get());

  // Immutable reports & spoofing rejected
  await assertFails(aliceDb.collection("reports").doc("rep_alice_1").update({ status: "resolved" }));
  await assertFails(aliceDb.collection("reports").doc("rep_spoof").set(makeReportPayload(BOB_UID)));
  await assertFails(aliceDb.collection("reports").doc("rep_bad_reason").set(makeReportPayload(ALICE_UID, { reason: "unknown" })));
  await assertFails(aliceDb.collection("reports").doc("rep_bad_status").set(makeReportPayload(ALICE_UID, { status: "approved" })));

  // Cross-user isolation
  await assertFails(bobDb.collection("reports").doc("rep_alice_1").get());
  await assertFails(bobDb.collection("reports").where("reporterId", "==", ALICE_UID).limit(20).get());
  await assertFails(bobDb.collection("reports").doc("rep_alice_1").delete());

  // Owner can delete own report during account deletion
  await assertSucceeds(aliceDb.collection("reports").doc("rep_alice_1").delete());
});
