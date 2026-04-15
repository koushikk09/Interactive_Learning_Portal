import { Component, OnInit, signal } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';
import { OptionResponse } from '../../models/option-response.model';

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
  currentUserId = Number(sessionStorage.getItem('userId') || 0);
  currentPage = signal(0);
  pageSize = signal(20);
  totalPages = signal(0);
  totalQuestions = signal(0);

  subjectId?: number;
  topicId?: number;
  chapterId?: number;

  constructor(
    private questionService: QuestionService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.currentUserId = Number(sessionStorage.getItem('userId') || 0);

    this.route.queryParams.subscribe(params => {

      this.subjectId = params['subjectId'] ? Number(params['subjectId']) : undefined;
      this.topicId = params['topicId'] ? Number(params['topicId']) : undefined;
      this.chapterId = params['chapterId'] ? Number(params['chapterId']) : undefined;

      const request$ =
        this.subjectId && this.topicId && this.chapterId
          ? this.questionService.getFilteredQuestions(this.subjectId, this.topicId, this.chapterId)
          : this.questionService.getQuestionPage(this.currentPage(), this.pageSize());

      request$.subscribe({
        next: (res: any) => {
          const questions = res.items ?? res.content ?? [];
          this.questions.set(questions);
          this.allQuestions.set(questions);
          
          // Set pagination info
          if (res.totalElements) {
            this.totalQuestions.set(res.totalElements);
            this.totalPages.set(Math.ceil(res.totalElements / this.pageSize()));
          }
        },
        error: (err) => {
          console.error('Failed to fetch questions:', err);
        }
      });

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

  canEditQuestion(question: QuestionResponse): boolean {
    return !!this.currentUserId && !!question?.createdBy && Number(question.createdBy) === this.currentUserId;
  }

  canDeleteQuestion(_question: QuestionResponse): boolean {
    return this.currentUserId > 0;
  }

  getOptions(question: QuestionResponse): OptionResponse[] {
    return question.options ?? [];
  }

  resolveImageUrl(url: string | null | undefined): string | null {
    if (!url) {
      return null;
    }

    const trimmed = url.trim();
    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('data:') ||
      trimmed.startsWith('blob:')
    ) {
      return trimmed;
    }

    if (trimmed.startsWith('/')) {
      return `http://localhost:8080${trimmed}`;
    }

    return `http://localhost:8080/api/files/${trimmed}`;
  }

  getQuestionImageUrl(questionText: string): string | null {
    const match = questionText?.match(/!\[image\]\((.*?)\)/i);
    return this.resolveImageUrl(match?.[1] ?? null);
  }

  getCorrectBooleanAnswer(question: QuestionResponse): string {
    return this.getOptions(question).find(opt => opt.correct)?.optionText ?? 'N/A';
  }

  nextPage(): void {
    if (this.currentPage() < this.totalPages() - 1) {
      this.currentPage.set(this.currentPage() + 1);
      this.loadPage();
    }
  }

  prevPage(): void {
    if (this.currentPage() > 0) {
      this.currentPage.set(this.currentPage() - 1);
      this.loadPage();
    }
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages()) {
      this.currentPage.set(page);
      this.loadPage();
    }
  }

  loadPage(): void {
    const request$ =
      this.subjectId && this.topicId && this.chapterId
        ? this.questionService.getFilteredQuestions(this.subjectId, this.topicId, this.chapterId)
        : this.questionService.getQuestionPage(this.currentPage(), this.pageSize());

    request$.subscribe({
      next: (res: any) => {
        const questions = res.items ?? res.content ?? [];
        this.questions.set(questions);
        
        if (res.totalElements) {
          this.totalQuestions.set(res.totalElements);
          this.totalPages.set(Math.ceil(res.totalElements / this.pageSize()));
        }
      },
      error: (err) => {
        console.error('Failed to fetch questions:', err);
      }
    });
  }

}
