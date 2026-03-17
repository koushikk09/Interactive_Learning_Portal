import { Component, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';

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
    public questionService: QuestionService
  ) {}

  ngOnInit() {
    this.questionService.loadQuestions(); // ✅ load once
  }

  // ✅ Getter for cleaner usage
  get questions() {
    return this.questionService.questions;
  }

  // ✅ Computed Question Banks
  questionBanks = computed<QuestionBank[]>(() => {

    const questions = this.questions();
    const map = new Map<string, QuestionBank>();

    questions.forEach((q: QuestionResponse) => {

      const key = `${q.subjectName}-${q.topicName}-${q.chapterName}`;

      if (!map.has(key)) {
        map.set(key, {
          subject: q.subjectName,
          topic: q.topicName,
          chapter: q.chapterName,
          questions: 0,
          difficulty: this.mapDifficulty(q.difficulty)
        });
      }

      map.get(key)!.questions++;

    });

    return Array.from(map.values());

  });

  // ✅ Stats
  totalQuestions = computed(() => this.questions().length);

  totalBanks = computed(() => this.questionBanks().length);

  totalSubjects = computed(() =>
    new Set(this.questions().map((q: QuestionResponse) => q.subjectName)).size
  );

  // ✅ Difficulty Mapping (Backend → UI)
  mapDifficulty(level: string): 'Easy' | 'Medium' | 'Hard' {
    switch (level) {
      case 'EASY': return 'Easy';
      case 'MEDIUM': return 'Medium';
      case 'HARD': return 'Hard';
      default: return 'Medium';
    }
  }

  // ✅ Difficulty Badge Class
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