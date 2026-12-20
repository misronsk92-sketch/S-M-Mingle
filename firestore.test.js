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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastDate(offsetMs = 2000) {
  return new Date(Date.now() - offsetMs);
}

function makeUserDoc(uid, overrides = {}) {
  const now = pastDate(5000);
  return {
    userId: uid,
    displayName: "Sabbir Rahman",
    handle: "@sabbir.mingle",
    bio: "Night-owl builder",
    city: "Dhaka, Bangladesh",
    initials: "SR",
    avatarColorHex: 0xFF2563EB,
    privacyMode: "PUBLIC",
    viralBadgeAwarded: false,
    friendsCount: 0,
    postsCount: 0,
    reelsCount: 0,
    viewsCount: 0,
    likesCount: 0,
    commentsCount: 0,
    storyViewsCount: 0,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated requests fail across all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").get());
  await assertFails(unauthDb.collection("posts").get());
  await assertFails(unauthDb.collection("stories").get());
  await assertFails(unauthDb.collection("chats").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(makeUserDoc(ALICE_UID)));
});

test("User profile creation, privacy update, cross-user isolation & anti-cheat Viral Badge rule", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  // Cannot create user with viralBadgeAwarded = true directly
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserDoc(ALICE_UID, { viralBadgeAwarded: true }))
  );

  // Valid create succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserDoc(ALICE_UID))
  );

  // Bob cannot read or modify Alice's user doc
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hacked", updatedAt: pastDate(500) })
  );

  // Alice can update Profile Design & Privacy Mode
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Sabbir Updated",
      bio: "Updated dark blue bio",
      privacyMode: "PRIVATE",
      updatedAt: pastDate(500),
    })
  );

  // Alice CANNOT unlock Viral Badge when stats are below Level 3 targets
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      viralBadgeAwarded: true,
      updatedAt: pastDate(500),
    })
  );

  // When real Level 3 stats exist in DB, unlocking Viral Badge succeeds
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("users").doc(ALICE_UID).update({
      friendsCount: 10000,
      viewsCount: 50000,
      likesCount: 5000,
      commentsCount: 2000,
    });
  });
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      viralBadgeAwarded: true,
      updatedAt: pastDate(200),
    })
  );
});

test("User subcollections (friends, friendRequests, blocked) are strictly owner-isolated", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = pastDate(1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("friends").doc(BOB_UID).set({
      userId: ALICE_UID,
      friendUid: BOB_UID,
      name: "Bob Friend",
      handle: "@bob",
      bio: "Kotlin dev",
      initials: "BF",
      avatarColorHex: 0xFF1D4ED8,
      presence: "ONLINE",
      mutualFriends: 5,
      distanceLabel: "Online",
      supportsNearbyMesh: false,
      createdAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("blocked").doc(CHARLIE_UID).set({
      userId: ALICE_UID,
      blockedUid: CHARLIE_UID,
      blockedName: "Charlie",
      blockedHandle: "@charlie",
      blockedInitials: "CH",
      avatarColorHex: 0xFF2563EB,
      blockedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("friends").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("blocked").get());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("blocked").doc(CHARLIE_UID).delete());
});

test("Posts privacy (PRIVATE vs PUBLIC), deduplicated likes/views, and query alignment", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const now = pastDate(3000);

  // Alice creates a PRIVATE post visible only to Alice & friend Bob
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_priv_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorHandle: "@alice",
      authorInitials: "AL",
      avatarColorHex: 0xFF2563EB,
      transportTag: "Online Cloud",
      content: "Private friends-only post",
      videoFlag: false,
      postType: "POST",
      visibility: "PRIVATE",
      friendViewerUids: [BOB_UID],
      likeCount: 0,
      viewCount: 0,
      commentCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unfiltered query on /posts fails
  await assertFails(charlieDb.collection("posts").get());

  // Charlie cannot read Alice's PRIVATE post
  await assertFails(charlieDb.collection("posts").doc("post_priv_1").get());

  // Bob can query posts where he is in friendViewerUids and read post_priv_1
  await assertSucceeds(bobDb.collection("posts").where("friendViewerUids", "array-contains", BOB_UID).get());
  await assertSucceeds(bobDb.collection("posts").doc("post_priv_1").get());

  // Bob atomically likes post_priv_1 (batch create likes/{bob} + likeCount + 1)
  const likeBatch = bobDb.batch();
  likeBatch.set(bobDb.collection("posts").doc("post_priv_1").collection("likes").doc(BOB_UID), {
    viewerUid: BOB_UID,
    postAuthorId: ALICE_UID,
    createdAt: pastDate(500),
  });
  likeBatch.update(bobDb.collection("posts").doc("post_priv_1"), {
    likeCount: 1,
    updatedAt: pastDate(500),
  });
  await assertSucceeds(likeBatch.commit());

  // Bob cannot inflate likeCount without creating a new likes/{bob} (duplicate like fails!)
  await assertFails(
    bobDb.collection("posts").doc("post_priv_1").update({
      likeCount: 99,
      updatedAt: pastDate(200),
    })
  );

  // Bob atomically records 1 unique view
  const viewBatch = bobDb.batch();
  viewBatch.set(bobDb.collection("posts").doc("post_priv_1").collection("views").doc(BOB_UID), {
    viewerUid: BOB_UID,
    postAuthorId: ALICE_UID,
    createdAt: pastDate(400),
  });
  viewBatch.update(bobDb.collection("posts").doc("post_priv_1"), {
    viewCount: 1,
    updatedAt: pastDate(400),
  });
  await assertSucceeds(viewBatch.commit());

  // Bob cannot delete or re-increment his view record
  await assertFails(bobDb.collection("posts").doc("post_priv_1").collection("views").doc(BOB_UID).delete());
  await assertFails(
    bobDb.collection("posts").doc("post_priv_1").update({
      viewCount: 5,
      updatedAt: pastDate(100),
    })
  );

  // Comments aligned with visibility queries
  await assertSucceeds(
    bobDb.collection("posts").doc("post_priv_1").collection("comments").doc("c_1").set({
      authorId: BOB_UID,
      authorName: "Bob",
      authorInitials: "BO",
      postAuthorId: ALICE_UID,
      postVisibility: "PRIVATE",
      friendViewerUids: [BOB_UID],
      text: "Great update!",
      createdAt: pastDate(300),
    })
  );
  await assertSucceeds(
    bobDb.collection("posts").doc("post_priv_1").collection("comments")
      .where("friendViewerUids", "array-contains", BOB_UID).get()
  );
});

test("Stories 24h & deduplicated story viewers + Chat blocking enforcement", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const nowMs = Date.now() - 2000;

  await assertSucceeds(
    aliceDb.collection("stories").doc("story_1").set({
      authorId: ALICE_UID,
      authorName: "Alice",
      authorInitials: "AL",
      avatarColorHex: 0xFF2563EB,
      caption: "24h Midnight Story",
      videoFlag: false,
      visibility: "PUBLIC",
      friendViewerUids: [],
      viewCount: 0,
      createdAtMillis: nowMs,
      expiresAtMillis: nowMs + 86400000,
      createdAt: pastDate(1000),
    })
  );

  // Bob records unique story view
  const storyViewBatch = bobDb.batch();
  storyViewBatch.set(bobDb.collection("stories").doc("story_1").collection("viewers").doc(BOB_UID), {
    viewerUid: BOB_UID,
    viewerName: "Bob",
    viewerInitials: "BO",
    storyAuthorId: ALICE_UID,
    storyVisibility: "PUBLIC",
    friendViewerUids: [],
    viewedAt: pastDate(500),
  });
  storyViewBatch.update(bobDb.collection("stories").doc("story_1"), {
    viewCount: 1,
  });
  await assertSucceeds(storyViewBatch.commit());

  // Chat thread + blocking
  await assertSucceeds(
    aliceDb.collection("chats").doc("thread_alice_bob").set({
      ownerUid: ALICE_UID,
      peerUid: BOB_UID,
      participantUids: [ALICE_UID, BOB_UID],
      peerName: "Bob",
      peerHandle: "@bob",
      peerInitials: "BO",
      peerAvatarColorHex: 0xFF1D4ED8,
      peerPresence: "ONLINE",
      supportsNearbyMesh: false,
      threadStatus: "ACTIVE",
      unreadCount: 0,
      lastMessageText: "Hi",
      lastMessageTimeLabel: "Now",
      createdAt: pastDate(2000),
      updatedAt: pastDate(2000),
    })
  );

  // Message succeeds while ACTIVE
  await assertSucceeds(
    bobDb.collection("chats").doc("thread_alice_bob").collection("messages").doc("m_1").set({
      senderId: BOB_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Hello Alice!",
      channel: "ONLINE_CLOUD_RELAY",
      sentAtMillis: Date.now() - 1000,
      createdAt: pastDate(500),
    })
  );

  // Alice blocks chat -> threadStatus = BLOCKED
  await assertSucceeds(
    aliceDb.collection("chats").doc("thread_alice_bob").update({
      threadStatus: "BLOCKED",
      blockedByUid: ALICE_UID,
      updatedAt: pastDate(200),
    })
  );

  // Bob can no longer send messages in blocked thread
  await assertFails(
    bobDb.collection("chats").doc("thread_alice_bob").collection("messages").doc("m_2").set({
      senderId: BOB_UID,
      participantUids: [ALICE_UID, BOB_UID],
      text: "Trying after block",
      channel: "ONLINE_CLOUD_RELAY",
      sentAtMillis: Date.now(),
      createdAt: pastDate(100),
    })
  );
});

test("Exclusive Official Owner access, anti-impersonation, officialFollowers, and self-deletion", async () => {
  const OWNER_UID = "owner_uid_999";
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const unverifiedOwnerDb = testEnv.authenticatedContext("fake_owner", {
    email: "misronsk92@gmail.com",
    email_verified: false,
  }).firestore();
  const ownerDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "misronsk92@gmail.com",
    email_verified: true,
  }).firestore();

  // Normal user cannot impersonate Official Owner displayName or handle
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, { displayName: "S S Mingle Chat Official", handle: "@official_owner" })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, { displayName: "S M Mingle Chat Official", handle: "@fake_handle" })
    )
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set(
      makeUserDoc(ALICE_UID, { handle: "@official_owner" })
    )
  );

  // Normal user can create their own normal profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(makeUserDoc(ALICE_UID))
  );

  // Verified Official Owner CAN create official profile
  await assertSucceeds(
    ownerDb.collection("users").doc(OWNER_UID).set(
      makeUserDoc(OWNER_UID, {
        displayName: "S M Mingle Chat Official",
        handle: "@official_owner",
        initials: "SO",
      })
    )
  );

  // Only verified Official Owner can access /admin/* or list all /users
  await assertFails(aliceDb.collection("admin").doc("statistics").get());
  await assertFails(unverifiedOwnerDb.collection("admin").doc("statistics").get());
  await assertSucceeds(
    ownerDb.collection("admin").doc("statistics").set({ totalUsers: 2 })
  );
  await assertSucceeds(ownerDb.collection("users").get());
  await assertFails(aliceDb.collection("users").get());

  // officialFollowers: Alice can record only her own follow doc, never someone else's
  await assertFails(
    aliceDb.collection("officialFollowers").doc(BOB_UID).set({
      userId: ALICE_UID,
      followedAt: pastDate(500),
    })
  );
  await assertSucceeds(
    aliceDb.collection("officialFollowers").doc(ALICE_UID).set({
      userId: ALICE_UID,
      followedAt: pastDate(500),
    })
  );
  await assertFails(aliceDb.collection("officialFollowers").get());
  await assertSucceeds(ownerDb.collection("officialFollowers").get());

  // Alice can delete her own user doc (Permanent Account Delete), Bob cannot delete Alice's
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).delete());
});

