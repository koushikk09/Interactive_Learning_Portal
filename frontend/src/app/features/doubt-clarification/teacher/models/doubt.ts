export interface Doubt {
  id: number;
  studentId: number;
  studentName: string;
  subjectId: number;
  subjectName: string;
  title: string;
  questionText: string;
  status: 'OPEN' | 'RESPONDED' | 'RESOLVED';
  resolved: boolean;
  createdAt: string;
  totalResponseCount: number;
}