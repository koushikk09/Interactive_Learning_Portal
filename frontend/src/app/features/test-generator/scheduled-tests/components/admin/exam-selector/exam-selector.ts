import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { SmeExamPattern, SmeExamSummary, friendlyExamCode } from '../../../models/sme-test.models';

@Component({
  selector: 'app-exam-selector',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './exam-selector.html',
})
export class ExamSelectorComponent {
  @Input() exams: SmeExamSummary[] = [];
  @Input() selectedExamCode = '';
  @Input() pattern: SmeExamPattern | null = null;
  @Input() loading = false;
  @Input() compact = false;
  @Input() title = 'Exam blueprint';
  @Output() selectedExamCodeChange = new EventEmitter<string>();

  readonly friendlyExamCode = friendlyExamCode;

  onSelectionChange(examCode: string): void {
    this.selectedExamCodeChange.emit(examCode);
  }

  totalQuestions(): number {
    return (this.pattern?.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.questionCount ?? 0), 0),
      0,
    );
  }

  trackByExam(_: number, exam: SmeExamSummary): string {
    return exam.examCode;
  }
}

