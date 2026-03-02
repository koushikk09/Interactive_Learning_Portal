import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { ChangeDetectorRef } from '@angular/core';

interface Option {
  id: string;
  label: string;
  text: string;
}

interface Question {
  id: number;
  text: string;
  options: Option[];
  correctAnswer: string;
}

@Component({
  selector: 'app-custom-tests-attempt',
  imports: [CommonModule],
  templateUrl: './custom-tests-attempt.html',
  styleUrls: ['./custom-tests-attempt.css'],
})
export class CustomTestsAttempt implements OnInit, OnDestroy {
  constructor(private route: ActivatedRoute, private cdr: ChangeDetectorRef) {}

  questions: Question[] = [
    { id: 1, text: 'What is the derivative of sin(x)?', options: [
        { id: 'A', label: 'A', text: 'cos(x)' },
        { id: 'B', label: 'B', text: '-cos(x)' },
        { id: 'C', label: 'C', text: '-sin(x)' },
        { id: 'D', label: 'D', text: 'tan(x)' },
      ], correctAnswer: 'A'
    },
    { id: 2, text: 'If f(x) = x³ + 2x² - 5x + 3, what is f\'(x)?', options: [
        { id: 'A', label: 'A', text: '3x² + 4x - 5' },
        { id: 'B', label: 'B', text: '3x² + 2x - 5' },
        { id: 'C', label: 'C', text: 'x² + 4x - 5' },
        { id: 'D', label: 'D', text: '3x³ + 4x - 5' },
      ], correctAnswer: 'A'
    },
    { id: 3, text: 'What is the integral of 2x dx?', options: [
        { id: 'A', label: 'A', text: 'x² + C' },
        { id: 'B', label: 'B', text: '2x² + C' },
        { id: 'C', label: 'C', text: 'x + C' },
        { id: 'D', label: 'D', text: '2 + C' },
      ], correctAnswer: 'A'
    },
    { id: 4, text: 'Which of the following is the limit of (sin x)/x as x → 0?', options: [
        { id: 'A', label: 'A', text: '0' },
        { id: 'B', label: 'B', text: '∞' },
        { id: 'C', label: 'C', text: '1' },
        { id: 'D', label: 'D', text: 'undefined' },
      ], correctAnswer: 'C'
    },
    { id: 5, text: 'What is the second derivative of f(x) = x⁴ - 3x² + 2?', options: [
        { id: 'A', label: 'A', text: '12x² - 6' },
        { id: 'B', label: 'B', text: '4x³ - 6x' },
        { id: 'C', label: 'C', text: '12x - 6' },
        { id: 'D', label: 'D', text: '4x² - 3' },
      ], correctAnswer: 'A'
    }
  ];

  currentQuestionIndex = 0;
  selectedAnswers: { [key: number]: string } = {};
  timeLeft?: number; // undefined if no timer
  private timerInterval?: any;

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex];
  }

  get totalQuestions(): number {
    return this.questions.length;
  }

  get attemptedCount(): number {
    return Object.keys(this.selectedAnswers).length;
  }

  get unattemptedCount(): number {
    return this.totalQuestions - this.attemptedCount;
  }

  get progressPercent(): number {
    return (this.attemptedCount / this.totalQuestions) * 100;
  }

  get formattedTime(): string {
    if (!this.timeLeft) return '';
    const minutes = Math.floor(this.timeLeft / 60);
    const seconds = this.timeLeft % 60;
    return `${minutes.toString().padStart(2,'0')}:${seconds.toString().padStart(2,'0')}`;
  }

  get isFirstQuestion(): boolean {
    return this.currentQuestionIndex === 0;
  }

  get isLastQuestion(): boolean {
    return this.currentQuestionIndex === this.questions.length - 1;
  }

  ngOnInit(): void {
    const timerParam = this.route.snapshot.paramMap.get('timer');

    if (timerParam && !isNaN(parseInt(timerParam))) {
      this.timeLeft = parseInt(timerParam) * 60;
      this.startTimer();
    } else {
      this.timeLeft = undefined; // no timer
    }
  }

  ngOnDestroy(): void {
    this.stopTimer();
  }

  startTimer(): void {
    if (!this.timeLeft || this.timeLeft <= 0) return;

    this.timerInterval = setInterval(() => {
      if (this.timeLeft && this.timeLeft > 0) {
        this.timeLeft--;
        this.cdr.detectChanges();
      } else {
        this.stopTimer();
        this.submitTest();
      }
    }, 1000);
  }

  stopTimer(): void {
    if (this.timerInterval) clearInterval(this.timerInterval);
  }

  selectAnswer(optionId: string): void {
    this.selectedAnswers[this.currentQuestion.id] = optionId;
  }

  getSelectedAnswer(): string | null {
    return this.selectedAnswers[this.currentQuestion.id] || null;
  }

  isSelected(optionId: string): boolean {
    return this.getSelectedAnswer() === optionId;
  }

  goToQuestion(index: number): void {
    this.currentQuestionIndex = index;
  }

  previousQuestion(): void {
    if (!this.isFirstQuestion) this.currentQuestionIndex--;
  }

  nextQuestion(): void {
    if (!this.isLastQuestion) this.currentQuestionIndex++;
  }

  getQuestionStatus(index: number): 'attempted' | 'current' | 'unattempted' {
    if (index === this.currentQuestionIndex) return 'current';
    if (this.selectedAnswers[this.questions[index].id]) return 'attempted';
    return 'unattempted';
  }

  submitTest(): void {
    this.stopTimer();
    alert(`Test submitted! You answered ${this.attemptedCount} out of ${this.totalQuestions} questions.`);
  }
}