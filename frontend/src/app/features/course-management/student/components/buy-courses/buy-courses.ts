import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ExamService } from '../../services/exam-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-buy-courses',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './buy-courses.html'
})
export class BuyCoursesComponent implements OnInit {

  exams = signal<any[]>([]);
  selectedExam = signal<any | null>(null);

  courseTypes = [
    {
      id: 1,
      name: 'Video Lectures',
      desc: [
        ' High-quality recorded video classes',
        ' Complete syllabus coverage',
        ' Easy concept explanations',
        ' Study materials included',
        ' Learn anytime at your own pace'
      ]
    },
    {
      id: 3,
      name: 'Test Series',
      desc: [
        ' Full-length mock tests',
        ' Real exam-like experience',
        ' Performance analysis reports',
        ' Detailed solutions provided',
        ' Track your progress easily'
      ]
    },
    {
      id: 2,
      name: 'Worksheets',
      desc: [
        ' Topic-wise practice sheets',
        ' Concept-based questions',
        ' Improves problem-solving skills',
        ' Step-by-step solutions',
        ' Strengthen weak areas'
      ]
    },
    {
      id: 4,
      name: 'Combo Pack',
      desc: [
        ' Video lectures included',
        ' Test series access',
        ' Worksheets for practice',
        ' Complete preparation package',
        ' Additional Feature: Live classes included when all are taken'
      ]
    }
  ];

  constructor(
    private examService: ExamService,
    private router: Router
  ) {}

  ngOnInit() {
    this.examService.getExams().subscribe(data => {
      this.exams.set(data);

      // Default: JEE Main / JEE Mains
      const defaultExam = data.find((e: any) => {
        const examName = String(e?.name ?? '')
          .toLowerCase()
          .replace(/[^a-z0-9]/g, '');
        return examName === 'jeemain' || examName === 'jeemains';
      });

      if (defaultExam) {
        this.selectedExam.set(defaultExam);
      }
    });
  }

  //  Select Exam from dropdown
  selectExam(event: any) {
    const examId = Number(event.target.value ?? 0);
    const exam = this.exams().find(e => e.id === examId);
    this.selectedExam.set(exam);
  }

  //  Navigate to course list
  explore(typeId: number) {
    const exam = this.selectedExam();
    const examId = Number(exam?.id ?? 0);
    if (!examId) {
      return;
    }

    this.router.navigate([
      '/student',
      'buy-courses',
      'course-list',
      examId,
      typeId
    ]);
  }

}
