let admin;
let initialized = false;

const initFirebase = () => {
  if (initialized) return;
  try {
    const firebaseAdmin = require('firebase-admin');
    const fs = require('fs');
    const path = require('path');

    const serviceAccountPath = process.env.FIREBASE_SERVICE_ACCOUNT_PATH;
    if (!serviceAccountPath || !fs.existsSync(path.resolve(serviceAccountPath))) {
      console.warn('[FCM] ⚠️  Firebase service account not found — push notifications disabled.');
      console.warn('[FCM]     Set FIREBASE_SERVICE_ACCOUNT_PATH in .env to enable FCM.');
      return;
    }

    const serviceAccount = require(path.resolve(serviceAccountPath));
    firebaseAdmin.initializeApp({
      credential: firebaseAdmin.credential.cert(serviceAccount),
    });
    admin = firebaseAdmin;
    initialized = true;
    console.log('[FCM] ✅ Firebase Admin SDK initialised');
  } catch (err) {
    console.warn('[FCM] ⚠️  Firebase init failed:', err.message);
  }
};

/**
 * Send push notification to an array of FCM device tokens.
 * Silently skips if Firebase is not configured.
 *
 * @param {string[]} tokens  - FCM registration tokens
 * @param {{ title, body, data }} payload
 */
const sendPushNotification = async (tokens, { title, body, data = {} }) => {
  if (!initialized) initFirebase();
  if (!admin || !tokens?.length) return;

  // Filter empty/null tokens
  const validTokens = tokens.filter(t => t && t.length > 10);
  if (!validTokens.length) return;

  const message = {
    notification: { title, body },
    data: Object.fromEntries(
      Object.entries(data).map(([k, v]) => [k, String(v)])
    ),
    android: {
      priority: 'high',
      notification: { sound: 'default', clickAction: 'FLUTTER_NOTIFICATION_CLICK' },
    },
    tokens: validTokens,
  };

  try {
    const response = await admin.messaging().sendEachForMulticast(message);
    console.log(`[FCM] Sent: ${response.successCount} success, ${response.failureCount} failed`);

    // Log individual failures in dev
    if (process.env.NODE_ENV === 'development') {
      response.responses.forEach((r, i) => {
        if (!r.success) {
          console.log(`[FCM] Token ${i} failed: ${r.error?.message}`);
        }
      });
    }
  } catch (err) {
    console.error('[FCM] Send error:', err.message);
  }
};

module.exports = { sendPushNotification, initFirebase };
