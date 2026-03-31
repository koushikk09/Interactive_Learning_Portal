import { Component, OnInit, signal } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';

@Component({
  selector: 'app-all-questions-list',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './all-questions-list.html',
  styleUrl: './all-questions-list.css',
})
export class AllQuestionsList implements OnInit {

  questions = signal<QuestionResponse[]>([]);
  allQuestions = signal<QuestionResponse[]>([]);

  subjectId?: number;
  topicId?: number;
  chapterId?: number;

  constructor(
    private questionService: QuestionService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {

    this.route.queryParams.subscribe(params => {

      this.subjectId = params['subjectId'];
      this.topicId = params['topicId'];
      this.chapterId = params['chapterId'];

      if (this.subjectId && this.topicId && this.chapterId) {

        this.questionService
          .getFilteredQuestions(this.subjectId, this.topicId, this.chapterId)
          .subscribe({
            next: (res: any) => {
              console.log('Received filtered questions response:', res);

              const questions = res.items ?? [];

              this.questions.set(questions);
              this.allQuestions.set(questions);

              console.log('Filtered Questions:', questions);

            },
            error: (err) => {
              console.error('Failed to fetch filtered questions:', err);
            }
          });

      }

    });

  }

  editQuestion(questionId: number): void {
    this.router.navigate([
      '/instructor/test-generator/question-management/update-question',
      questionId
    ]);
  }

  deleteQuestion(questionId: number): void {

    const confirmDelete = confirm('Are you sure you want to delete this question?');
    if (!confirmDelete) return;

    this.questionService.deleteQuestion(questionId).subscribe({
      next: () => {

        this.questions.update(qs =>
          qs.filter(q => q.questionId !== questionId)
        );

        this.allQuestions.update(qs =>
          qs.filter(q => q.questionId !== questionId)
        );

      },
      error: (err) => {
        alert('Failed to delete question. Please try again.');
        console.error('Delete failed:', err);
      }
    });

  }

  clearFilter(): void {
    this.questions.set(this.allQuestions());
  }

}
