const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const CUSTOMER_UID = "customer_123";
const OTHER_UID = "other_456";
const ADMIN_EMAIL = "admintopupbd.com@gmail.com";
const ADMIN_UID = "admin_owner_1";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTime(msAgo = 5000) {
  return new Date(Date.now() - msAgo);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("packages").where("active", "==", true).get());
  await assertFails(unauthDb.collection("orders").where("userId", "==", CUSTOMER_UID).get());
  await assertFails(unauthDb.collection("app_config").doc("store_settings").get());
  await assertFails(
    unauthDb.collection("orders").doc("order_1").set({
      userId: CUSTOMER_UID,
      userName: "Guest",
      userEmail: "guest@example.com",
      packageId: "pkg_115",
      packageTitle: "115 Diamonds",
      priceBdt: 85,
      playerUid: "123456789",
      paymentMethod: "BKASH",
      senderNumber: "01711111111",
      transactionId: "TXN12345",
      status: "PENDING",
      createdAt: pastTime(),
      updatedAt: pastTime(),
    })
  );
});

test("User profile: owner create/update works without self-crediting wallet; cross-user blocked", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID, {
    email: "customer@example.com",
    email_verified: true,
  }).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID, {
    email: "other@example.com",
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).set({
      userId: CUSTOMER_UID,
      displayName: "Rahim Gamer",
      email: "customer@example.com",
      walletBalanceBdt: 0,
      defaultPlayerUid: "2233445566",
      createdAt: pastTime(10000),
      updatedAt: pastTime(10000),
    })
  );

  await assertSucceeds(
    custDb.collection("users").doc(CUSTOMER_UID).update({
      defaultPlayerUid: "9988776655",
      updatedAt: pastTime(1000),
    })
  );

  // Cannot self-credit wallet
  await assertFails(
    custDb.collection("users").doc(CUSTOMER_UID).update({
      walletBalanceBdt: 5000,
      updatedAt: pastTime(500),
    })
  );

  // Cross-user read/list blocked
  await assertFails(otherDb.collection("users").doc(CUSTOMER_UID).get());
  await assertFails(otherDb.collection("users").get());
});

test("Admin can publish packages, notices, and store_settings; customer can read active only", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext("spoof_1", {
    email: ADMIN_EMAIL,
    email_verified: false,
  }).firestore();
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();

  // Unverified email spoof must fail
  await assertFails(
    spoofAdminDb.collection("packages").doc("pkg_115").set({
      title: "115 Diamond",
      category: "FF_BD_SERVER",
      diamondsCount: 115,
      priceBdt: 78,
      active: true,
      sortOrder: 1,
      description: "Fast UID top-up",
      createdAt: pastTime(10000),
      updatedAt: pastTime(10000),
    })
  );

  await assertSucceeds(
    adminDb.collection("packages").doc("pkg_115").set({
      title: "115 Diamond",
      category: "FF_BD_SERVER",
      diamondsCount: 115,
      bonusLabel: "Popular",
      priceBdt: 78,
      active: true,
      sortOrder: 1,
      description: "Fast UID top-up",
      createdAt: pastTime(10000),
      updatedAt: pastTime(10000),
    })
  );

  await assertSucceeds(
    adminDb.collection("packages").doc("pkg_id_140").set({
      title: "140 Diamond (ID)",
      category: "ID_SERVER_TOPUP",
      diamondsCount: 140,
      priceBdt: 110,
      active: true,
      sortOrder: 2,
      description: "Indonesia Server Top-Up",
      createdAt: pastTime(10000),
      updatedAt: pastTime(10000),
    })
  );

  await assertSucceeds(
    adminDb.collection("categories").doc("FF_BD_SERVER").set({
      title: "Free Fire (BD SERVER)",
      bannerLabel: "আইডি কোড টপআপ",
      subtitleTag: "FREE-FIRE",
      deliveryBadge: "১০ সেকেন্ডে ডেলিভারি",
      serverType: "BANGLADESH",
      imageUrl: "https://example.com/cat.png",
      active: true,
      sortOrder: 1,
      createdAt: pastTime(10000),
      updatedAt: pastTime(10000),
    })
  );

  await assertFails(
    custDb.collection("categories").doc("HACK_CAT").set({
      title: "Fake Cat",
      bannerLabel: "Fake",
      subtitleTag: "FAKE",
      deliveryBadge: "10s",
      serverType: "BANGLADESH",
      active: true,
      sortOrder: 9,
      createdAt: pastTime(5000),
      updatedAt: pastTime(5000),
    })
  );

  await assertSucceeds(
    adminDb.collection("app_config").doc("store_settings").set({
      bkashNumber: "01719503009",
      bkashEnabled: true,
      rocketNumber: "01719503009",
      rocketEnabled: true,
      nagadNumber: "01719503009",
      nagadEnabled: true,
      supportWhatsapp: "+8801766154110",
      supportEmail: ADMIN_EMAIL,
      storeNotice: "এখানে ২৪ ঘন্টাই টপআপ চালু থাকে।",
      maintenanceMode: false,
      storeName: "AHSAN TOPUP BD",
      taglineBn: "কম দামে ভালো সার্ভিস",
      logoUrl: "https://example.com/logo.png",
      heroBannerUrl: "https://example.com/banner.png",
      updatedAt: pastTime(5000),
    })
  );

  // Customer filtered query succeeds; unfiltered query fails
  await assertSucceeds(custDb.collection("categories").where("active", "==", true).get());
  await assertFails(custDb.collection("categories").get());
  await assertSucceeds(custDb.collection("packages").where("active", "==", true).get());
  await assertFails(custDb.collection("packages").get());
  await assertSucceeds(custDb.collection("app_config").doc("store_settings").get());
  await assertFails(custDb.collection("packages").doc("pkg_115").delete());
});

test("Orders: customer creates verified-price PENDING order, can cancel PENDING, admin delivers", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("packages").doc("pkg_240").set({
      title: "240 Diamond",
      category: "FF_BD_SERVER",
      diamondsCount: 240,
      priceBdt: 158,
      active: true,
      sortOrder: 2,
      description: "Instant UID delivery",
      createdAt: pastTime(20000),
      updatedAt: pastTime(20000),
    });
  });

  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  // Tampered price rejected
  await assertFails(
    custDb.collection("orders").doc("order_bad_price").set({
      userId: CUSTOMER_UID,
      userName: "Rahim",
      userEmail: "rahim@example.com",
      packageId: "pkg_240",
      packageTitle: "240 Diamonds",
      priceBdt: 1,
      playerUid: "123456789",
      paymentMethod: "BKASH",
      senderNumber: "01711111111",
      transactionId: "TRX99999",
      status: "PENDING",
      createdAt: pastTime(5000),
      updatedAt: pastTime(5000),
    })
  );

  // Valid order succeeds
  await assertSucceeds(
    custDb.collection("orders").doc("order_ok_1").set({
      userId: CUSTOMER_UID,
      userName: "Rahim",
      userEmail: "rahim@example.com",
      packageId: "pkg_240",
      packageTitle: "240 Diamond",
      priceBdt: 158,
      playerUid: "123456789",
      paymentMethod: "BKASH",
      senderNumber: "01711111111",
      transactionId: "TRX99999",
      status: "PENDING",
      createdAt: pastTime(5000),
      updatedAt: pastTime(5000),
    })
  );

  // Customer cannot self-approve order
  await assertFails(
    custDb.collection("orders").doc("order_ok_1").update({
      status: "DELIVERED",
      updatedAt: pastTime(1000),
    })
  );

  // Other user cannot read or list customer orders
  await assertFails(otherDb.collection("orders").doc("order_ok_1").get());
  await assertFails(otherDb.collection("orders").get());

  // Customer filtered query succeeds
  await assertSucceeds(custDb.collection("orders").where("userId", "==", CUSTOMER_UID).get());

  // Admin can update status to DELIVERED
  await assertSucceeds(
    adminDb.collection("orders").doc("order_ok_1").update({
      status: "DELIVERED",
      adminNote: "Top-up sent!",
      updatedAt: pastTime(500),
    })
  );

  // Customer cannot cancel after DELIVERED
  await assertFails(
    custDb.collection("orders").doc("order_ok_1").update({
      status: "CANCELLED",
      updatedAt: pastTime(200),
    })
  );
});

test("Support tickets: customer creates OPEN ticket, cannot spoof reply, admin replies", async () => {
  const custDb = testEnv.authenticatedContext(CUSTOMER_UID).firestore();
  const otherDb = testEnv.authenticatedContext(OTHER_UID).firestore();
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true,
  }).firestore();

  await assertSucceeds(
    custDb.collection("support_tickets").doc("ticket_1").set({
      userId: CUSTOMER_UID,
      userName: "Rahim",
      subject: "Order pending",
      message: "Please check my bKash TrxID TRX99999",
      orderId: "order_ok_1",
      status: "OPEN",
      createdAt: pastTime(5000),
      updatedAt: pastTime(5000),
    })
  );

  await assertFails(otherDb.collection("support_tickets").doc("ticket_1").get());
  await assertSucceeds(custDb.collection("support_tickets").where("userId", "==", CUSTOMER_UID).get());
  await assertSucceeds(
    adminDb.collection("support_tickets").doc("ticket_1").update({
      status: "REPLIED",
      adminReply: "Verified and delivered!",
      updatedAt: pastTime(500),
    })
  );
});
