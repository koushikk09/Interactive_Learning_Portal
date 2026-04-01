import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PracticeTestsService } from '../../services/practice-tests-service';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';

interface Option {
  optionId: number;
  optionText: string;
}

interface Question {
  attemptQuestionId: number;
  questionId: number;
  questionText: string;
  questionType?: string;
  hint?: string;
  solution?: string;
  correctOptionId?: number;
  correctOptionIds?: number[];
  options: Option[];
}

@Component({
  selector: 'app-practice-test-attempt',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './practice-test-attempt.html',
  styleUrl: './practice-test-attempt.css',
})
export class PracticeTestAttempt implements OnInit {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private practiceTestsService: PracticeTestsService
  ) {}

  questions: Question[] = [];
  currentQuestionIndex = 0;

  selectedAnswers: { [questionId: number]: number[] } = {};
  submittedQuestions = new Set<number>();

  showHint = false;
  showSolution = false;

  answeredQuestions = new Set<number>();

  isSubmitting = false;

  testId!: number;
  response: any;

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex] ?? ({} as Question);
  }

  getQuestionText(questionText: string | null | undefined): string {
    if (!questionText) {
      return '';
    }

    return questionText.replace(/!\[image\]\((.*?)\)/gi, '').trim();
  }

  getQuestionImageUrl(questionText: string | null | undefined): string | null {
    if (!questionText) {
      return null;
    }

    const match = questionText.match(/!\[image\]\((.*?)\)/i);
    const rawUrl = match?.[1];

    if (!rawUrl) {
      return null;
    }

    const trimmed = rawUrl.trim();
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

    return `http://localhost:8080/${trimmed}`;
  }

  get totalQuestions(): number {
    return this.questions.length;
  }

  get attemptedCount(): number {
    return this.answeredQuestions.size;
  }

  get progressPercent(): number {
    if (!this.totalQuestions) return 0;
    return (this.attemptedCount / this.totalQuestions) * 100;
  }

  get isFirstQuestion(): boolean {
    return this.currentQuestionIndex === 0;
  }

  get isLastQuestion(): boolean {
    return this.currentQuestionIndex === this.questions.length - 1;
  }

  ngOnInit(): void {

    this.route.paramMap.subscribe(params => {

      this.testId = Number(params.get('testId'));

      this.loadTest();

    });

  }

  loadTest(): void {

    this.practiceTestsService.getTest(this.testId).subscribe(res => {

      this.response = res;
      console.log("Test Attempt Response:", res);

      this.questions = res.testAttemptQuestions.map((q: any) => ({

        attemptQuestionId: q.id,
        questionId: q.question.id,
        questionText: q.question.questionText,
        questionType: q.question.questionType,
        hint: q.hint,
        solution: q.question.solution,
        correctOptionId: q.question.correctOptionId,
        correctOptionIds: q.question.correctOptionIds ?? (q.question.correctOptionId != null ? [q.question.correctOptionId] : []),

        options: q.question.options.map((opt: any) => ({
          optionId: opt.id,
          optionText: opt.optionText
        }))

      }));

    });

  }

  private isMultiSelectQuestion(): boolean {
    return (this.currentQuestion.questionType ?? '').toUpperCase() === 'MSQ';
  }

  private getCorrectOptionIds(): number[] {
    return this.currentQuestion.correctOptionIds?.length
      ? this.currentQuestion.correctOptionIds
      : this.currentQuestion.correctOptionId != null
        ? [this.currentQuestion.correctOptionId]
        : [];
  }

  selectAnswer(optionId: number) {
    if (this.isCurrentQuestionSubmitted()) {
      return;
    }

    const qId = this.currentQuestion.questionId;
    const currentSelections = this.selectedAnswers[qId] ?? [];
    const nextSelections = this.isMultiSelectQuestion()
      ? (currentSelections.includes(optionId)
          ? currentSelections.filter(id => id !== optionId)
          : [...currentSelections, optionId])
      : [optionId];

    this.selectedAnswers[qId] = nextSelections;

    if (nextSelections.length) {
      this.answeredQuestions.add(this.currentQuestionIndex);
    } else {
      this.answeredQuestions.delete(this.currentQuestionIndex);
    }

  }

  isCurrentQuestionSubmitted(): boolean {
    return this.submittedQuestions.has(this.currentQuestion.questionId);
  }

  hasCurrentSelections(): boolean {
    return (this.selectedAnswers[this.currentQuestion.questionId] ?? []).length > 0;
  }

  submitCurrentAnswer(): void {
    if (this.isCurrentQuestionSubmitted() || !this.hasCurrentSelections() || !this.response?.id || !this.currentQuestion.attemptQuestionId) {
      return;
    }

    const selectedOptionIds = this.selectedAnswers[this.currentQuestion.questionId] ?? [];
    this.submittedQuestions.add(this.currentQuestion.questionId);

    this.practiceTestsService.submitAnswer(
      {
        attemptQuestionId: this.currentQuestion.attemptQuestionId,
        selectedOptionId: selectedOptionIds[0] ?? null,
        selectedOptionIds
      },
      this.response.id
    ).subscribe({
      next: (updatedQuestion) => {
        this.currentQuestion.correctOptionId = updatedQuestion.correctOptionId ?? this.currentQuestion.correctOptionId;
        this.currentQuestion.correctOptionIds = updatedQuestion.correctOptionIds ?? this.currentQuestion.correctOptionIds;
      },
      error: (err) => {
        console.error('Failed to save answer:', err);
        this.submittedQuestions.delete(this.currentQuestion.questionId);
      }
    });
  }

  isSelected(optionId: number) {

    return (this.selectedAnswers[this.currentQuestion.questionId] ?? []).includes(optionId);

  }

  isCorrect(optionId: number) {

    return this.isCurrentQuestionSubmitted() && this.getCorrectOptionIds().includes(optionId);

  }

  isWrong(optionId: number) {

    return (
      this.isCurrentQuestionSubmitted() &&
      this.isSelected(optionId) &&
      !this.getCorrectOptionIds().includes(optionId)
    );

  }

  isAnswerRevealed(): boolean {
    return this.isCurrentQuestionSubmitted();
  }

  getSelectedAnswers(): Option[] {
    const selectedOptionIds = this.selectedAnswers[this.currentQuestion.questionId] ?? [];

    return this.currentQuestion.options.filter(option => selectedOptionIds.includes(option.optionId));
  }

  getCorrectAnswers(): Option[] {
    const correctOptionIds = this.getCorrectOptionIds();
    return this.currentQuestion.options.filter(option => correctOptionIds.includes(option.optionId));
  }

  isCurrentSelectionCorrect(): boolean {
    const selectedOptionIds = this.selectedAnswers[this.currentQuestion.questionId] ?? [];
    const correctOptionIds = this.getCorrectOptionIds();

    if (!selectedOptionIds.length) {
      return false;
    }

    if (!this.isMultiSelectQuestion()) {
      return selectedOptionIds.length === 1 && correctOptionIds.includes(selectedOptionIds[0]);
    }

    return selectedOptionIds.length === correctOptionIds.length
      && selectedOptionIds.every(id => correctOptionIds.includes(id));
  }

  nextQuestion() {

    if (!this.isLastQuestion) {

      this.currentQuestionIndex++;
      this.resetView();

    }

  }

  previousQuestion() {

    if (!this.isFirstQuestion) {

      this.currentQuestionIndex--;
      this.resetView();

    }

  }

  goToQuestion(index: number) {

    this.currentQuestionIndex = index;

    this.resetView();

  }

  resetView() {

    this.showHint = false;
    this.showSolution = false;

  }

  toggleHint() {

    this.showHint = !this.showHint;

    if (this.showHint) {
      this.showSolution = false;
    }

  }

  toggleSolution() {

    this.showSolution = !this.showSolution;

    if (this.showSolution) {
      this.showHint = false;
    }

  }

  submitTest(): void {

    if (this.isSubmitting || !this.response?.id) {
      return;
    }

    this.isSubmitting = true;

    const answers = this.questions
      .filter(q => (this.selectedAnswers[q.questionId] ?? []).length > 0)
      .map(q => ({
        attemptQuestionId: q.attemptQuestionId,
        selectedOptionId: this.selectedAnswers[q.questionId]?.[0] ?? null,
        selectedOptionIds: this.selectedAnswers[q.questionId] ?? []
      }));

    const payload = { answers };

    this.practiceTestsService
      .submitTest(payload, this.response?.id)
      .subscribe({

        next: (res) => {

          this.router.navigate(
            ['/exam/practice-test', this.testId, 'results', res.id],
            { state: { attempt: res } }
          );

        },

        error: (err) => {

          console.error("Submit Error:", err);
          this.isSubmitting = false;

        }

      });

  }

}
