import { Component, OnInit, ChangeDetectorRef, signal } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-all-questions-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './all-questions-list.html',
  styleUrl: './all-questions-list.css',
})
export class AllQuestionsList implements OnInit {

  questions = signal<QuestionResponse[]>([]);

  constructor(
    private questionService: QuestionService,
    private cdr: ChangeDetectorRef,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadQuestions();
  }

  loadQuestions(): void {
    this.questionService.getAllQuestions().subscribe({
      next: (data: QuestionResponse[]) => {
        this.questions.set(data);
        console.log('API Response:', data);
      },
      error: (err) => {
        console.error('Error fetching questions:', err);
      }
    });
  }

  editQuestion(questionNumber: number): void {
    this.router.navigate(['/test-generator/question-management/create-question', questionNumber]);
  }

  deleteQuestion(questionNumber: number): void {

    const confirmDelete = confirm('Are you sure you want to delete this question?');
    if (!confirmDelete) return;

    this.questionService.deleteQuestion(questionNumber).subscribe({
      next: () => {
        this.questions.update(qs =>
          qs.filter(q => q.questionNumber !== questionNumber)
        );
      },
      error: (err) => {
        console.error('Delete failed:', err);
      }
    });

  }

}