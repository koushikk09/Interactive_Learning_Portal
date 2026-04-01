import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CustomTestsService } from '../../../services/custom-tests-service';

interface AttemptOption {
  id: number;
  optionText: string;
}

interface AttemptQuestionDetails {
  questionText: string;
  marks: number | null;
  options: AttemptOption[];
}

interface AttemptQuestion {
  id: number;
  question: AttemptQuestionDetails;
  selectedOptionId: number | null;
  correct: boolean;
  marksObtained: number | null;
  maxMarks: number | null;
}

interface AttemptResult {
  id: number;
  testId: number;
  score: number | null;
  totalQuestions: number | null;
  startedAt: string | null;
  completedAt: string | null;
  testAttemptQuestions: AttemptQuestion[];
}

@Component({
  selector: 'app-custom-tests-results',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './custom-tests-results.html',
  styleUrls: ['./custom-tests-results.css']
})
export class CustomTestsResults implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private customTestsService: CustomTestsService
  ) {}

  isLoading = signal(true);
  errorMessage = '';
  attempt: AttemptResult | null = null;
  testId!: number;
  attemptId!: number;

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.testId = Number(params.get('testId'));
      this.attemptId = Number(params.get('attemptId'));

      const stateAttempt = history.state?.attempt as AttemptResult | undefined;

      if (stateAttempt?.id === this.attemptId) {
        this.attempt = stateAttempt;
      }

      this.loadAttempt();
    });
  }

  get questions(): AttemptQuestion[] {
    return this.attempt?.testAttemptQuestions ?? [];
  }

  get totalQuestions(): number {
    return this.attempt?.totalQuestions ?? this.questions.length;
  }

  get answeredQuestions(): number {
    return this.questions.filter(question => question.selectedOptionId != null).length;
  }

  get correctAnswers(): number {
    return this.questions.filter(question => question.correct).length;
  }

  get wrongAnswers(): number {
    return this.questions.filter(
      question => question.selectedOptionId != null && !question.correct
    ).length;
  }

  get unattemptedQuestions(): number {
    return Math.max(this.totalQuestions - this.answeredQuestions, 0);
  }

  get obtainedMarks(): number {
    if (this.attempt?.score != null) {
      return this.attempt.score;
    }

    return this.questions.reduce(
      (total, question) => total + (question.marksObtained ?? 0),
      0
    );
  }

  get totalMarks(): number {
    const derivedMarks = this.questions.reduce((total, question) => {
      if (question.maxMarks != null) {
        return total + question.maxMarks;
      }

      return total + (question.question?.marks ?? 1);
    }, 0);

    return derivedMarks || this.totalQuestions;
  }

  get percentage(): number {
    if (!this.totalMarks) {
      return 0;
    }

    return Math.round((this.obtainedMarks / this.totalMarks) * 100);
  }

  get donutBackground(): string {
    if (!this.totalQuestions) {
      return 'conic-gradient(#cbd5e1 0 100%)';
    }

    const correctEnd = (this.correctAnswers / this.totalQuestions) * 100;
    const wrongEnd = correctEnd + (this.wrongAnswers / this.totalQuestions) * 100;

    return `conic-gradient(
      #22c55e 0% ${correctEnd}%,
      #ef4444 ${correctEnd}% ${wrongEnd}%,
      #cbd5e1 ${wrongEnd}% 100%
    )`;
  }

  loadAttempt(): void {
    this.isLoading.set(true);
    this.errorMessage = '';
    
  console.log('Loading attempt ID:', this.attemptId);
    this.customTestsService.getAttempt(this.attemptId).subscribe({
      next: (attempt) => {
         console.log('Attempt API response:', attempt);
        this.attempt = attempt;
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Failed to load custom test result:', error);
        this.errorMessage = 'Unable to load the result right now.';
        this.isLoading.set(false);
      }
    });
  }

 goBackToCustomTests(): void {

  // ✅ If opened from another window
  if (window.opener) {

    // 👉 Redirect parent window
    window.opener.location.href = '/student/test-generator?tab=custom';

    // 👉 Focus parent
    window.opener.focus();

    // 👉 Close current exam window
    window.close();

  } else {

    // fallback (if no opener)
    this.router.navigate(
      ['/student/test-generator'],
      { queryParams: { tab: 'custom' } }
    );
  }
}

  getSelectedOptionText(question: AttemptQuestion): string {
    return question.question?.options?.find(
      option => option.id === question.selectedOptionId
    )?.optionText ?? 'Not answered';
  }

  getStatusLabel(question: AttemptQuestion): string {
    if (question.selectedOptionId == null) {
      return 'Unanswered';
    }

    return question.correct ? 'Correct' : 'Wrong';
  }

}
