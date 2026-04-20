# 🎓 GrievEase — University Grievance Management System

> A real-time, role-based grievance tracking and resolution platform built for university campuses.

GrievEase empowers **students** to lodge complaints, **faculty** to address them, and **administrators** to oversee the entire lifecycle — all with real-time chat, push notifications, and a comprehensive syllabus/announcement system.

---

## ✨ Features

- **Role-Based Access** — Separate dashboards and permissions for Students, Faculty, and Admin
- **Real-Time Chat** — Socket.io powered messaging on each complaint thread with typing indicators
- **Push Notifications** — Firebase Cloud Messaging (FCM) delivers instant status updates to Android devices
- **Complaint Lifecycle** — Create → Assign → In Progress → Resolved → Closed, with full audit trail
- **File Attachments** — Image uploads on complaints via Multer
- **Announcements & Syllabus** — Faculty/Admin can broadcast announcements and upload syllabus PDFs
- **Seeder Script** — One-command database population for demo/testing (`npm run seed`)
- **Security First** — Helmet, CORS, rate limiting, JWT access + refresh tokens

---

## 🛠️ Tech Stack

| Layer | Technology |
|-------|-----------|
| **Android Client** | Kotlin, XML Views, Retrofit, Socket.io Client, Lottie |
| **Backend API** | Node.js, Express.js, Mongoose ODM |
| **Real-Time** | Socket.io |
| **Database** | MongoDB |
| **Auth** | JSON Web Tokens (Access + Refresh) |
| **Push Notifications** | Firebase Admin SDK (FCM) |
| **File Uploads** | Multer |
| **Security** | Helmet, express-rate-limit, bcryptjs |

---

## 📁 Project Structure

```
mad hackathon/
├── server/                    # Node.js backend
│   ├── config/                # DB connection, JWT helpers, Multer config
│   ├── controllers/           # Business logic (auth, complaints, users, etc.)
│   ├── middleware/             # Auth guard, role check, error handler
│   ├── models/                # Mongoose schemas (User, Complaint, Message, etc.)
│   ├── routes/                # Express route definitions
│   ├── utils/                 # Firebase FCM helper, DB seeder
│   ├── uploads/               # Uploaded files (git-ignored)
│   ├── server.js              # App entry point
│   └── package.json
├── GrievEase/                 # Android application (Gradle project)
│   ├── app/
│   │   ├── src/main/java/     # Kotlin source code
│   │   ├── src/main/res/      # XML layouts, drawables, values
│   │   └── google-services.json
│   ├── build.gradle
│   └── settings.gradle
├── db/                        # Syllabus PDFs for seeding
└── README.md
```

---

## 🚀 Prerequisites

- **Node.js** v18+
- **MongoDB** (local instance or [MongoDB Atlas](https://www.mongodb.com/atlas))
- **Android Studio** Jellyfish or later (Gradle 8.5)
- **Firebase Project** — download `google-services.json` (Android) and a service account JSON (server)

---

## 💻 Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/YOUR_USERNAME/GrievEase.git
cd GrievEase
```

### 2. Backend Setup (`/server`)

```bash
cd server
npm install
```

Create your environment file:
```bash
cp .env.example .env
# Edit .env with your MongoDB URI, JWT secrets, and Firebase path
```

Place your Firebase service account JSON in `/server/` and update the path in `.env`.

Start the server:
```bash
npm run dev      # Development (with nodemon)
# or
npm start        # Production
```

Seed the database with demo data (optional):
```bash
npm run seed
```

> Server runs on `http://localhost:5000` by default.

### 3. Android App Setup (`/GrievEase`)

1. Open the `GrievEase/` folder in **Android Studio**
2. Place your `google-services.json` in `GrievEase/app/`
3. Update the API base URL in the Retrofit config:
   - **Emulator:** `http://10.0.2.2:5000/api/v1/`
   - **Physical device (same WiFi):** `http://<YOUR_LAN_IP>:5000/api/v1/`
4. Build & Run (`Shift + F10`)

---

## 🔑 Default Test Accounts (after seeding)

| Role | Email | Password |
|------|-------|----------|
| Student | student@grievease.com | password123 |
| Faculty | faculty@grievease.com | password123 |
| Admin | admin@grievease.com | password123 |

> ⚠️ Change all default credentials before any production deployment.

---

## 📡 API Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/v1/auth/register` | Register a new user |
| `POST` | `/api/v1/auth/login` | Login & receive JWT tokens |
| `GET` | `/api/v1/complaints` | List complaints (filtered by role) |
| `POST` | `/api/v1/complaints` | Create a new complaint |
| `PATCH` | `/api/v1/complaints/:id/status` | Update complaint status |
| `GET` | `/api/v1/chat/:complaintId` | Get chat history |
| `GET` | `/api/v1/users/me` | Get current user profile |
| `GET` | `/health` | Server health check |

---

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'feat: add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

---

## 📄 License

This project is licensed under the MIT License — see the [LICENSE](LICENSE) file for details.

---

<p align="center">Built with ❤️ for the MAD Hackathon 2026</p>
