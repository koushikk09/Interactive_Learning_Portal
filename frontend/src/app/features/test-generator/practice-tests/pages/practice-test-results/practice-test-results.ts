import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PracticeTestsService } from '../../services/practice-tests-service';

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
  selectedOptionIds?: number[] | null;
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
  selector: 'app-practice-test-results',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './practice-test-results.html',
  styleUrls: ['./practice-test-results.css']
})
export class PracticeTestResults implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private practiceTestsService: PracticeTestsService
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
    return this.questions.filter(question =>
      question.selectedOptionId != null || (question.selectedOptionIds?.length ?? 0) > 0
    ).length;
  }

  get correctAnswers(): number {
    return this.questions.filter(question => question.correct).length;
  }

  get wrongAnswers(): number {
    return this.questions.filter(
      question => (question.selectedOptionId != null || (question.selectedOptionIds?.length ?? 0) > 0) && !question.correct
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

    this.practiceTestsService.getAttempt(this.attemptId).subscribe({
      next: (attempt) => {
        this.attempt = attempt;
        this.isLoading.set(false);
      },
      error: (error) => {
        console.error('Failed to load practice test result:', error);
        this.errorMessage = 'Unable to load the result right now.';
        this.isLoading.set(false);
      }
    });
  }

  goBackToPracticeTests(): void {
    this.router.navigate(
      ['/student/test-generator'],
      { queryParams: { tab: 'practice' } }
    );
  }

  getSelectedOptionText(question: AttemptQuestion): string {
    const selectedOptionIds = question.selectedOptionIds?.length
      ? question.selectedOptionIds
      : question.selectedOptionId != null
        ? [question.selectedOptionId]
        : [];

    const selectedTexts = question.question?.options
      ?.filter(option => selectedOptionIds.includes(option.id))
      .map(option => option.optionText) ?? [];

    return selectedTexts.length ? selectedTexts.join(', ') : 'Not answered';
  }

  getSelectedOptionIds(question: AttemptQuestion): number[] {
    return question.selectedOptionIds?.length
      ? question.selectedOptionIds
      : question.selectedOptionId != null
        ? [question.selectedOptionId]
        : [];
  }

  getStatusLabel(question: AttemptQuestion): string {
    if (question.selectedOptionId == null && !(question.selectedOptionIds?.length ?? 0)) {
      return 'Unanswered';
    }

    return question.correct ? 'Correct' : 'Wrong';
  }

}
