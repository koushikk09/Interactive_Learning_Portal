/**
 * @author srujana
 * @purpose Mock data for test analytics reports
 * This file provides mock data structures for individual test performance reports including scores, subjects, and chapter insights
 */
export const ANALYTICS_REPORT_MOCK = {

  test: {
    title: "Physics Chapter Test",
    completedAt: "2026-03-01T15:45:00"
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
    { subject: "Physics", correct: 15, wrong: 3, unattempted: 2 },
    { subject: "Chemistry", correct: 12, wrong: 5, unattempted: 3 },
    { subject: "Maths", correct: 18, wrong: 1, unattempted: 1 }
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