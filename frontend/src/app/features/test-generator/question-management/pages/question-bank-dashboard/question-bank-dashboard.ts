import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

interface QuestionBank {
  subject: string;
  title: string;
  questions: number;
  difficulty: 'Easy' | 'Medium' | 'Hard';
  lastUpdated: string;
}

@Component({
   selector: 'app-question-bank-dashboard',
  standalone: true,
  imports: [CommonModule],

  templateUrl: './question-bank-dashboard.html'
})
export class QuestionBankDashboard {

  constructor(private router:Router) {}

  // 🔹 Top Stats (Static)
  totalQuestions = 193;
  totalBanks = 5;
  totalSubjects = 4;

  // 🔹 Static Question Bank Data
  questionBanks: QuestionBank[] = [
    {
      subject: 'Mathematics',
      title: 'Calculus - Derivatives',
      questions: 45,
      difficulty: 'Medium',
      lastUpdated: 'Feb 25, 2026'
    },
    {
      subject: 'Physics',
      title: 'Mechanics - Laws of Motion',
      questions: 38,
      difficulty: 'Hard',
      lastUpdated: 'Feb 24, 2026'
    },
    {
      subject: 'Chemistry',
      title: 'Organic - Reaction Mechanisms',
      questions: 52,
      difficulty: 'Medium',
      lastUpdated: 'Feb 23, 2026'
    },
    {
      subject: 'Mathematics',
      title: 'Algebra - Quadratic Equations',
      questions: 30,
      difficulty: 'Easy',
      lastUpdated: 'Feb 22, 2026'
    },
    {
      subject: 'Biology',
      title: 'Cell Biology - Mitosis',
      questions: 28,
      difficulty: 'Medium',
      lastUpdated: 'Feb 21, 2026'
    }
  ];

  // 🔹 Difficulty Badge Color
  getDifficultyClass(level: string): string {
    switch (level) {
      case 'Easy':
        return 'bg-green-100 text-green-600';
      case 'Medium':
        return 'bg-yellow-100 text-yellow-600';
      case 'Hard':
        return 'bg-red-100 text-red-600';
      default:
        return '';
    }
  }
  goToCreateQuestion() {
  this.router.navigate(['/test-generator/question-management/create-question']);
}
}