/**
 * Database Seeder — GrievEase
 * Run: npm run seed
 *
 * Real student: Yerpude Sarthak Samir
 *   B.Tech CSE (Cyber Security), Semester 4
 *   Asha M. Tarsadia Institute of Computer Science and Technology
 *   Enrollment No: 202403103510560
 *
 *   Sem 1 SGPA: 9.15  CGPA: 9.15
 *   Sem 2 SGPA: 9.24  CGPA: 9.20
 *   Sem 3 SGPA: 9.09  CGPA: 9.16
 *   Sem 4: In Progress (Summer 2026)
 */

require('dotenv').config();
const mongoose  = require('mongoose');
const User      = require('../models/User');
const Complaint = require('../models/Complaint');
const { Message, Notification, Announcement, Subject } = require('../models/other');
const connectDB = require('../config/db');

const DEMO_PASSWORD = 'Demo@1234';

// ── FIXED ObjectIds — NEVER CHANGE THESE ─────────────────────────────────────
// These are hardcoded so that JWT tokens remain valid across re-seeds.
// If you change these, all existing tokens on devices will break.
const ID = {
  admin:    new mongoose.Types.ObjectId('aaaaaa000000000000000001'),
  fac1:     new mongoose.Types.ObjectId('aaaaaa000000000000000002'),
  fac2:     new mongoose.Types.ObjectId('aaaaaa000000000000000003'),
  fac3:     new mongoose.Types.ObjectId('aaaaaa000000000000000004'),
  fac4:     new mongoose.Types.ObjectId('aaaaaa000000000000000005'),
  stu1:     new mongoose.Types.ObjectId('aaaaaa000000000000000010'), // STU001 = Sarthak
  stu2:     new mongoose.Types.ObjectId('aaaaaa000000000000000011'),
  stu3:     new mongoose.Types.ObjectId('aaaaaa000000000000000012'),
  stu4:     new mongoose.Types.ObjectId('aaaaaa000000000000000013'),
  stu5:     new mongoose.Types.ObjectId('aaaaaa000000000000000014'),
  c1:       new mongoose.Types.ObjectId('cccccc000000000000000001'),
  c2:       new mongoose.Types.ObjectId('cccccc000000000000000002'),
  c3:       new mongoose.Types.ObjectId('cccccc000000000000000003'),
  c4:       new mongoose.Types.ObjectId('cccccc000000000000000004'),
  c5:       new mongoose.Types.ObjectId('cccccc000000000000000005'),
  c6:       new mongoose.Types.ObjectId('cccccc000000000000000006'),
  c7:       new mongoose.Types.ObjectId('cccccc000000000000000007'),
  c8:       new mongoose.Types.ObjectId('cccccc000000000000000008'),
};

// Utility: random past date within N days
const daysAgo = (n) => new Date(Date.now() - n * 24 * 60 * 60 * 1000);

async function seed() {
  await connectDB();
  console.log('🌱 Starting database seeder...\n');

  await Promise.all([
    User.deleteMany({}),
    Complaint.deleteMany({}),
    Message.deleteMany({}),
    Notification.deleteMany({}),
    Announcement.deleteMany({}),
    Subject.deleteMany({}),
  ]);
  console.log('🗑️  Cleared existing data');

  // ─── USERS ─────────────────────────────────────────────────────────────────

  const admin = await User.create({
    _id:          ID.admin,
    universityId: 'ADM001',
    name:         'Prof. R. N. Desai',
    email:        'admin@amticstech.edu',
    phone:        '+91 99887 76655',
    password:     DEMO_PASSWORD,
    role:         'admin',
    employeeId:   'ADM-2010-001',
    designation:  'Dean of Academic Affairs',
    department:   'Administration',
    joiningDate:  'Aug 2010',
    isActive:     true,
  });

  const [faculty1, faculty2, faculty3, faculty4] = await User.create([
    {
      _id:          ID.fac1,
      universityId: 'FAC001',
      name:         'Dr. R. K. Patel',
      email:        'rk.patel@amticstech.edu',
      phone:        '+91 98765 11111',
      password:     DEMO_PASSWORD,
      role:         'faculty',
      employeeId:   'EMP-2015-042',
      designation:  'Associate Professor',
      department:   'Computer Science and Engineering',
      joiningDate:  'Aug 2015',
      isActive:     true,
    },
    {
      _id:          ID.fac2,
      universityId: 'FAC002',
      name:         'Dr. Priya Shah',
      email:        'priya.shah@amticstech.edu',
      phone:        '+91 98765 22222',
      password:     DEMO_PASSWORD,
      role:         'faculty',
      employeeId:   'EMP-2018-067',
      designation:  'Assistant Professor',
      department:   'Information Technology',
      joiningDate:  'Jul 2018',
      isActive:     true,
    },
    {
      _id:          ID.fac3,
      universityId: 'FAC003',
      name:         'Dr. Anil Mehta',
      email:        'anil.mehta@amticstech.edu',
      phone:        '+91 98765 33333',
      password:     DEMO_PASSWORD,
      role:         'faculty',
      employeeId:   'EMP-2012-021',
      designation:  'Professor',
      department:   'Computer Science and Engineering',
      joiningDate:  'Jan 2012',
      isActive:     true,
    },
    {
      _id:          ID.fac4,
      universityId: 'FAC004',
      name:         'Prof. Sneha Gupta',
      email:        'sneha.gupta@amticstech.edu',
      phone:        '+91 98765 44444',
      password:     DEMO_PASSWORD,
      role:         'faculty',
      employeeId:   'EMP-2020-089',
      designation:  'Assistant Professor',
      department:   'Information Technology',
      joiningDate:  'Aug 2020',
      isActive:     true,
    },
  ]);

  // ── REAL STUDENT: Yerpude Sarthak Samir ─────────────────────────────────────
  const sarthak = await User.create({
    _id:          ID.stu1,
    universityId: 'STU001',
    name:         'Yerpude Sarthak Samir',
    email:        'sarthak.yerpude@amticstech.edu',
    phone:        '+91 98765 43210',
    password:     DEMO_PASSWORD,
    role:         'student',
    rollNo:       '202403103510560',
    branch:       'Computer Science and Engineering (Cyber Security)',
    division:     'A',
    semester:     4,
    academicYear: '2025-26',
    isActive:     true,
  });

  // Additional demo students (for admin dashboard diversity)
  const [student2, student3, student4, student5] = await User.create([
    {
      _id:          ID.stu2,
      universityId: 'STU002',
      name:         'Priya Mehta',
      email:        'priya.mehta@amticstech.edu',
      phone:        '+91 87654 32109',
      password:     DEMO_PASSWORD,
      role:         'student',
      rollNo:       'CE-2024-023',
      branch:       'Computer Science and Engineering',
      division:     'A',
      semester:     4,
      academicYear: '2025-26',
      isActive:     true,
    },
    {
      _id:          ID.stu3,
      universityId: 'STU003',
      name:         'Amit Kumar',
      email:        'amit.kumar@amticstech.edu',
      phone:        '+91 76543 21098',
      password:     DEMO_PASSWORD,
      role:         'student',
      rollNo:       'IT-2024-015',
      branch:       'Information Technology',
      division:     'B',
      semester:     4,
      academicYear: '2025-26',
      isActive:     true,
    },
    {
      _id:          ID.stu4,
      universityId: 'STU004',
      name:         'Ritika Joshi',
      email:        'ritika.joshi@amticstech.edu',
      phone:        '+91 65432 10987',
      password:     DEMO_PASSWORD,
      role:         'student',
      rollNo:       'CE-2024-041',
      branch:       'Computer Science and Engineering (Cyber Security)',
      division:     'A',
      semester:     4,
      academicYear: '2025-26',
      isActive:     true,
    },
    {
      _id:          ID.stu5,
      universityId: 'STU005',
      name:         'Rahul Sharma',
      email:        'rahul.sharma@amticstech.edu',
      phone:        '+91 54321 09876',
      password:     DEMO_PASSWORD,
      role:         'student',
      rollNo:       'IT-2024-008',
      branch:       'Information Technology',
      division:     'A',
      semester:     2,
      academicYear: '2025-26',
      isActive:     true,
    },
  ]);

  console.log('👥 Users created');

  // ─── SUBJECTS ─────────────────────────────────────────────────────────────
  // Semesters 1–4 based on real UTU grade sheets of Sarthak

  await Subject.create([
    // ── SEM 1 (Winter 2024) ──────────────────────────────────────────────────
    { code:'CE3006', name:'Hardware and Network Laboratory',                     faculty:faculty1._id, credits:2, type:'lab',  semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:100,externalTotal:0,  color:'#5B4FE8', units:[] },
    { code:'EL3005', name:'Basics of Electrical and Electronics Engineering',    faculty:faculty2._id, credits:4, type:'core', semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FF6B9D',
      units:[
        { unitNumber:1, title:'Electrical Circuits',   topics:'Ohm\'s Law, KVL, KCL, Network Theorems, AC/DC Circuits',              hours:10 },
        { unitNumber:2, title:'Semiconductor Devices', topics:'Diodes, Transistors, FETs, BJTs, Amplifiers',                          hours:10 },
        { unitNumber:3, title:'Digital Electronics',   topics:'Logic Gates, Boolean Algebra, Combinational & Sequential Circuits',    hours:8 },
        { unitNumber:4, title:'Measuring Instruments', topics:'Oscilloscopes, Multimeters, Signal Generators',                       hours:8 },
      ]},
    { code:'IT3014', name:'Programming with C',                                  faculty:faculty1._id, credits:4, type:'core', semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#00D4A1',
      units:[
        { unitNumber:1, title:'Introduction to C',      topics:'History, Structure, Data Types, Variables, Constants, Operators',     hours:8 },
        { unitNumber:2, title:'Control Flow',           topics:'if-else, switch, loops, break, continue, goto',                      hours:8 },
        { unitNumber:3, title:'Functions and Arrays',   topics:'Function declaration, Recursion, Arrays, Strings',                   hours:10 },
        { unitNumber:4, title:'Pointers & File I/O',    topics:'Pointers, Structures, Dynamic Memory, File Handling',               hours:10 },
      ]},
    { code:'MT3037', name:'Calculus',                                            faculty:faculty3._id, credits:4, type:'core', semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FFB84C',
      units:[
        { unitNumber:1, title:'Differential Calculus',  topics:'Limits, Continuity, Derivatives, Mean Value Theorems',               hours:10 },
        { unitNumber:2, title:'Integral Calculus',      topics:'Indefinite & Definite Integrals, Techniques of Integration',         hours:10 },
        { unitNumber:3, title:'Multivariable Calculus', topics:'Partial Derivatives, Maxima/Minima, Double/Triple Integrals',        hours:10 },
        { unitNumber:4, title:'Sequences and Series',   topics:'Convergence, Taylor & Power Series, Fourier Series',                 hours:6 },
      ]},
    { code:'PY3028', name:'Physics',                                             faculty:faculty2._id, credits:4, type:'core', semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#3D34C4',
      units:[
        { unitNumber:1, title:'Optics',              topics:'Wave Optics, Interference, Diffraction, Polarisation',                   hours:10 },
        { unitNumber:2, title:'Quantum Mechanics',   topics:'Photoelectric Effect, de Broglie, Schrodinger Equation',                 hours:10 },
        { unitNumber:3, title:'Solid State Physics', topics:'Band Theory, Semiconductors, Superconductors',                          hours:8 },
        { unitNumber:4, title:'Electromagnetism',    topics:'Maxwell\'s Equations, EM Waves, Lasers, Fibre Optics',                  hours:8 },
      ]},
    { code:'UE3001', name:'Professional Communication',                          faculty:faculty3._id, credits:2, type:'core', semester:1, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:20, externalTotal:80, color:'#E8A838',
      units:[
        { unitNumber:1, title:'Technical Writing',    topics:'Report Writing, Email, Technical Documentation',                       hours:8 },
        { unitNumber:2, title:'Communication Skills', topics:'Presentation Skills, Public Speaking, Group Discussions',              hours:8 },
      ]},

    // ── SEM 2 (Summer 2025) ──────────────────────────────────────────────────
    { code:'CE3008', name:'Fundamentals of Linux Laboratory',                    faculty:faculty1._id, credits:2, type:'lab',  semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:50, externalTotal:50, color:'#5B4FE8', units:[] },
    { code:'CE3009', name:'Linear Algebra for Computer Science Laboratory',      faculty:faculty3._id, credits:2, type:'lab',  semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:50, externalTotal:50, color:'#9B59B6', units:[] },
    { code:'CV3005', name:'Environmental Studies',                               faculty:faculty4._id, credits:2, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#2ECC71',
      units:[
        { unitNumber:1, title:'Ecosystems',             topics:'Types of Ecosystems, Food Chains, Biodiversity',                     hours:8 },
        { unitNumber:2, title:'Environmental Pollution', topics:'Air, Water, Soil & Noise Pollution, Control Measures',             hours:8 },
        { unitNumber:3, title:'Natural Resources',      topics:'Forest, Water, Mineral, Energy Resources',                          hours:8 },
        { unitNumber:4, title:'Sustainable Development', topics:'Environmental Acts, Policies, Green Technologies',                  hours:8 },
      ]},
    { code:'EC3002', name:'Digital Logic and Computer Design',                   faculty:faculty3._id, credits:4, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#E74C3C',
      units:[
        { unitNumber:1, title:'Number Systems & Codes', topics:'Binary, Octal, Hex, BCD, Gray Code, Conversions',                   hours:8 },
        { unitNumber:2, title:'Combinational Circuits',  topics:'Adder, Subtractor, Multiplexer, Decoder, Comparator',              hours:10 },
        { unitNumber:3, title:'Sequential Circuits',     topics:'Flip-Flops, Registers, Counters, State Machines',                  hours:10 },
        { unitNumber:4, title:'Computer Organisation',   topics:'CPU, Memory, I/O, ALU, Instruction Cycle',                         hours:8 },
      ]},
    { code:'IT3015', name:'Web Designing',                                       faculty:faculty2._id, credits:4, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FF6B9D',
      units:[
        { unitNumber:1, title:'HTML5',              topics:'Semantics, Forms, Tables, Media Tags',                                  hours:8 },
        { unitNumber:2, title:'CSS3',               topics:'Selectors, Box Model, Flexbox, Grid, Animations',                      hours:8 },
        { unitNumber:3, title:'JavaScript Basics',  topics:'Variables, Functions, DOM, Events, AJAX',                              hours:10 },
        { unitNumber:4, title:'Responsive Design',  topics:'Bootstrap, Media Queries, Mobile-First Approach',                      hours:10 },
      ]},
    { code:'OC3002', name:'The Joy of Computing using Python',                   faculty:faculty1._id, credits:2, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:25, externalTotal:75, color:'#00D4A1',
      units:[
        { unitNumber:1, title:'Python Basics',      topics:'Variables, Data Types, Flow Control, Functions',                        hours:10 },
        { unitNumber:2, title:'Data Structures',    topics:'Lists, Tuples, Sets, Dictionaries, String Manipulation',                hours:10 },
      ]},
    { code:'OC3003', name:'Applied Linear Algebra in AI and ML',                 faculty:faculty3._id, credits:2, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:25, externalTotal:75, color:'#FFB84C',
      units:[
        { unitNumber:1, title:'Vectors and Matrices', topics:'Linear Transformations, Eigenvalues, Eigenvectors',                   hours:10 },
        { unitNumber:2, title:'ML Applications',      topics:'PCA, SVD, Least Squares, Regression',                                hours:10 },
      ]},
    { code:'UE3033', name:'Vedic Mathematics',                                   faculty:faculty4._id, credits:2, type:'core', semester:2, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:50, externalTotal:0, color:'#9B59B6', units:[] },

    // ── SEM 3 (Winter 2025) ──────────────────────────────────────────────────
    { code:'CE4028', name:'Hardware Maintenance and Troubleshooting',            faculty:faculty3._id, credits:3, type:'core', semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FFB84C',
      units:[
        { unitNumber:1, title:'PC Components',     topics:'Motherboard, CPU, RAM, Storage, PSU',                                    hours:8 },
        { unitNumber:2, title:'System Assembly',   topics:'Building PCs, Cable Management, POST',                                  hours:8 },
        { unitNumber:3, title:'Troubleshooting',   topics:'Diagnostics, BIOS Settings, Driver Issues',                             hours:8 },
        { unitNumber:4, title:'Networking Hardware', topics:'NIC, Switches, Routers, Cabling',                                     hours:8 },
      ]},
    { code:'CE4029', name:'Database Management System',                          faculty:faculty1._id, credits:4, type:'core', semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#5B4FE8',
      units:[
        { unitNumber:1, title:'Relational Model',       topics:'ER Diagrams, Relational Algebra, Normalization',                   hours:8 },
        { unitNumber:2, title:'SQL',                     topics:'DDL, DML, DCL, Joins, Subqueries, Views, Stored Procedures',      hours:10 },
        { unitNumber:3, title:'Transaction Management', topics:'ACID Properties, Concurrency Control, Recovery',                   hours:8 },
        { unitNumber:4, title:'NoSQL',                   topics:'MongoDB, Redis, CAP Theorem, Sharding',                           hours:10 },
      ]},
    { code:'CE4030', name:'Project - 1',                                         faculty:faculty1._id, credits:2, type:'lab',  semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:50, externalTotal:0, color:'#E8A838', units:[] },
    { code:'IT4016', name:'Programming with JAVA',                               faculty:faculty2._id, credits:4, type:'core', semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FF6B9D',
      units:[
        { unitNumber:1, title:'OOP Concepts',        topics:'Classes, Objects, Inheritance, Polymorphism, Abstraction',            hours:8 },
        { unitNumber:2, title:'Java Fundamentals',   topics:'Data Types, Operators, Control Flow, Arrays, Strings',               hours:8 },
        { unitNumber:3, title:'Exception Handling',  topics:'Try-Catch, Custom Exceptions, Collections Framework',                hours:10 },
        { unitNumber:4, title:'Threads and I/O',     topics:'Multithreading, File I/O, Serialization, JDBC',                      hours:10 },
      ]},
    { code:'IT4042', name:'Web Development',                                     faculty:faculty1._id, credits:4, type:'core', semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#00D4A1',
      units:[
        { unitNumber:1, title:'Frontend Development', topics:'React.js, State Management, Component Lifecycle',                    hours:10 },
        { unitNumber:2, title:'Backend Development',  topics:'Node.js, Express, REST APIs, JWT Authentication',                   hours:10 },
        { unitNumber:3, title:'Database Integration', topics:'MongoDB, Mongoose, SQL Connections',                                hours:8 },
        { unitNumber:4, title:'Deployment',           topics:'CI/CD, Docker, AWS, Nginx, HTTPS',                                  hours:8 },
      ]},
    { code:'OC4006', name:'Software Engineering',                                faculty:faculty2._id, credits:3, type:'core', semester:3, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:30, externalTotal:70, color:'#3D34C4',
      units:[
        { unitNumber:1, title:'SDLC Models',              topics:'Waterfall, Agile, Scrum, Kanban, DevOps',                        hours:8 },
        { unitNumber:2, title:'Requirements Engineering',  topics:'Elicitation, SRS, Use Cases, User Stories',                    hours:8 },
        { unitNumber:3, title:'Software Testing',         topics:'Unit, Integration, System, Regression Testing',                 hours:8 },
        { unitNumber:4, title:'Software Maintenance',     topics:'Refactoring, Version Control, CI/CD',                           hours:8 },
      ]},

    // ── SEM 4 (Summer 2026 — Current) ────────────────────────────────────────
    { code:'CE4012', name:'Database Management System',                          faculty:faculty1._id, credits:4, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#5B4FE8',
      units:[
        { unitNumber:1, title:'Advanced SQL & PL/SQL',   topics:'Triggers, Procedures, Functions, Cursors, Exception Handling',   hours:10 },
        { unitNumber:2, title:'Query Optimisation',      topics:'Indexes, Execution Plans, Query Hints, Partitioning',            hours:8 },
        { unitNumber:3, title:'Distributed Databases',   topics:'Replication, Sharding, CAP Theorem, Two-Phase Commit',           hours:10 },
        { unitNumber:4, title:'Big Data & Cloud DBs',    topics:'Hadoop HDFS, Spark SQL, BigQuery, DynamoDB',                     hours:8 },
      ]},
    { code:'CE4013', name:'Software Engineering',                                faculty:faculty3._id, credits:3, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#E74C3C',
      units:[
        { unitNumber:1, title:'Project Planning',       topics:'Effort Estimation, Risk Management, Scheduling, Cost Models',     hours:8 },
        { unitNumber:2, title:'Agile & DevOps',         topics:'Scrum, Kanban, CI/CD Pipeline, Infrastructure as Code',          hours:10 },
        { unitNumber:3, title:'Software Quality',       topics:'SQA, Metrics, Code Reviews, Static Analysis',                    hours:8 },
        { unitNumber:4, title:'Configuration Mgmt.',    topics:'Git, Branching Strategies, Release Management',                  hours:10 },
      ]},
    { code:'CE4016', name:'Operating Systems',                                   faculty:faculty3._id, credits:4, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#9B59B6',
      units:[
        { unitNumber:1, title:'Process Management',    topics:'Process States, PCB, Scheduling Algorithms, Context Switching',   hours:10 },
        { unitNumber:2, title:'Memory Management',     topics:'Paging, Segmentation, Virtual Memory, Page Replacement',          hours:10 },
        { unitNumber:3, title:'File Systems',          topics:'File Allocation Methods, Directories, Disk Scheduling',           hours:8 },
        { unitNumber:4, title:'Concurrency',           topics:'Semaphores, Mutex, Deadlock Detection & Prevention',              hours:8 },
      ]},
    { code:'CE4019', name:'Software Modeling and Design',                        faculty:faculty2._id, credits:3, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#00D4A1',
      units:[
        { unitNumber:1, title:'UML Diagrams',           topics:'Class, Sequence, Use Case, Activity, State Diagrams',            hours:8 },
        { unitNumber:2, title:'Design Patterns',        topics:'Creational, Structural, Behavioral Patterns (GoF)',               hours:10 },
        { unitNumber:3, title:'Architectural Patterns', topics:'MVC, MVP, MVVM, Microservices, SOA',                              hours:8 },
        { unitNumber:4, title:'Domain-Driven Design',   topics:'Entities, Aggregates, Repositories, Domain Events',              hours:10 },
      ]},
    { code:'IT4018', name:'Mobile Application Development',                      faculty:faculty4._id, credits:4, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FF6B9D',
      units:[
        { unitNumber:1, title:'Android Fundamentals',  topics:'Activity, Fragment, Lifecycle, Intent, Layout',                   hours:10 },
        { unitNumber:2, title:'UI Components',         topics:'RecyclerView, Adapter, Material Design, ViewBinding',             hours:10 },
        { unitNumber:3, title:'Networking & APIs',     topics:'Retrofit, OkHttp, REST APIs, JSON Parsing',                      hours:8 },
        { unitNumber:4, title:'Data Persistence',      topics:'DataStore, Room Database, SQLite, Firebase',                      hours:8 },
      ]},
    { code:'IT4036', name:'Advanced Web Development',                            faculty:faculty2._id, credits:4, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#E8A838',
      units:[
        { unitNumber:1, title:'Next.js & SSR',         topics:'Server-Side Rendering, Static Generation, API Routes',           hours:10 },
        { unitNumber:2, title:'TypeScript',            topics:'Types, Interfaces, Generics, Decorators',                        hours:8 },
        { unitNumber:3, title:'GraphQL',               topics:'Schema, Queries, Mutations, Subscriptions',                      hours:8 },
        { unitNumber:4, title:'WebSockets & Real-Time', topics:'Socket.io, WebRTC, Push Notifications',                         hours:10 },
      ]},
    { code:'IT4039', name:'Mobile Application Development using iOS',            faculty:faculty4._id, credits:3, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:40, externalTotal:60, color:'#FFB84C',
      units:[
        { unitNumber:1, title:'Swift Basics',    topics:'Syntax, Optionals, Closures, Protocols, Generics',                      hours:10 },
        { unitNumber:2, title:'UIKit',           topics:'ViewControllers, Auto Layout, TableView, CollectionView',               hours:10 },
        { unitNumber:3, title:'SwiftUI',         topics:'Declarative UI, State Management, Combine Framework',                   hours:8 },
        { unitNumber:4, title:'iOS Networking',  topics:'URLSession, Codable, Core Data, CloudKit',                              hours:8 },
      ]},
    { code:'UE3032', name:'Elementary Bhagavad Gita',                            faculty:faculty4._id, credits:2, type:'core', semester:4, branch:'Computer Science and Engineering (Cyber Security)', internalTotal:50, externalTotal:0, color:'#2ECC71', units:[] },

    // ── IT branch subjects (for demo students STU003, STU005) ────────────────
    { code:'IT3016', name:'Programming with Python Laboratory',                  faculty:faculty2._id, credits:2, type:'lab',  semester:2, branch:'Information Technology',                          internalTotal:50, externalTotal:0, color:'#FFB84C', units:[] },
    { code:'IT4017', name:'Web Development',                                     faculty:faculty1._id, credits:4, type:'core', semester:4, branch:'Information Technology',                          internalTotal:40, externalTotal:60, color:'#00D4A1',
      units:[
        { unitNumber:1, title:'Frontend Development', topics:'React.js, Vue.js, Angular',                                          hours:10 },
        { unitNumber:2, title:'Backend Development',  topics:'Node.js, Django, REST APIs',                                         hours:10 },
        { unitNumber:3, title:'Database Integration', topics:'PostgreSQL, MongoDB, Redis',                                         hours:8 },
        { unitNumber:4, title:'Cloud Deployment',     topics:'AWS, GCP, Azure, Docker, Kubernetes',                                hours:8 },
      ]},
  ]);

  console.log('📚 Subjects created');

  // ─── COMPLAINTS (rich set for all admin/faculty/student dashboard sections) ─

  const c1 = await Complaint.create({
    _id:          ID.c1,
    title:        'Internal Marks Not Updated for Web Development Practical',
    description:  'My CIE marks for IT4042 (Web Development Practical) for Semester 3 show 0/50 on the UTU portal but I received 43/50 during the viva conducted on 15th November 2025. This is severely impacting my grade. Kindly look into this discrepancy immediately.',
    category:     'academic',
    subCategory:  'Marks Discrepancy',
    status:       'in_progress',
    priority:     'high',
    student:      ID.stu1,
    assignedTo:   ID.fac1,
    adminRemarks: 'Marks mismatch verified through viva sheet. Forwarded to Dr. Patel for immediate correction.',
    chatUnreadCount: 2,
    createdAt:    daysAgo(8),
    timeline: [
      { title:'Submitted',           description:'Complaint registered successfully',        isCompleted:true,  isCurrent:false },
      { title:'Reviewed by Admin',   description:'Admin verified the marks discrepancy',    isCompleted:true,  isCurrent:false },
      { title:'Assigned to Faculty', description:'Assigned to Dr. R. K. Patel',             isCompleted:true,  isCurrent:false },
      { title:'In Progress',         description:'Dr. Patel reviewing original marksheet',  isCompleted:true,  isCurrent:true  },
      { title:'Resolved',            description:'Awaiting resolution',                     isCompleted:false, isCurrent:false },
    ],
  });

  const c2 = await Complaint.create({
    _id:         ID.c2,
    title:       'Library Wi-Fi Not Working — Affecting Exam Preparation',
    description: 'The Wi-Fi access point in the Library on 2nd floor has been completely non-functional for the past 10 days. This is critically affecting our access to online study resources and NPTEL lectures during exam preparation for Semester 4.',
    category:    'infrastructure',
    subCategory: 'Wi-Fi / Network',
    status:      'pending',
    priority:    'medium',
    student:     ID.stu1,
    createdAt:   daysAgo(3),
  });

  const c3 = await Complaint.create({
    _id:         ID.c3,
    title:       'Attendance Not Updated After Medical Leave (Semester 3)',
    description: 'I submitted my medical certificate for 5 days leave in Semester 3 (20–24 Oct 2025) to the class coordinator. My attendance still reflects these as absences, bringing it below 75% threshold for CE4029 DBMS. Request urgent correction.',
    category:    'academic',
    subCategory: 'Attendance',
    status:      'resolved',
    priority:    'medium',
    student:     ID.stu1,
    assignedTo:  ID.fac2,
    resolutionNotes: 'Medical leave of 5 days has been granted on verification of medical certificate submitted on 25-Oct-2025. Attendance corrected in the system.',
    createdAt:   daysAgo(30),
  });

  const c4 = await Complaint.create({
    _id:         ID.c4,
    title:       'DBMS Practical Viva Evaluation Seems Inconsistent',
    description: 'During the CE4029 (DBMS) practical viva on 16-Jan-2026, I answered all queries on MongoDB aggregation pipelines and indexing strategies. My peers who answered similarly scored 45+/50, while I received 36/50. Requesting transparent re-evaluation.',
    category:    'faculty',
    subCategory: 'Evaluation',
    status:      'in_progress',
    priority:    'high',
    student:     ID.stu3,
    assignedTo:  ID.fac1,   // Assigned to FAC001 so they see it in their queue
    adminRemarks: 'Forwarded to Dr. Patel for review of viva evaluation.',
    createdAt:   daysAgo(5),
  });

  const c5 = await Complaint.create({
    _id:          ID.c5,
    title:       'Canteen Food Quality Extremely Poor',
    description: 'For the past 2 weeks the canteen has been serving stale food — chapatis are hard and the sabzi smells off. Multiple students have fallen sick. This is a serious health and hygiene concern. Requesting immediate action.',
    category:    'infrastructure',
    subCategory: 'Canteen',
    status:      'in_progress',
    priority:    'high',
    student:     ID.stu2,
    assignedTo:  ID.admin,
    adminRemarks: 'Canteen management has been warned. Surprise inspection scheduled for 15-Apr-2026.',
    createdAt:   daysAgo(12),
  });

  const c6 = await Complaint.create({
    _id:         ID.c6,
    title:       'Bus Route 5 Frequently Delayed by 45+ Minutes',
    description: 'Bus Route 5 (Surat – College) has been consistently arriving 45–60 minutes late every morning for the last month. Many students are missing the first lecture. The driver does not respond to complaints.',
    category:    'general',
    subCategory: 'Bus / Transport',
    status:      'resolved',
    priority:    'medium',
    student:     ID.stu4,
    assignedTo:  ID.admin,
    resolutionNotes: 'Route 5 timing has been revised. New schedule effective 10-Apr-2026. Driver counselled.',
    createdAt:   daysAgo(20),
  });

  const c7 = await Complaint.create({
    _id:         ID.c7,
    title:       'Operating Systems Lab Machine Keeps Crashing',
    description: 'Lab machine No. 14 in the OS lab (Block B, Room 204) crashes every time we run virtualisation software (VirtualBox). This forces us to share machines with other students and we are unable to complete practicals on time.',
    category:    'infrastructure',
    subCategory: 'Laboratory',
    status:      'pending',
    priority:    'medium',
    student:     ID.stu5,
    createdAt:   daysAgo(2),
  });

  const c8 = await Complaint.create({
    _id:          ID.c8,
    title:       'Semester 4 Admit Card Not Generated on Portal',
    description: 'My Semester 4 Summer 2026 admit card has not been generated on the UTU portal even though I have filled the exam form and my fees are paid (Receipt No. 03035-0064). The exam starts on 25-Apr-2026. Very urgent.',
    category:    'academic',
    subCategory: 'Result',
    status:      'in_progress',
    priority:    'high',
    student:     ID.stu1,
    assignedTo:  ID.admin,
    adminRemarks: 'Issue escalated to UTU examination cell. Tracking ticket #UTU-2026-3391.',
    createdAt:   daysAgo(1),
  });

  console.log('📝 Complaints created');

  // ─── CHAT MESSAGES ─────────────────────────────────────────────────────────
  await Message.create([
    { complaintId:ID.c1, sender:ID.stu1,  message:'Hello Dr. Patel, I raised a complaint about my Web Dev practical marks. The UTU portal shows 0 but I received 43/50 in the viva. Can you please look into this?', type:'text' },
    { complaintId:ID.c1, sender:ID.fac1, message:'Hello Sarthak, I have received your complaint. Let me cross-check with the lab instructor mark entry sheet.', type:'text' },
    { complaintId:ID.c1, sender:ID.fac1, message:'I have verified — the marks were not entered in the portal due to a clerical error during batch upload. I will correct this within 2 working days and notify the exam office.', type:'text' },
    { complaintId:ID.c1, sender:ID.stu1, message:'Thank you so much Dr. Patel! I really appreciate your prompt action. Should I bring the marksheet copy tomorrow?', type:'text' },
    { complaintId:ID.c1, sender:ID.fac1, message:'Not necessary, I have the original viva sheet. You will receive a confirmation once the correction is submitted to the exam cell.', type:'text' },

    { complaintId:ID.c3, sender:ID.stu1,  message:'Ma\'am, I had submitted my medical certificate to the class coordinator on 25-Oct-2025 but my attendance is still not corrected.', type:'text' },
    { complaintId:ID.c3, sender:ID.fac2, message:'I have verified your medical certificate. The leave has been approved. Attendance correction will reflect in the portal within 24-48 hours.', type:'text' },
    { complaintId:ID.c3, sender:ID.stu1,  message:'Thank you Ma\'am! It\'s showing correctly now. Really grateful!', type:'text' },
  ]);
  console.log('💬 Chat messages created');

  // ─── ANNOUNCEMENTS ─────────────────────────────────────────────────────────
  await Announcement.create([
    {
      title:   '📋 Semester 4 Exam Form — Last Date 14th April 2026',
      message: 'All students of Semester 4 (Summer 2026) must fill the exam form by 14th April 2026. Visit the UTU portal (app.utu.ac.in) → Exam Form. Fee: ₹0 (Regular). No late fee for submissions before the deadline. Contact exam cell for issues: examcell@amticstech.edu',
      targets:     ['all'],
      status:      'sent',
      sentDate:    new Date('2026-04-07T09:00:00'),
      seenByCount: 452,
      createdBy:   ID.admin,
    },
    {
      title:   '📊 Internal Marks for Semester 3 Published',
      message: 'Internal marks for Winter 2025 (Semester 3) are now published on the UTU portal under Reports → Provisional Grade Sheet. Students with mark discrepancies must report through GrievEase within 7 days of publication. No corrections will be made after the deadline. SGPA for Sem 3 is visible on the portal.',
      targets:     ['all'],
      status:      'sent',
      sentDate:    new Date('2026-03-20T10:00:00'),
      seenByCount: 389,
      createdBy:   ID.admin,
    },
    {
      title:   '📡 Campus Wi-Fi Maintenance — Saturday 12 AM to 6 AM',
      message: 'Campus Wi-Fi across all blocks (A, B, C, Library, Hostel) will undergo scheduled maintenance this Saturday (12th April 2026) from 12:00 AM to 6:00 AM. Mobile data / personal hotspots may be used as backup. Apologies for the inconvenience.',
      targets:     ['all'],
      status:      'sent',
      sentDate:    new Date('2026-04-10T14:00:00'),
      seenByCount: 312,
      createdBy:   ID.admin,
    },
    {
      title:   '🏆 Hackathon: Smart India Hackathon 2026 — Register by 20th April',
      message: 'AMTICS is participating in Smart India Hackathon 2026. Teams of 6 students can register. Problem statements are available on the official SIH portal. Last date: 20th April 2026. Contact the Innovation Cell: innovation@amticstech.edu',
      targets:     ['students'],
      status:      'sent',
      sentDate:    new Date('2026-04-11T10:00:00'),
      seenByCount: 178,
      createdBy:   ID.admin,
    },
    {
      title:   '👩‍🏫 Faculty Meeting — Complaint Resolution SLA Review',
      message: 'Mandatory faculty meeting on 15th April 2026 at 3:00 PM in Conference Room B (Admin Block). Agenda: Semester 4 complaint SLA status, exam preparation support, and student progress reports.',
      targets:     ['faculty'],
      status:      'sent',
      sentDate:    new Date('2026-04-12T11:00:00'),
      seenByCount: 28,
      createdBy:   ID.admin,
    },
    {
      title:   '📚 NPTEL Course Enrollment — FDP for Faculty',
      message: 'Faculty members are encouraged to enroll in NPTEL academic courses for the Jan–Apr 2026 term. Courses in AI/ML, Cybersecurity, and Advanced Web Development are recommended. Last date: 18th April 2026.',
      targets:     ['faculty'],
      status:      'sent',
      sentDate:    new Date('2026-04-08T09:00:00'),
      seenByCount: 18,
      createdBy:   ID.admin,
    },
  ]);
  console.log('📢 Announcements created');

  // ─── NOTIFICATIONS (Sarthak — unread + read mix for notification screen) ────
  await Notification.create([
    // Unread — recent
    { recipient:ID.stu1,  title:'🔴 High Priority: Admit Card Issue Assigned', body:'Your Semester 4 admit card complaint has been assigned. Admin is tracking with UTU (Ticket #UTU-2026-3391).', type:'status_update', isRead:false, complaintId:ID.c8 },
    { recipient:ID.stu1,  title:'💬 New Message from Dr. Patel',               body:'"The marks were not entered due to a clerical error. Will be corrected within 2 working days."', type:'message', isRead:false, complaintId:ID.c1 },
    { recipient:ID.stu1,  title:'📋 Exam Form Deadline: 14th April 2026',       body:'Fill your Semester 4 (Summer 2026) exam form before 14th April 2026 on the UTU portal.', type:'announcement', isRead:false },
    { recipient:ID.stu1,  title:'📡 Wi-Fi Complaint Received',                  body:'Your Wi-Fi complaint for the Library has been registered. IT team has been notified.', type:'status_update', isRead:false, complaintId:ID.c2 },
    // Read — older
    { recipient:ID.stu1,  title:'✅ Attendance Complaint Resolved',              body:'Your Semester 3 attendance complaint is resolved. 5 medical leave days granted.', type:'status_update', isRead:true, complaintId:ID.c3 },
    { recipient:ID.stu1,  title:'📊 Semester 3 Marks Published',                body:'Check your Semester 3 (Winter 2025) provisional grade sheet on the UTU portal.', type:'announcement', isRead:true },
    { recipient:ID.stu1,  title:'🔧 Complaint Status Updated to In Progress',   body:'Your marks discrepancy complaint is now being actively reviewed by Dr. R. K. Patel.', type:'status_update', isRead:true, complaintId:ID.c1 },

    // Faculty notifications
    { recipient:ID.fac1, title:'🆕 New Complaint Assigned to You',              body:'A marks discrepancy complaint from Yerpude Sarthak Samir (STU001) has been assigned.', type:'status_update', isRead:false, complaintId:ID.c1 },
    { recipient:ID.fac1, title:'🆕 DBMS Viva Complaint Assigned to You',        body:'A viva evaluation complaint from STU003 has been assigned for review.', type:'status_update', isRead:false, complaintId:ID.c4 },
    { recipient:ID.fac2, title:'✅ Complaint Marked Resolved',                   body:'The attendance complaint from STU001 has been marked resolved.', type:'general', isRead:true },

    // Admin notifications
    { recipient:ID.admin, title:'⚠️ Escalated: Admit Card Issue — STU001',     body:'Semester 4 admit card not generated for Sarthak Yerpude. Escalated. UTU ticket raised.', type:'status_update', isRead:false, complaintId:ID.c8 },
    { recipient:ID.admin, title:'🆕 5 New Complaints This Week',                body:'2 high priority, 2 medium, 1 low. Check the admin dashboard for details.', type:'general', isRead:false },
  ]);
  console.log('🔔 Notifications created');

  // ─── FINAL SUMMARY ─────────────────────────────────────────────────────────
  console.log('\n✅ Database seeded successfully!\n');
  console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━');
  console.log('👤 Real Student: Yerpude Sarthak Samir');
  console.log('   Course:  B.Tech CSE (Cyber Security) — Semester 4');
  console.log('   Enroll:  202403103510560 | AMTICS, UTU');
  console.log('─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─ ─');
  console.log('   Sem 1 SGPA: 9.15  CGPA: 9.15  (Winter 2024) ✅');
  console.log('   Sem 2 SGPA: 9.24  CGPA: 9.20  (Summer 2025) ✅');
  console.log('   Sem 3 SGPA: 9.09  CGPA: 9.16  (Winter 2025) ✅');
  console.log('   Sem 4 SGPA: —     CGPA: —     (Summer 2026) ⏳ In Progress');
  console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━');
  console.log('🔑 Credentials  (Password: Demo@1234)');
  console.log('   STU001 → Sarthak Yerpude   (YOU)');
  console.log('   FAC001 → Dr. R. K. Patel');
  console.log('   ADM001 → Prof. R. N. Desai (Admin)');
  console.log('━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━');
  console.log('📦 Data seeded:');
  console.log('   👥 Users:        7  (1 admin, 4 faculty, 5 students)');
  console.log('   📚 Subjects:    29  (Sems 1–4 + IT branch)');
  console.log('   📝 Complaints:   8  (2 resolved, 3 in-progress, 3 pending)');
  console.log('   💬 Messages:     8  (chat history for 2 complaints)');
  console.log('   📢 Announcements: 6 (students + faculty targeted)');
  console.log('   🔔 Notifications:11  (unread + read for all roles)\n');

  process.exit(0);
}

seed().catch(err => {
  console.error('❌ Seeder failed:', err);
  process.exit(1);
});
