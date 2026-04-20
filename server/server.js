/**
 * STEP 9 — server.js
 * Express + Socket.io entry point for GrievEase backend.
 *
 * Architecture:
 *   Express handles REST API under /api/v1/
 *   Socket.io handles real-time chat on the same HTTP server
 *   MongoDB connected via Mongoose
 *   Static files (uploads) served from /uploads
 */

require('dotenv').config();
require('express-async-errors'); // Removes try/catch from async controllers

const express      = require('express');
const http         = require('http');
const { Server }   = require('socket.io');
const cors         = require('cors');
const helmet       = require('helmet');
const morgan       = require('morgan');
const rateLimit    = require('express-rate-limit');
const path         = require('path');

const connectDB              = require('./config/db');
const { verifyAccessToken }  = require('./config/jwt');
const { errorHandler, notFound } = require('./middleware/errorHandler');
const { initFirebase }       = require('./utils/fcm');

// ── Route imports ─────────────────────────────────────────────────────────────
const authRoutes      = require('./routes/auth');
const complaintRoutes = require('./routes/complaints');
const userRoutes      = require('./routes/users');
const chatRoutes      = require('./routes/chat');
const otherRoutes     = require('./routes/other');

// ── App setup ─────────────────────────────────────────────────────────────────
const app    = express();
const server = http.createServer(app);

// ── Socket.io ─────────────────────────────────────────────────────────────────
const io = new Server(server, {
  cors: {
    origin: '*',
    methods: ['GET', 'POST'],
  },
});

// Store io instance for use in controllers
app.set('io', io);

// ── Database & Firebase ───────────────────────────────────────────────────────
connectDB();
initFirebase();

// ── Security Middleware ───────────────────────────────────────────────────────
app.use(helmet({ crossOriginResourcePolicy: { policy: 'cross-origin' } }));

app.use(cors({
  origin: process.env.ALLOWED_ORIGINS?.split(',') || '*',
  methods: ['GET', 'POST', 'PUT', 'DELETE', 'PATCH'],
  allowedHeaders: ['Content-Type', 'Authorization'],
}));

// Rate limiting — 100 requests per 15 minutes per IP
const limiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  max: 100,
  message: { success: false, message: 'Too many requests, please try again later.' },
});
app.use('/api/', limiter);

// Relax limit for auth routes (OTP resend etc.)
const authLimiter = rateLimit({
  windowMs: 15 * 60 * 1000,
  max: 20,
});
app.use('/api/v1/auth', authLimiter);

// ── Body Parsing ──────────────────────────────────────────────────────────────
app.use(express.json({ limit: '10mb' }));
app.use(express.urlencoded({ extended: true, limit: '10mb' }));

// ── Logging ───────────────────────────────────────────────────────────────────
if (process.env.NODE_ENV === 'development') {
  app.use(morgan('dev'));
}

// ── Static files (uploaded images) ────────────────────────────────────────────
app.use('/uploads', express.static(path.join(__dirname, 'uploads')));

// ── API Routes ────────────────────────────────────────────────────────────────
app.use('/api/v1/auth',       authRoutes);
app.use('/api/v1/complaints', complaintRoutes);
app.use('/api/v1/users',      userRoutes);
app.use('/api/v1/chat',       chatRoutes);
app.use('/api/v1',            otherRoutes);  // reports, announcements, notifications, syllabus

// ── Health Check ──────────────────────────────────────────────────────────────
app.get('/health', (req, res) => {
  res.json({
    status: 'ok',
    server: 'GrievEase API',
    version: '1.0.0',
    timestamp: new Date().toISOString(),
    environment: process.env.NODE_ENV,
  });
});

// ── 404 & Error Handler ───────────────────────────────────────────────────────
app.use(notFound);
app.use(errorHandler);

// ── Socket.io Real-Time Chat ──────────────────────────────────────────────────
io.use(async (socket, next) => {
  try {
    const token = socket.handshake.auth?.token;
    if (!token) return next(new Error('Authentication required'));

    const decoded = verifyAccessToken(token);
    socket.userId   = decoded.id;
    socket.userRole = decoded.role;
    next();
  } catch (err) {
    next(new Error('Invalid token'));
  }
});

io.on('connection', (socket) => {
  console.log(`[Socket] Connected: ${socket.userId} (${socket.userRole})`);

  // Join a complaint's chat room
  socket.on('join_room', ({ complaintId }) => {
    if (!complaintId) return;
    socket.join(complaintId);
    console.log(`[Socket] ${socket.userId} joined room: ${complaintId}`);
  });

  // Leave a room
  socket.on('leave_room', ({ complaintId }) => {
    socket.leave(complaintId);
    console.log(`[Socket] ${socket.userId} left room: ${complaintId}`);
  });

  // Real-time message (save via REST too, but broadcast immediately)
  socket.on('send_message', async (data) => {
    const { complaintId, message, senderName } = data;
    if (!complaintId || !message) return;

    try {
      const { Message } = require('./models/other');
      const saved = await Message.create({
        complaintId,
        sender:  socket.userId,
        message: message.trim(),
        type:    'text',
      });
      await saved.populate('sender', 'name role profilePhoto');

      // Broadcast to all clients in the room (including sender for confirmation)
      io.to(complaintId).emit('receive_message', saved);
    } catch (err) {
      socket.emit('error', { message: 'Failed to save message' });
    }
  });

  // Typing indicators
  socket.on('typing', ({ complaintId }) => {
    socket.to(complaintId).emit('typing', {
      userId:   socket.userId,
      userName: socket.userName,
    });
  });

  socket.on('stop_typing', ({ complaintId }) => {
    socket.to(complaintId).emit('stop_typing', {
      userId: socket.userId,
    });
  });

  socket.on('disconnect', () => {
    console.log(`[Socket] Disconnected: ${socket.userId}`);
  });
});

// ── Start Server ──────────────────────────────────────────────────────────────
const PORT = process.env.PORT || 5000;
server.listen(PORT, () => {
  console.log(`\n🚀 GrievEase Server running on port ${PORT}`);
  console.log(`   ENV:    ${process.env.NODE_ENV || 'development'}`);
  console.log(`   API:    http://localhost:${PORT}/api/v1`);
  console.log(`   Health: http://localhost:${PORT}/health`);
  console.log(`   Socket: ws://localhost:${PORT}`);
  console.log('\n📱 Android Emulator base URL: http://10.0.2.2:${PORT}/api/v1/');
  console.log('📱 Physical Device base URL:  http://<YOUR_LAN_IP>:${PORT}/api/v1/\n');
});

module.exports = { app, server, io };
