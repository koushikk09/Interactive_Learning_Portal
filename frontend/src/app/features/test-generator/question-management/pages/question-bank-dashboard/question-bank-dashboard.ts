import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterLink } from '@angular/router';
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
  imports: [CommonModule,],

  templateUrl: './question-bank-dashboard.html'
})
export class QuestionBankDashboard {

  constructor(private router:Router, private questionService: QuestionService) {}

  // 🔹 Top Stats (Static)
  totalQuestions = 193;
  totalBanks = 5;
  totalSubjects = 4;

  // 🔹 Static Question Bank Data
 questionBanks: QuestionBank[] = [];

 ngOnInit() {
  this.questionService.getAllQuestions().subscribe(res => {
    this.generateQuestionBanks(res);
  });
}


 generateQuestionBanks(questions: any[]) {

  const map = new Map<string, QuestionBank>();

  questions.forEach(q => {

    const key = `${q.subjectName}-${q.topicName}-${q.chapterName}`;

    if (!map.has(key)) {
      map.set(key, {
        subject: q.subjectName,
        topic: q.topicName,
        chapter: q.chapterName,
        questions: 0,
        difficulty: q.difficulty
      });
    }

    map.get(key)!.questions++;

  });

  this.questionBanks = Array.from(map.values());

  // Stats
  this.totalQuestions = questions.length;
  this.totalBanks = this.questionBanks.length;
  this.totalSubjects = new Set(questions.map(q => q.subjectName)).size;
}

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
  viewQuestions(bank: any) {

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
  this.router.navigate(['/instructor/test-generator/question-management/create-question']);
}
gotoUploadBulk() {
  this.router.navigate(['/instructor/test-generator/question-management/upload-bulk']);  
}
}