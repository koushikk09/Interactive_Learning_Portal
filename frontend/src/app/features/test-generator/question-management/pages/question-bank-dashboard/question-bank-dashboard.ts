import { Component, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { QuestionService } from '../../services/question.service';

interface QuestionBank {
  subject: string;
  topic: string;
  chapter: string;
  questions: number;
  difficulty: 'Easy' | 'Medium' | 'Hard';
}

@Component({
  selector: 'app-question-bank-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './question-bank-dashboard.html'
})
export class QuestionBankDashboard {

  constructor(
    private router: Router,
    private questionService: QuestionService
  ) {}

  // ✅ Store full summary response
  summary = signal<any>(null);

  ngOnInit() {
    this.questionService.getQuestionSummary().subscribe({
      next: (res) => {
        this.summary.set(res);
      },
      error: (err) => {
        console.error('Failed to load question summary:', err);
      }
    });
  }

  // ✅ Convert backend banks → UI model
  questionBanks = computed<QuestionBank[]>(() => {
    const data = this.summary();
    if (!data) return [];

    return data.banks.map((b: any) => ({
      subject: b.subjectName,
      topic: b.topicName,
      chapter: b.chapterName,
      questions: b.questionCount,
      difficulty: this.mapDifficulty(b.difficulty)
    }));
  });

  // ✅ Stats (direct from backend)
  totalQuestions = computed(() => this.summary()?.totalQuestions ?? 0);

  totalBanks = computed(() => this.summary()?.questionBanks ?? 0);

  totalSubjects = computed(() => this.summary()?.subjects ?? 0);

  // ✅ Difficulty Mapping
  mapDifficulty(level: string): 'Easy' | 'Medium' | 'Hard' {
    switch (level) {
      case 'EASY': return 'Easy';
      case 'MEDIUM': return 'Medium';
      case 'HARD': return 'Hard';
      default: return 'Medium';
    }
  }

  // ✅ Difficulty Badge
  getDifficultyClass(level: string): string {
    switch (level) {
      case 'Easy': return 'bg-green-100 text-green-600';
      case 'Medium': return 'bg-yellow-100 text-yellow-600';
      case 'Hard': return 'bg-red-100 text-red-600';
      default: return '';
    }
  }

  // ✅ Navigation
  viewQuestions(bank: QuestionBank) {
    this.router.navigate(
      ['/instructor/test-generator/question-management/all-questions'],
      {
        queryParams: {
          subject: bank.subject,
          topic: bank.topic,
          chapter: bank.chapter
        }
      }
    );
  }

  goToCreateQuestion() {
    this.router.navigate([
      '/instructor/test-generator/question-management/create-question'
    ]);
  }

  gotoUploadBulk() {
    this.router.navigate([
      '/instructor/test-generator/question-management/upload-bulk'
    ]);
  }

}