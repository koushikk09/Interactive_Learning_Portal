export interface SubjectPerformance {

  subject: string

  correct: number

  wrong: number

  unattempted: number

  timeTaken: number        // minutes spent in this subject
  questions: number        // total questions in this subject

}