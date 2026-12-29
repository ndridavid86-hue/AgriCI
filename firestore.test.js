const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_ci_01";
const BOB_UID = "bob_ci_02";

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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(
    db.collection("posts").where("visibility", "==", "community").get()
  );
  await assertFails(
    db.collection("guide_orders").where("userId", "==", ALICE_UID).get()
  );
});

test("User profile is strictly isolated to its owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      region: "Daloa",
      crops: ["Cacao", "Hévéa"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob cannot read or update Alice's profile
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Pirate",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can partially update her preferences
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      notificationsEnabled: false,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field / shadow update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Alice can store a valid WhatsApp number
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      whatsappNumber: "+2250701020304",
      updatedAt: new Date(Date.now() - 400),
    })
  );

  // Oversized or non-string WhatsApp number is rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      whatsappNumber: "+22501234567890123456789012345",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      whatsappNumber: 2250701020304,
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Create with valid whatsappNumber and multi-profile roles succeeds for Bob
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Awa Koné",
      region: "Bouaké",
      crops: ["Gingembre", "Tomate"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      whatsappNumber: "+2250501020304",
      role: "Producteur",
      roles: ["Producteur", "Acheteur / Grossiste"],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Bob can switch active profile space and manage multiple spaces
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      role: "Acheteur / Grossiste",
      roles: ["Producteur", "Acheteur / Grossiste", "Fournisseur d'intrants"],
      updatedAt: new Date(Date.now() - 100),
    })
  );

  // Reject empty or oversized roles list
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      roles: [],
      updatedAt: new Date(Date.now() - 50),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).update({
      roles: ["A", "B", "C", "D", "E", "F"],
      updatedAt: new Date(Date.now() - 50),
    })
  );
});

test("Community posts enforce ownership, query filters, and controlled interactions", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_cacao_1").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Cacao",
      content: "Comment prévenir la pourriture brune pendant la saison des pluies ?",
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("posts").doc("post_future").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Cacao",
      content: "Date future",
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Aligned filtered list query succeeds; unfiltered list fails
  await assertSucceeds(
    bobDb.collection("posts").where("visibility", "==", "community").get()
  );
  await assertFails(bobDb.collection("posts").get());

  // Bob can like Alice's post and add a comment + increment commentCount
  await assertSucceeds(
    bobDb.collection("posts").doc("post_cacao_1").update({
      likedBy: [BOB_UID],
      likeCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Bob cannot edit Alice's text
  await assertFails(
    bobDb.collection("posts").doc("post_cacao_1").update({
      content: "Modifié sans droit",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Comment creation succeeds when parent post exists
  await assertSucceeds(
    bobDb.collection("posts").doc("post_cacao_1").collection("comments").doc("c_1").set({
      postId: "post_cacao_1",
      authorId: BOB_UID,
      authorName: "Awa Koné",
      authorRegion: "San-Pédro",
      text: "Élaguer les branches basses aide beaucoup à réduire l'humidité.",
      visibility: "community",
      createdAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    bobDb.collection("posts").doc("post_cacao_1").update({
      commentCount: 1,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  await assertSucceeds(
    aliceDb
      .collection("posts")
      .doc("post_cacao_1")
      .collection("comments")
      .where("visibility", "==", "community")
      .get()
  );
});

test("Manual Mobile Money orders cannot self-approve to validated status", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Valid pending order succeeds
  await assertSucceeds(
    aliceDb.collection("guide_orders").doc("ord_001").set({
      userId: ALICE_UID,
      guideId: "guide_cacao_pro",
      guideTitle: "Maîtriser la culture du Cacao",
      amountFcfa: 2500,
      paymentMethod: "wave",
      payerPhone: "0701020304",
      referenceCode: "PC-12345",
      transactionRef: "WV99887766",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Self-approval on create is strictly rejected
  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_hack").set({
      userId: ALICE_UID,
      guideId: "guide_cacao_pro",
      guideTitle: "Maîtriser la culture du Cacao",
      amountFcfa: 2500,
      paymentMethod: "orange_money",
      payerPhone: "0701020304",
      referenceCode: "PC-99999",
      transactionRef: "OM112233",
      status: "validated",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Client cannot update status to validated after creation
  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_001").update({
      status: "validated",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered query succeeds for owner; Bob cannot read Alice's orders
  await assertSucceeds(
    aliceDb.collection("guide_orders").where("userId", "==", ALICE_UID).get()
  );
  await assertFails(
    bobDb.collection("guide_orders").doc("ord_001").get()
  );
  await assertFails(aliceDb.collection("guide_orders").get());
});

test("User notifications are strictly owner-scoped and block fake daily_tip writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Regular user can create member_activity notification
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("act_01").set({
      type: "member_activity",
      title: "Aïcha Diabaté a publié un conseil",
      body: "Belle progression sur nos planches de tomates.",
      readState: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular user CANNOT spoof a daily_tip notification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("fake_tip").set({
      type: "daily_tip",
      title: "Faux conseil",
      body: "Tentative non autorisée.",
      readState: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("notifications").get()
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notifications").doc("act_01").update({
      readState: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Only verified administrator can publish, edit, or delete daily agricultural tips", async () => {
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: false,
  }).firestore();
  const farmerDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "planteur@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Verified admin creates official daily tip
  await assertSucceeds(
    adminDb.collection("daily_tips").doc("tip_day_1").set({
      authorId: "admin_uid",
      title: "Conseil du jour — Tomate",
      body: "Arrosez tôt le matin au pied des plants de tomate pour limiter les maladies foliaires.",
      cropTag: "Tomate",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unverified spoofed email is rejected
  await assertFails(
    spoofDb.collection("daily_tips").doc("tip_spoof").set({
      authorId: "spoof_uid",
      title: "Conseil falsifié",
      body: "Email non vérifié.",
      cropTag: "Cacao",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Regular farmer cannot create, update, or delete daily tips
  await assertFails(
    farmerDb.collection("daily_tips").doc("tip_farmer").set({
      authorId: ALICE_UID,
      title: "Conseil planteur",
      body: "Seul l'admin doit pouvoir publier ici.",
      cropTag: "Gombo",
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    farmerDb.collection("daily_tips").doc("tip_day_1").update({
      title: "Modifié",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(farmerDb.collection("daily_tips").doc("tip_day_1").delete());

  // Regular farmer CAN read filtered community daily tips
  await assertSucceeds(
    farmerDb.collection("daily_tips").where("visibility", "==", "community").get()
  );

  // Admin can update and delete
  await assertSucceeds(
    adminDb.collection("daily_tips").doc("tip_day_1").update({
      title: "Conseil du jour — Tomate et Piment",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(adminDb.collection("daily_tips").doc("tip_day_1").delete());
});

test("Admin can read and list locked user profiles while other members cannot", async () => {
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      region: "Bouaké",
      cityCommune: "Bouaké",
      crops: ["Gingembre"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      whatsappNumber: "+2250701020304",
      phoneNumber: "+2250501020304",
      photoUrl: "data:image/jpeg;base64,/9j/4AAQ",
      role: "Agriculteur",
      profileVisible: false,
      showCity: false,
      showWhatsapp: false,
      showPhone: false,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Other member cannot read or list private /users
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());

  // Verified admin can read and list all private /users even when locked
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(adminDb.collection("users").get());
});

test("public_members is readable by signed-in members and writable only by owner", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  const memberDoc = {
    userId: ALICE_UID,
    displayName: "Kouassi Yao",
    role: "Formateur agricole",
    photoUrl: "data:image/jpeg;base64,/9j/4AAQ",
    profileVisible: false,
    cityCommune: "",
    whatsappNumber: "",
    phoneNumber: "",
    starsCount: 4,
    postsCount: 5,
    commentsCount: 8,
    likesReceived: 12,
    updatedAt: now,
  };

  await assertSucceeds(
    aliceDb.collection("public_members").doc(ALICE_UID).set(memberDoc)
  );
  await assertSucceeds(bobDb.collection("public_members").doc(ALICE_UID).get());
  await assertSucceeds(bobDb.collection("public_members").get());
  await assertFails(
    bobDb.collection("public_members").doc(ALICE_UID).update({
      starsCount: 5,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Posts accept up to 5 photos and 5 videos and reject 6 or more", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);
  const fivePhotos = [
    "data:image/jpeg;base64,a1",
    "data:image/jpeg;base64,a2",
    "data:image/jpeg;base64,a3",
    "data:image/jpeg;base64,a4",
    "data:image/jpeg;base64,a5",
  ];
  const fiveVideos = [
    { label: "v1.mp4", durationSec: 12, localUri: "content://media/1" },
    { label: "v2.mp4", durationSec: 15, localUri: "content://media/2" },
    { label: "v3.mp4", durationSec: 20, localUri: "content://media/3" },
    { label: "v4.mp4", durationSec: 25, localUri: "content://media/4" },
    { label: "v5.mp4", durationSec: 30, localUri: "content://media/5" },
  ];

  await assertSucceeds(
    aliceDb.collection("posts").doc("post_media_ok").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      authorPhotoUrl: "data:image/jpeg;base64,p1",
      authorRole: "Agriculteur",
      cropTag: "Gingembre",
      content: "Récolte de gingembre en photos et vidéos.",
      photoDataList: fivePhotos,
      videoItems: fiveVideos,
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 6 photos rejected
  await assertFails(
    aliceDb.collection("posts").doc("post_media_6p").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Gingembre",
      content: "Trop de photos.",
      photoDataList: [...fivePhotos, "data:image/jpeg;base64,a6"],
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // 6 videos rejected
  await assertFails(
    aliceDb.collection("posts").doc("post_media_6v").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Gingembre",
      content: "Trop de vidéos.",
      videoItems: [
        ...fiveVideos,
        { label: "v6.mp4", durationSec: 35, localUri: "content://media/6" },
      ],
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("guide_orders enforces Wave only on create", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_orange").set({
      userId: ALICE_UID,
      guideId: "guide_gingembre_integral",
      guideTitle: "Grand Manuel",
      amountFcfa: 700,
      paymentMethod: "orange_money",
      payerPhone: "0701020304",
      referenceCode: "PC-11111",
      transactionRef: "OM123456",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_mtn").set({
      userId: ALICE_UID,
      guideId: "guide_gingembre_integral",
      guideTitle: "Grand Manuel",
      amountFcfa: 700,
      paymentMethod: "mtn_momo",
      payerPhone: "0501020304",
      referenceCode: "PC-22222",
      transactionRef: "MTN123456",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("guide_orders").doc("ord_wave_ok").set({
      userId: ALICE_UID,
      guideId: "guide_gingembre_integral",
      guideTitle: "Grand Manuel",
      amountFcfa: 500,
      paymentMethod: "wave",
      payerPhone: "0153317298",
      referenceCode: "PC-33333",
      transactionRef: "WV123456",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("Only verified admin can ban, unban, list banned users, or delete another user", async () => {
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      region: "Daloa",
      crops: ["Cacao"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  // Non-admin and unverified email cannot create or list banned_users or delete Alice
  await assertFails(
    bobDb.collection("banned_users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      reason: "Test non-admin",
      bannedBy: BOB_UID,
      createdAt: now,
    })
  );
  await assertFails(
    spoofDb.collection("banned_users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      reason: "Test spoof",
      bannedBy: "spoof_uid",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("banned_users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).delete());
  await assertFails(spoofDb.collection("users").doc(ALICE_UID).delete());

  // Verified admin CAN ban Alice and list banned_users
  await assertSucceeds(
    adminDb.collection("banned_users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Kouassi Yao",
      reason: "Non-respect de la charte",
      bannedBy: "admin_uid",
      createdAt: now,
    })
  );
  await assertSucceeds(adminDb.collection("banned_users").get());

  // Alice can read her own ban record, Bob cannot
  await assertSucceeds(aliceDb.collection("banned_users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("banned_users").doc(ALICE_UID).get());

  // Banned Alice cannot update profile, create posts, comments, public_members, or orders
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      displayName: "Contournement",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(
    aliceDb.collection("public_members").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Contournement",
      role: "Agriculteur",
      photoUrl: "",
      profileVisible: true,
      cityCommune: "Daloa",
      whatsappNumber: "",
      phoneNumber: "",
      starsCount: 1,
      postsCount: 0,
      commentsCount: 0,
      likesReceived: 0,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("posts").doc("post_banned_try").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Cacao",
      content: "Publication interdite",
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_banned_try").set({
      userId: ALICE_UID,
      guideId: "guide_gingembre_integral",
      guideTitle: "Grand Manuel",
      amountFcfa: 500,
      paymentMethod: "wave",
      payerPhone: "0153317298",
      referenceCode: "PC-77777",
      transactionRef: "WV777777",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Admin can unban Alice and delete Alice's user document
  await assertSucceeds(adminDb.collection("banned_users").doc(ALICE_UID).delete());
  await assertSucceeds(adminDb.collection("users").doc(ALICE_UID).delete());
});

test("12. Verified admin can edit and delete any community post; others are denied", async () => {
  const ADMIN_UID = "admin_uid";
  const ADMIN_EMAIL = "ndridavid86@gmail.com";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_admin", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date(Date.now() - 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("posts").doc("post_alice_edit").set({
      authorId: ALICE_UID,
      authorName: "Kouassi Yao",
      authorRegion: "Daloa",
      cropTag: "Cacao",
      content: "Contenu initial",
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    });
  });

  // Non-admin Bob and unverified email spoof cannot edit or delete Alice's post
  await assertFails(
    bobDb.collection("posts").doc("post_alice_edit").update({
      content: "Piraté par Bob",
      updatedAt: now,
    })
  );
  await assertFails(
    spoofAdminDb.collection("posts").doc("post_alice_edit").update({
      content: "Piraté par faux admin",
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("posts").doc("post_alice_edit").delete());
  await assertFails(spoofAdminDb.collection("posts").doc("post_alice_edit").delete());

  // Author Alice can edit own post
  await assertSucceeds(
    aliceDb.collection("posts").doc("post_alice_edit").update({
      content: "Contenu mis à jour par l'auteur",
      cropTag: "Gingembre",
      updatedAt: now,
    })
  );

  // Verified admin can edit content/cropTag/updatedAt without changing authorId
  await assertSucceeds(
    adminDb.collection("posts").doc("post_alice_edit").update({
      content: "Modifié par l'administrateur",
      cropTag: "Tomate",
      updatedAt: now,
    })
  );

  // Admin cannot hijack immutable authorId
  await assertFails(
    adminDb.collection("posts").doc("post_alice_edit").update({
      authorId: ADMIN_UID,
      updatedAt: now,
    })
  );

  // Verified admin can delete Alice's post
  await assertSucceeds(adminDb.collection("posts").doc("post_alice_edit").delete());
});

test("13. Admin Console collections enforce admin-only access and immutable audit log", async () => {
  const ADMIN_UID = "admin_uid";
  const ADMIN_EMAIL = "ndridavid86@gmail.com";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, {
    email: "alice@example.com",
    email_verified: true,
  }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true,
  }).firestore();
  const now = new Date(Date.now() - 1000);

  // Immutable Audit Log: admin can create/read, nobody can update/delete, ordinary users denied
  await assertFails(
    aliceDb.collection("admin_audit_logs").doc("log_1").set({
      actorUid: ALICE_UID,
      actorEmail: "alice@example.com",
      action: "verify_user",
      targetType: "user",
      targetId: BOB_UID,
      summary: "Tentative non autorisée",
      createdAt: now,
    })
  );
  await assertFails(spoofDb.collection("admin_audit_logs").get());
  await assertSucceeds(
    adminDb.collection("admin_audit_logs").doc("log_1").set({
      actorUid: ADMIN_UID,
      actorEmail: ADMIN_EMAIL,
      action: "verify_user",
      targetType: "user",
      targetId: ALICE_UID,
      summary: "Membre vérifié pour 30 jours",
      createdAt: now,
    })
  );
  await assertSucceeds(adminDb.collection("admin_audit_logs").get());
  await assertFails(
    adminDb.collection("admin_audit_logs").doc("log_1").update({
      summary: "Altération interdite",
    })
  );
  await assertFails(adminDb.collection("admin_audit_logs").doc("log_1").delete());

  // CMS Contents: draft hidden from members; published readable by members; write admin-only
  await assertSucceeds(
    adminDb.collection("admin_contents").doc("cnt_draft").set({
      contentType: "fiche",
      title: "Brouillon Tomate",
      cropTag: "Tomate",
      body: "Contenu interne en préparation",
      status: "brouillon",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("admin_contents").doc("cnt_pub").set({
      contentType: "maladie",
      title: "Mildiou de la tomate",
      cropTag: "Tomate",
      body: "Symptômes et parades au champ",
      status: "publie",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("admin_contents").doc("cnt_draft").get());
  await assertFails(aliceDb.collection("admin_contents").doc("cnt_pub").get());
  await assertFails(
    aliceDb.collection("admin_contents").where("status", "==", "publie").get()
  );
  await assertSucceeds(adminDb.collection("admin_contents").doc("cnt_pub").get());
  await assertFails(aliceDb.collection("admin_contents").doc("cnt_pub").delete());

  // Market Prices: read signed-in, write admin-only
  await assertFails(
    aliceDb.collection("market_prices").doc("pr_1").set({
      cropTag: "Gombo",
      market: "Adjamé",
      region: "Abidjan",
      priceFcfa: 500,
      unit: "kg",
      recordedDateIso: "2026-12-24",
      source: "Terrain",
      updatedBy: ALICE_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("market_prices").doc("pr_1").set({
      cropTag: "Gombo",
      market: "Adjamé",
      region: "Abidjan",
      priceFcfa: 600,
      unit: "kg",
      recordedDateIso: "2026-12-24",
      source: "Relevé marché",
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("market_prices").get());
  await assertSucceeds(adminDb.collection("market_prices").get());

  // Support Tickets: Alice creates & reads own; Bob denied; Admin replies & updates status
  await assertSucceeds(
    aliceDb.collection("support_tickets").doc("tk_1").set({
      userId: ALICE_UID,
      userName: "Alice",
      subject: "Taches sur feuilles",
      message: "Mes tomates ont des taches brunes après la pluie.",
      cropTag: "Tomate",
      status: "nouvelle",
      adminReply: "",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(bobDb.collection("support_tickets").doc("tk_1").get());
  await assertSucceeds(aliceDb.collection("support_tickets").doc("tk_1").get());
  await assertSucceeds(adminDb.collection("support_tickets").get());
  await assertSucceeds(
    adminDb.collection("support_tickets").doc("tk_1").update({
      status: "resolue",
      adminReply: "Retirez les feuilles atteintes et améliorez le drainage.",
      repliedBy: ADMIN_UID,
      updatedAt: now,
    })
  );

  // Admin Notifications, Backups & Settings: strictly admin-only
  await assertFails(aliceDb.collection("admin_notifications").get());
  await assertFails(aliceDb.collection("admin_backups").get());
  await assertFails(aliceDb.collection("admin_settings").doc("global").get());

  await assertSucceeds(
    adminDb.collection("admin_notifications").doc("nt_1").set({
      title: "Alerte pluie",
      body: "Reportez le traitement aujourd'hui.",
      targetRegion: "Abidjan",
      targetCrop: "Tomate",
      scheduledAtIso: "2026-12-24 08:00",
      status: "programmee",
      createdBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("admin_backups").doc("bk_1").set({
      label: "Sauvegarde quotidienne",
      payloadJson: "{\"version\":1}",
      summaryCounts: "1 prix, 2 contenus",
      verifiedRestorable: true,
      createdBy: ADMIN_UID,
      createdAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("admin_settings").doc("global").set({
      stalePriceDays: 7,
      priceAnomalyPct: 40,
      backupDailyEnabled: true,
      updatedBy: ADMIN_UID,
      updatedAt: now,
    })
  );
  await assertFails(adminDb.collection("admin_settings").doc("global").delete());

  // Shop Manuals: active readable by members; write admin-only
  await assertSucceeds(
    adminDb.collection("shop_manuals").doc("mn_1").set({
      title: "Guide Gombo Rentable",
      author: "AgriCI",
      cropTag: "Gombo",
      description: "Itinéraire technique complet.",
      priceFcfa: 1000,
      freeGuide: false,
      active: true,
      updatedBy: ADMIN_UID,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(aliceDb.collection("shop_manuals").where("active", "==", true).get());
  await assertSucceeds(adminDb.collection("shop_manuals").where("active", "==", true).get());
  await assertFails(aliceDb.collection("shop_manuals").doc("mn_1").delete());

  // Guide Order: Alice cannot self-approve, Admin CAN validate & resend access
  await assertSucceeds(
    aliceDb.collection("guide_orders").doc("ord_adm_1").set({
      userId: ALICE_UID,
      guideId: "mn_1",
      guideTitle: "Guide Gombo Rentable",
      amountFcfa: 1000,
      paymentMethod: "wave",
      payerPhone: "0701020304",
      referenceCode: "PC-10101",
      transactionRef: "WV101010",
      status: "pending_validation",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("guide_orders").doc("ord_adm_1").update({
      status: "validated",
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("guide_orders").doc("ord_adm_1").update({
      status: "validated",
      accessResentAtMillis: Date.now(),
      adminNote: "Paiement vérifié sur Wave",
      updatedAt: now,
    })
  );
});

test("Verified-only suite (finance, parcels, traceability), trust reviews, and paid expert network enforce zero-trust rules", async () => {
  const ADMIN_UID = "admin_ndri_01";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Create Alice (unverified) and Bob (will be verified by admin)
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Planteuse",
      region: "Daloa",
      crops: ["Tomate"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Vérifié",
      region: "Bouaké",
      crops: ["Cacao", "Gombo"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(BOB_UID).update({
      verifiedMember: true,
      verifiedUntilMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
      updatedAt: now,
    })
  );
  await assertSucceeds(bobDb.collection("market_prices").get());

  // Finance: unverified Alice DENIED; verified Bob ALLOWED; cross-user DENIED
  const financeDoc = {
    userId: ALICE_UID,
    entryType: "depense",
    category: "intrants",
    amountFcfa: 15000,
    label: "Sac NPK 50kg",
    dateIso: "2026-12-24",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(aliceDb.collection("farm_finance_entries").doc("fin_a").set(financeDoc));
  await assertSucceeds(
    bobDb.collection("farm_finance_entries").doc("fin_b").set({
      ...financeDoc,
      userId: BOB_UID,
      parcelName: "Parcelle Nord",
      cropTag: "Tomate",
      cycleLabel: "Cycle 2026-S2",
    })
  );
  await assertSucceeds(
    bobDb.collection("farm_finance_entries").where("userId", "==", BOB_UID).get()
  );
  await assertFails(aliceDb.collection("farm_finance_entries").doc("fin_b").get());

  // GPS Parcels: unverified Alice DENIED; verified Bob ALLOWED
  const parcelDoc = {
    userId: BOB_UID,
    name: "Parcelle Sud",
    cropTag: "Gombo",
    region: "Gbêkê",
    cityName: "Bouaké",
    polygonPoints: [
      { lat: 7.69, lon: -5.03 },
      { lat: 7.691, lon: -5.03 },
      { lat: 7.691, lon: -5.029 },
    ],
    areaSqMeters: 6100,
    perimeterMeters: 375,
    centerLat: 7.6906,
    centerLon: -5.0296,
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(
    aliceDb.collection("farm_parcels").doc("p_a").set({ ...parcelDoc, userId: ALICE_UID })
  );
  await assertSucceeds(bobDb.collection("farm_parcels").doc("p_b").set(parcelDoc));
  await assertFails(aliceDb.collection("farm_parcels").doc("p_b").get());

  // Traceability: unverified Alice DENIED; verified Bob ALLOWED
  const traceDoc = {
    userId: BOB_UID,
    cropTag: "Gombo",
    activityType: "traitement_phyto",
    productName: "Fongicide bio",
    quantityLabel: "1 pulvérisateur 15 L",
    lotNumber: "LOT-2026-12",
    phiDays: 7,
    dateIso: "2026-12-24",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(
    aliceDb.collection("traceability_logs").doc("t_a").set({ ...traceDoc, userId: ALICE_UID })
  );
  await assertSucceeds(bobDb.collection("traceability_logs").doc("t_b").set(traceDoc));

  // User Reviews: self-rating DENIED; Bob rating Alice ALLOWED; update DENIED (immutable)
  await assertFails(
    aliceDb.collection("user_reviews").doc("rev_self").set({
      reviewerId: ALICE_UID,
      reviewerName: "Alice",
      targetUserId: ALICE_UID,
      targetUserName: "Alice",
      contextType: "transaction",
      rating: 5,
      comment: "Je me note moi-même",
      createdAt: now,
    })
  );
  await assertSucceeds(
    bobDb.collection("user_reviews").doc("rev_1").set({
      reviewerId: BOB_UID,
      reviewerName: "Bob",
      targetUserId: ALICE_UID,
      targetUserName: "Alice",
      contextType: "transaction",
      rating: 5,
      comment: "Échange rapide et fiable.",
      createdAt: now,
    })
  );
  await assertFails(aliceDb.collection("user_reviews").get());
  await assertSucceeds(bobDb.collection("user_reviews").get());
  await assertFails(
    bobDb.collection("user_reviews").doc("rev_1").update({ rating: 1 })
  );

  // Expert Network Subscriptions: Wave ONLY, 25000 FCFA, no self-approval
  await assertFails(
    aliceDb.collection("expert_subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr Alice",
      specialty: "Agronome maraîchage",
      amountFcfa: 25000,
      paymentMethod: "orange_money",
      payerPhone: "0701020304",
      transactionRef: "OM123",
      status: "pending_validation",
      expiresAtMillis: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    aliceDb.collection("expert_subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr Alice",
      specialty: "Agronome maraîchage",
      amountFcfa: 25000,
      paymentMethod: "wave",
      payerPhone: "0701020304",
      transactionRef: "WV25000",
      status: "active",
      expiresAtMillis: 0,
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    aliceDb.collection("expert_subscriptions").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Dr Alice",
      specialty: "Agronome maraîchage",
      amountFcfa: 25000,
      paymentMethod: "wave",
      payerPhone: "0701020304",
      transactionRef: "WV25000",
      status: "pending_validation",
      expiresAtMillis: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Unapproved expert CANNOT post; once admin approves, CAN post!
  const expertPost = {
    authorId: ALICE_UID,
    authorName: "Dr Alice",
    authorSpecialty: "Agronome maraîchage",
    postType: "alerte_epidemie",
    title: "Vigilance mildiou sur tomate",
    body: "Forte humidité détectée cette semaine dans la zone Sud. Aérez vos plants.",
    cropTag: "Tomate",
    likedBy: [],
    likeCount: 0,
    commentCount: 0,
    visibility: "community",
    createdAt: now,
    updatedAt: now,
  };
  await assertFails(aliceDb.collection("expert_posts").doc("ep_1").set(expertPost));
  await assertFails(aliceDb.collection("expert_posts").where("visibility", "==", "community").get());

  await assertSucceeds(
    adminDb.collection("expert_subscriptions").doc(ALICE_UID).update({
      status: "active",
      expiresAtMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
      adminNote: "Wave 25 000 FCFA vérifié",
      updatedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("expert_posts").doc("ep_1").set(expertPost));
  await assertSucceeds(bobDb.collection("expert_posts").where("visibility", "==", "community").get());
  await assertSucceeds(
    bobDb.collection("expert_posts").doc("ep_1").collection("comments").doc("ec_1").set({
      postId: "ep_1",
      authorId: BOB_UID,
      authorName: "Bob",
      isExpertAuthor: false,
      text: "Merci pour l'alerte ! Quel fongicide préventif conseillez-vous ?",
      visibility: "community",
      createdAt: now,
    })
  );
});

test("14. Admin isVerified activation and B2B Marketplace listings enforce security rules", async () => {
  const ADMIN_UID = "admin_ndri_02";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 1000);

  // Alice cannot self-activate isVerified on create or update
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Agri",
      region: "Anyama",
      crops: ["Gingembre"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      isVerified: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Agri",
      region: "Anyama",
      crops: ["Gingembre"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      updatedAt: now,
    })
  );

  // Admin 1-click activation sets isVerified + verifiedMember + verifiedUntilMillis
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      verifiedMember: true,
      verifiedUntilMillis: Date.now() + 30 * 24 * 60 * 60 * 1000,
      updatedAt: now,
    })
  );

  // Once verified via isVerified, Alice can write to verified-only finance collection
  await assertSucceeds(
    aliceDb.collection("farm_finance_entries").doc("fin_verified").set({
      userId: ALICE_UID,
      entryType: "revenu",
      category: "vente",
      amountFcfa: 250000,
      label: "Vente gingembre Anyama",
      dateIso: "2026-12-24",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid B2B offer post succeeds
  await assertSucceeds(
    aliceDb.collection("posts").doc("b2b_1").set({
      authorId: ALICE_UID,
      authorName: "Alice Agri",
      authorRegion: "Anyama",
      cropTag: "Gingembre",
      content: "Lot de gingembre frais prêt pour chargement.",
      location: "Anyama",
      whatsappNumber: "+2250701020304",
      phoneNumber: "+2250701020304",
      postKind: "b2b_offer",
      listingCategory: "Production agricole",
      priceFcfa: 450,
      quantityLabel: "2 tonnes",
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Invalid postKind or negative priceFcfa fails
  await assertFails(
    aliceDb.collection("posts").doc("b2b_bad").set({
      authorId: ALICE_UID,
      authorName: "Alice Agri",
      authorRegion: "Anyama",
      cropTag: "Gingembre",
      content: "Annonce invalide.",
      postKind: "spam_kind",
      priceFcfa: -100,
      likedBy: [],
      likeCount: 0,
      commentCount: 0,
      visibility: "community",
      createdAt: now,
      updatedAt: now,
    })
  );
});

test("15. Verification timestamps and daily usage counters", async () => {
  const ADMIN_UID = "admin_uid";
  const ADMIN_EMAIL = "ndridavid86@gmail.com";
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true }).firestore();
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();
  const now = new Date();
  const pastDate = new Date(Date.now() - 60_000);
  const futureDate = new Date(Date.now() + 30 * 24 * 60 * 60 * 1000);

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Alice Agri",
      region: "Anyama",
      crops: ["Tomate"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      dailyDiagnosticsCount: 0,
      activeListingsCount: 0,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob Agri",
      region: "Bouaké",
      crops: ["Maïs"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      isVerified: true,
      verifiedMember: true,
      verifiedAt: pastDate,
      verifiedUntil: pastDate,
      verifiedUntilMillis: pastDate.getTime(),
      createdAt: now,
      updatedAt: now,
    });
  });

  // Owner can update usage counters
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      dailyDiagnosticsCount: 2,
      lastDiagnosticDate: "2026-12-29",
      activeListingsCount: 1,
      updatedAt: now,
    })
  );

  // Owner cannot self-verify or set verifiedAt / verifiedUntil
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      verifiedAt: now,
      verifiedUntil: futureDate,
      updatedAt: now,
    })
  );

  // Admin can set verifiedAt and verifiedUntil timestamps
  await assertSucceeds(
    adminDb.collection("users").doc(ALICE_UID).update({
      isVerified: true,
      verifiedMember: true,
      verifiedAt: now,
      verifiedUntil: futureDate,
      verifiedUntilMillis: futureDate.getTime(),
      updatedAt: now,
    })
  );

  // Expired Bob cannot access verified-only collection even with verifiedMember=true
  await assertFails(
    bobDb.collection("farm_finance_entries").doc("fin_expired_bob").set({
      userId: BOB_UID,
      entryType: "depense",
      category: "intrant",
      amountFcfa: 5000,
      label: "Engrais",
      dateIso: "2026-12-29",
      createdAt: now,
      updatedAt: now,
    })
  );

  // Expired Bob can self-expire his verification fields
  await assertSucceeds(
    bobDb.collection("users").doc(BOB_UID).update({
      verifiedMember: false,
      isVerified: false,
      verifiedUntilMillis: 0,
      updatedAt: now,
    })
  );
});

test("17. Referral codes and referral reward claims enforce ownership and admin-only validation", async () => {
  const REFERRER_UID = "referrer_user";
  const REFERRED_UID = "referred_user";
  const REF_CODE = "AGRI-REF123";
  const now = new Date(Date.now() - 1000);
  const futureDate = new Date(Date.now() + 30 * 86_400_000);

  const referrerDb = testEnv.authenticatedContext(REFERRER_UID).firestore();
  const referredDb = testEnv.authenticatedContext(REFERRED_UID).firestore();
  const adminDb = testEnv.authenticatedContext("admin_uid", {
    email: "ndridavid86@gmail.com",
    email_verified: true,
  }).firestore();

  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(REFERRER_UID).set({
      userId: REFERRER_UID,
      displayName: "Parrain Agri",
      region: "Abidjan",
      crops: ["Cacao"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      referralCode: REF_CODE,
      referralRewardGranted: false,
      referralCount: 0,
      createdAt: now,
      updatedAt: now,
    });
    await db.collection("users").doc(REFERRED_UID).set({
      userId: REFERRED_UID,
      displayName: "Filleul Agri",
      region: "Bouaké",
      crops: ["Tomate"],
      notificationsEnabled: true,
      followedFarmerIds: [],
      referralCode: "AGRI-NEW456",
      referralRewardGranted: false,
      referralCount: 0,
      createdAt: now,
      updatedAt: now,
    });
  });

  // Owner creates their referral code
  await assertSucceeds(
    referrerDb.collection("referral_codes").doc(REF_CODE).set({
      code: REF_CODE,
      userId: REFERRER_UID,
      displayName: "Parrain Agri",
      createdAt: now,
    })
  );

  // Self-referral denied
  await assertFails(
    referrerDb.collection("referrals").doc(REFERRER_UID).set({
      referrerUserId: REFERRER_UID,
      referrerCode: REF_CODE,
      referredUserId: REFERRER_UID,
      referredName: "Parrain Agri",
      status: "pending",
      rewardDays: 30,
      createdAt: now,
    })
  );

  // Forged referrerUserId mismatching referral_codes owner denied
  await assertFails(
    referredDb.collection("referrals").doc(REFERRED_UID).set({
      referrerUserId: "fake_uid",
      referrerCode: REF_CODE,
      referredUserId: REFERRED_UID,
      referredName: "Filleul Agri",
      status: "pending",
      rewardDays: 30,
      createdAt: now,
    })
  );

  // Referred user submits valid pending referral
  await assertSucceeds(
    referredDb.collection("referrals").doc(REFERRED_UID).set({
      referrerUserId: REFERRER_UID,
      referrerCode: REF_CODE,
      referredUserId: REFERRED_UID,
      referredName: "Filleul Agri",
      status: "pending",
      rewardDays: 30,
      createdAt: now,
    })
  );

  // Owner cannot self-grant referralCount or referralRewardGranted
  await assertFails(
    referrerDb.collection("users").doc(REFERRER_UID).update({
      referralCount: 5,
      updatedAt: now,
    })
  );
  await assertFails(
    referredDb.collection("users").doc(REFERRED_UID).update({
      referralRewardGranted: true,
      updatedAt: now,
    })
  );

  // Non-admin cannot approve referral
  await assertFails(
    referrerDb.collection("referrals").doc(REFERRED_UID).update({
      status: "validated",
      reviewedAt: now,
    })
  );

  // Admin can validate referral and grant 1 month to both users
  await assertSucceeds(
    adminDb.collection("users").doc(REFERRER_UID).update({
      isVerified: true,
      verifiedMember: true,
      verifiedAt: now,
      verifiedUntil: futureDate,
      verifiedUntilMillis: futureDate.getTime(),
      referralCount: 1,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("users").doc(REFERRED_UID).update({
      isVerified: true,
      verifiedMember: true,
      verifiedAt: now,
      verifiedUntil: futureDate,
      verifiedUntilMillis: futureDate.getTime(),
      referralRewardGranted: true,
      updatedAt: now,
    })
  );
  await assertSucceeds(
    adminDb.collection("referrals").doc(REFERRED_UID).update({
      status: "validated",
      reviewedAt: now,
    })
  );
});
