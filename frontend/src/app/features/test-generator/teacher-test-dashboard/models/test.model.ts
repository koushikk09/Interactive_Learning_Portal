export interface TestModel {

  id: number
  title: string
  subject: string

  date: string
  time: string

  duration: number
  questions: number
  enrolled: number

  status: 'Upcoming' | 'Scheduled'
}