export const TEST_REPORT_MOCK = {

  test: {
    title: "Mock Test - Full Syllabus",
    completedAt: "March 1, 2026 3:45 PM"
  },

  summary: {
    score: 85,
    total: 100,
    rank: 12,
    totalStudents: 850,
    timeTaken: 165,
    maxTime: 180,
    avgTimePerQuestion: 2.75
  },

 subjects: [
  {
    subject: 'Physics',
    correct: 15,
    wrong: 3,
    unattempted: 2,
    timeTaken: 60
  },
  {
    subject: 'Chemistry',
    correct: 12,
    wrong: 5,
    unattempted: 3,
    timeTaken: 45
  },
  {
    subject: 'Maths',
    correct: 18,
    wrong: 1,
    unattempted: 1,
    timeTaken: 60
  }
],
  difficulty: {
    easy: 40,
    medium: 35,
    hard: 25
  },

  weakChapters: [
    { name: "Electromagnetic Induction", correct: 2, total: 5 },
    { name: "Thermodynamics", correct: 4, total: 8 }
  ],

  strongChapters: [
    { name: "Calculus", correct: 9, total: 10 },
    { name: "Organic Reactions", correct: 7, total: 8 }
  ]

};