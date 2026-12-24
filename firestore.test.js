const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const TEACHER_UID = "teacher_ananya_uid";
const STUDENT_UID = "student_rohan_uid";
const OTHER_UID = "outsider_uid";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function teacherDb() {
  return testEnv.authenticatedContext(TEACHER_UID, {
    email: "ananya@vidyoxa.edu",
    email_verified: true,
  }).firestore();
}

function studentDb() {
  return testEnv.authenticatedContext(STUDENT_UID, {
    email: "rohan@vidyoxa.edu",
    email_verified: true,
  }).firestore();
}

function outsiderDb() {
  return testEnv.authenticatedContext(OTHER_UID, {
    email: "outsider@example.com",
    email_verified: true,
  }).firestore();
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
  const unauth = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauth.collection("sessions").get());
  await assertFails(unauth.collection("join_links").doc("VX8K3M2P").get());
  await assertFails(unauth.collection("announcements").get());
  await assertFails(unauth.collection("exams").get());
  await assertFails(unauth.collection("users").doc(STUDENT_UID).get());
  await assertFails(unauth.collection("owners").doc(OTHER_UID).get());
});

test("Any signed-in user can access Teacher or Student portal while PII stays isolated", async () => {
  const past = new Date(Date.now() - 2000);

  // Anyone can create an ACTIVE STUDENT or ACTIVE TEACHER profile for themselves
  await assertSucceeds(
    studentDb().collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Rohan",
      email: "rohan@vidyoxa.edu",
      role: "STUDENT",
      status: "ACTIVE",
      whatsappPhone: "9876543210",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    teacherDb().collection("users").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      displayName: "Ananya",
      email: "ananya@vidyoxa.edu",
      role: "TEACHER",
      status: "ACTIVE",
      whatsappPhone: "919999999999",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Cannot create OWNER or PENDING or spoof someone else's UID
  await assertFails(
    outsiderDb().collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      displayName: "Legacy",
      email: "outsider@example.com",
      role: "OWNER",
      status: "ACTIVE",
      whatsappPhone: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // PII isolation: nobody can list /users or read another user's doc
  await assertFails(outsiderDb().collection("users").doc(STUDENT_UID).get());
  await assertFails(teacherDb().collection("users").get());

  // Signed-in user can switch their own portal role between STUDENT and TEACHER
  await assertSucceeds(
    studentDb().collection("users").doc(STUDENT_UID).update({
      role: "TEACHER",
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(
    studentDb().collection("users").doc(STUDENT_UID).update({
      role: "STUDENT",
      updatedAt: new Date(Date.now() - 300),
    })
  );
});

test("Teacher join link creation, Student join-by-link enrollment, Doubts, Polls, and Teacher Notices", async () => {
  const past = new Date(Date.now() - 5000);
  const joinCode = "VX8K3M2P";

  await assertSucceeds(
    teacherDb().collection("users").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      displayName: "Ananya",
      email: "ananya@vidyoxa.edu",
      role: "TEACHER",
      status: "ACTIVE",
      whatsappPhone: "919999999999",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    studentDb().collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Rohan",
      email: "rohan@vidyoxa.edu",
      role: "STUDENT",
      status: "ACTIVE",
      whatsappPhone: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Teacher creates session + join link directly
  await assertSucceeds(
    teacherDb().collection("sessions").doc("sess_1").set({
      subject: "Physics",
      topic: "Gauss Law",
      agenda: "Flux and symmetry",
      meetLink: "https://meet.google.com/abc-defg-hij",
      joinCode,
      scheduledAtEpochMs: Date.now() + 3600000,
      durationMinutes: 60,
      status: "UPCOMING",
      teacherId: TEACHER_UID,
      teacherName: "Ananya",
      teacherWhatsapp: "919999999999",
      notes: "",
      memberUids: [TEACHER_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    teacherDb().collection("join_links").doc(joinCode).set({
      joinCode,
      sessionId: "sess_1",
      subject: "Physics",
      topic: "Gauss Law",
      teacherId: TEACHER_UID,
      teacherName: "Ananya",
      scheduledAtEpochMs: Date.now() + 3600000,
      createdAt: past,
    })
  );

  // Outsider cannot read session before joining, and cannot list join_links
  await assertFails(studentDb().collection("sessions").doc("sess_1").get());
  await assertFails(studentDb().collection("join_links").get());

  // Student looks up exact join link by code & joins session memberUids
  await assertSucceeds(studentDb().collection("join_links").doc(joinCode).get());
  await assertSucceeds(
    studentDb().collection("sessions").doc("sess_1").update({
      memberUids: [TEACHER_UID, STUDENT_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Tampering with topic/meetLink while joining fails
  await assertFails(
    outsiderDb().collection("sessions").doc("sess_1").update({
      memberUids: [TEACHER_UID, STUDENT_UID, OTHER_UID],
      topic: "Hacked",
      updatedAt: new Date(Date.now() - 900),
    })
  );

  // Joined student can query sessions; outsider still cannot read session
  await assertSucceeds(
    studentDb().collection("sessions").where("memberUids", "array-contains", STUDENT_UID).get()
  );
  await assertFails(outsiderDb().collection("sessions").doc("sess_1").get());

  // Concept Check poll & vote
  await assertSucceeds(
    teacherDb().collection("sessions").doc("sess_1").collection("polls").doc("p_1").set({
      sessionId: "sess_1",
      question: "Flux through closed sphere depends on?",
      options: ["Radius", "Enclosed charge"],
      correctOptionIndex: 1,
      optionCounts: [0, 0],
      voterIds: [],
      active: true,
      teacherId: TEACHER_UID,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    studentDb().collection("sessions").doc("sess_1").collection("polls").get()
  );
  await assertSucceeds(
    studentDb().collection("sessions").doc("sess_1").collection("polls").doc("p_1").update({
      optionCounts: [0, 1],
      voterIds: [STUDENT_UID],
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Double vote fails
  await assertFails(
    studentDb().collection("sessions").doc("sess_1").collection("polls").doc("p_1").update({
      optionCounts: [0, 2],
      voterIds: [STUDENT_UID, STUDENT_UID],
      updatedAt: new Date(Date.now() - 300),
    })
  );

  // Student submits anonymous doubt
  await assertSucceeds(
    studentDb().collection("sessions").doc("sess_1").collection("doubts").doc("d_1").set({
      sessionId: "sess_1",
      question: "How does Gaussian surface shape affect flux?",
      studentId: STUDENT_UID,
      studentName: "Anonymous Student",
      anonymousPost: true,
      teacherId: TEACHER_UID,
      status: "OPEN",
      teacherReply: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertFails(
    outsiderDb().collection("sessions").doc("sess_1").collection("doubts").get()
  );

  // Teacher marks doubt answered
  await assertSucceeds(
    teacherDb().collection("sessions").doc("sess_1").collection("doubts").doc("d_1").update({
      status: "ANSWERED",
      teacherReply: "Flux depends only on enclosed charge.",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Teachers can publish announcements; students can read targetAll announcements but not create them
  await assertSucceeds(
    teacherDb().collection("announcements").doc("ann_1").set({
      title: "Welcome to Physics",
      body: "Join via the WhatsApp link.",
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    studentDb().collection("announcements").doc("ann_bad").set({
      title: "Student Notice",
      body: "Not a teacher",
      targetAll: true,
      authorId: STUDENT_UID,
      authorName: "Rohan",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    studentDb().collection("announcements").where("targetAll", "==", true).get()
  );
  await assertFails(studentDb().collection("announcements").get());

  // Student and non-teacher outsider cannot delete notice, but author or another active teacher can delete previous notices
  await assertFails(studentDb().collection("announcements").doc("ann_1").delete());
  await assertFails(outsiderDb().collection("announcements").doc("ann_1").delete());
  await assertSucceeds(teacherDb().collection("announcements").doc("ann_1").delete());

  // Legacy/previous notice from an earlier author UID can be deleted by an active teacher
  await assertSucceeds(
    teacherDb().collection("announcements").doc("ann_legacy").set({
      title: "Previous Notice",
      body: "Older announcement",
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    outsiderDb().collection("users").doc(OTHER_UID).set({
      userId: OTHER_UID,
      displayName: "Second Teacher",
      email: "outsider@example.com",
      role: "TEACHER",
      status: "ACTIVE",
      whatsappPhone: "",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(outsiderDb().collection("announcements").doc("ann_legacy").delete());

  // Teacher uploads study note with image & PDF chunks; student can read note & chunks but cannot create or delete
  await assertSucceeds(
    teacherDb().collection("notes").doc("note_1").collection("chunks").doc("0").set({
      index: 0,
      data: "JVBERi0xLjQK",
      authorId: TEACHER_UID,
      createdAt: past,
    })
  );
  await assertSucceeds(
    teacherDb().collection("notes").doc("note_1").set({
      stream: "SCIENCE",
      subject: "Physics",
      title: "Gauss Law Summary",
      content: "Electric flux equals enclosed charge divided by epsilon zero.",
      resourceUrl: "https://drive.google.com/file/d/example/view",
      imageBase64: "/9j/4AAQSkZJRg==",
      pdfFileName: "gauss_law.pdf",
      pdfSizeBytes: 1024,
      pdfChunkCount: 1,
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    teacherDb().collection("notes").doc("note_arts").set({
      stream: "ARTS",
      classLevel: "CLASS_10",
      subject: "History",
      title: "Modern World Notes",
      content: "Industrial revolution overview.",
      resourceUrl: "",
      imageBase64: "",
      pdfFileName: "",
      pdfSizeBytes: 0,
      pdfChunkCount: 0,
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    teacherDb().collection("notes").doc("note_invalid_class").set({
      stream: "SCIENCE",
      classLevel: "CLASS_4",
      subject: "Science",
      title: "Invalid class",
      content: "Not allowed",
      resourceUrl: "",
      imageBase64: "",
      pdfFileName: "",
      pdfSizeBytes: 0,
      pdfChunkCount: 0,
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    teacherDb().collection("notes").doc("note_invalid_stream").set({
      stream: "COMMERCE",
      subject: "Accounts",
      title: "Invalid stream",
      content: "Not allowed",
      resourceUrl: "",
      imageBase64: "",
      pdfFileName: "",
      pdfSizeBytes: 0,
      pdfChunkCount: 0,
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    studentDb().collection("notes").doc("note_bad").set({
      stream: "SCIENCE",
      subject: "Physics",
      title: "Student Note",
      content: "Unauthorized",
      resourceUrl: "",
      imageBase64: "",
      pdfFileName: "",
      pdfSizeBytes: 0,
      pdfChunkCount: 0,
      targetAll: true,
      authorId: STUDENT_UID,
      authorName: "Rohan",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    studentDb().collection("notes").where("targetAll", "==", true).get()
  );
  await assertSucceeds(
    studentDb().collection("notes").doc("note_1").collection("chunks").get()
  );
  await assertFails(studentDb().collection("notes").doc("note_1").delete());
  await assertFails(studentDb().collection("notes").doc("note_1").collection("chunks").doc("0").delete());
  await assertSucceeds(teacherDb().collection("notes").doc("note_1").collection("chunks").doc("0").delete());
  await assertSucceeds(teacherDb().collection("notes").doc("note_1").delete());
  await assertSucceeds(teacherDb().collection("notes").doc("note_arts").delete());

  // Student and non-owner teacher cannot delete sess_1, but session creator teacher can clean up subcollections, join link, and session
  await assertFails(studentDb().collection("sessions").doc("sess_1").delete());
  await assertFails(outsiderDb().collection("sessions").doc("sess_1").delete());
  await assertFails(studentDb().collection("join_links").doc(joinCode).delete());
  await assertSucceeds(teacherDb().collection("sessions").doc("sess_1").collection("doubts").doc("d_1").delete());
  await assertSucceeds(teacherDb().collection("sessions").doc("sess_1").collection("polls").doc("p_1").delete());
  await assertSucceeds(teacherDb().collection("join_links").doc(joinCode).delete());
  await assertSucceeds(teacherDb().collection("sessions").doc("sess_1").delete());

  // Exam Test: Teacher uploads question photo paper; Student submits answer sheet photo isolated from other students
  await assertSucceeds(
    teacherDb().collection("exams").doc("exam_1").set({
      subject: "Physics",
      title: "Electrostatics Test 1",
      instructions: "Solve all questions on paper and upload a clear photo.",
      totalMarks: 50,
      questionImageBase64: "/9j/4AAQSkZJRg==",
      targetAll: true,
      authorId: TEACHER_UID,
      authorName: "Ananya",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(
    studentDb().collection("exams").doc("exam_bad").set({
      subject: "Physics",
      title: "Fake Exam",
      instructions: "",
      totalMarks: 20,
      questionImageBase64: "/9j/4AAQSkZJRg==",
      targetAll: true,
      authorId: STUDENT_UID,
      authorName: "Rohan",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(studentDb().collection("exams").where("targetAll", "==", true).get());

  // Student submits their own answer sheet
  await assertSucceeds(
    studentDb().collection("exams").doc("exam_1").collection("submissions").doc(STUDENT_UID).set({
      examId: "exam_1",
      studentId: STUDENT_UID,
      studentName: "Rohan",
      answerText: "Attached solved sheet page 1.",
      answerImageBase64: "/9j/4AAQSkZJRg==",
      status: "SUBMITTED",
      marksObtained: -1,
      teacherRemarks: "",
      reviewedByName: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Student cannot self-grade or submit under another student's ID
  await assertFails(
    studentDb().collection("exams").doc("exam_1").collection("submissions").doc(STUDENT_UID).update({
      status: "REVIEWED",
      marksObtained: 50,
      teacherRemarks: "Self graded",
      reviewedByName: "Rohan",
      updatedAt: new Date(Date.now() - 400),
    })
  );
  await assertFails(
    studentDb().collection("exams").doc("exam_1").collection("submissions").doc(OTHER_UID).set({
      examId: "exam_1",
      studentId: OTHER_UID,
      studentName: "Rohan",
      answerText: "Spoof",
      answerImageBase64: "/9j/4AAQSkZJRg==",
      status: "SUBMITTED",
      marksObtained: -1,
      teacherRemarks: "",
      reviewedByName: "",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Teacher reads all submissions and grades student submission; student can read own submission
  await assertSucceeds(teacherDb().collection("exams").doc("exam_1").collection("submissions").get());
  await assertSucceeds(
    teacherDb().collection("exams").doc("exam_1").collection("submissions").doc(STUDENT_UID).update({
      status: "REVIEWED",
      marksObtained: 44,
      teacherRemarks: "Well-explained derivation!",
      reviewedByName: "Ananya",
      updatedAt: new Date(Date.now() - 300),
    })
  );
  await assertSucceeds(studentDb().collection("exams").doc("exam_1").collection("submissions").doc(STUDENT_UID).get());

  // Student cannot delete exam paper, teacher can delete submission and exam paper
  await assertFails(studentDb().collection("exams").doc("exam_1").delete());
  await assertSucceeds(teacherDb().collection("exams").doc("exam_1").collection("submissions").doc(STUDENT_UID).delete());
  await assertSucceeds(teacherDb().collection("exams").doc("exam_1").delete());
});

test("Owner dashboard requires access code 44441 (or verified owner email) to list and delete Teachers and Students", async () => {
  const past = new Date(Date.now() - 3000);
  const OWNER_UID = "owner_sagnik_uid";
  const ownerContextDb = testEnv.authenticatedContext(OWNER_UID, {
    email: "owner.test@vidyoxa.edu",
    email_verified: true,
  }).firestore();

  const spoofedOwnerDb = testEnv.authenticatedContext("spoof_uid", {
    email: "nikswag211@gmail.com",
    email_verified: false,
  }).firestore();

  await assertSucceeds(
    teacherDb().collection("users").doc(TEACHER_UID).set({
      userId: TEACHER_UID,
      displayName: "Ananya",
      email: "ananya@vidyoxa.edu",
      role: "TEACHER",
      status: "ACTIVE",
      whatsappPhone: "919999999999",
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(
    studentDb().collection("users").doc(STUDENT_UID).set({
      userId: STUDENT_UID,
      displayName: "Rohan",
      email: "rohan@vidyoxa.edu",
      role: "STUDENT",
      status: "ACTIVE",
      whatsappPhone: "9876543210",
      createdAt: past,
      updatedAt: past,
    })
  );

  // Wrong owner access code fails, and non-owner / spoofed unverified email cannot list or delete users
  await assertFails(
    ownerContextDb.collection("owners").doc(OWNER_UID).set({
      userId: OWNER_UID,
      accessCode: "11114",
      verifiedAt: past,
    })
  );
  await assertFails(
    ownerContextDb.collection("users").where("role", "in", ["TEACHER", "STUDENT"]).get()
  );
  await assertFails(
    spoofedOwnerDb.collection("users").where("role", "in", ["TEACHER", "STUDENT"]).get()
  );
  await assertFails(studentDb().collection("users").doc(TEACHER_UID).delete());
  await assertFails(teacherDb().collection("users").doc(STUDENT_UID).delete());

  // Entering the valid owner access code 44441 grants owner dashboard read/delete access
  await assertSucceeds(
    ownerContextDb.collection("owners").doc(OWNER_UID).set({
      userId: OWNER_UID,
      accessCode: "44441",
      verifiedAt: past,
    })
  );

  // Unfiltered /users list still blocked; filtered Teacher & Student query succeeds
  await assertFails(ownerContextDb.collection("users").get());
  await assertSucceeds(
    ownerContextDb.collection("users").where("role", "in", ["TEACHER", "STUDENT"]).get()
  );

  // Owner can delete both a student and a teacher
  await assertSucceeds(ownerContextDb.collection("users").doc(STUDENT_UID).delete());
  await assertSucceeds(ownerContextDb.collection("users").doc(TEACHER_UID).delete());
});
