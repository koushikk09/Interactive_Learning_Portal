import { Component, OnInit, signal } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';

@Component({
  selector: 'app-all-questions-list',
  standalone: true,
  imports: [CommonModule,LatexComponent],
  templateUrl: './all-questions-list.html',
  styleUrl: './all-questions-list.css',
})
export class AllQuestionsList implements OnInit {

  // ✅ Signals
  questions = signal<QuestionResponse[]>([]);
  allQuestions = signal<QuestionResponse[]>([]);

  // ✅ Filters
  subject?: string;
  topic?: string;
  chapter?: string;
  subjectId?: number;
  topicId?: number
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

      // ✅ Call filtered API
      if (this.subjectId && this.topicId && this.chapterId) {

        this.questionService
          .getFilteredQuestions(this.subjectId, this.topicId, this.chapterId)
          .subscribe({
            next: (res: QuestionResponse[]) => {
              this.questions.set(res);
              this.allQuestions.set(res);
              console.log('Filtered Questions:', res);
            },
            error: (err) => {
              console.error('Failed to fetch filtered questions:', err);
            }
          });

      }

    });

  }

  // ✅ Edit (unchanged)
  editQuestion(questionNumber: number): void {
    this.router.navigate([
      'instructor/test-generator/question-management/update-question',
      questionNumber
    ]);
  }

  // ✅ Delete (unchanged)
  deleteQuestion(questionNumber: number): void {

    const confirmDelete = confirm('Are you sure you want to delete this question?');
    if (!confirmDelete) return;

    this.questionService.deleteQuestion(questionNumber).subscribe({
      next: (res) => {
        console.log('Delete response:', res);
        this.questions.update(qs =>
          qs.filter(q => q.questionNumber !== questionNumber)
        );

        this.allQuestions.update(qs =>
          qs.filter(q => q.questionNumber !== questionNumber)
        );
      },
      error: (err) => {
        alert('Failed to delete question. Please try again.');
        console.error('Delete failed:', err);
      }
    });

  }

  // ✅ Clear Filter (optional)
  clearFilter(): void {
    this.questions.set(this.allQuestions());
  }

}