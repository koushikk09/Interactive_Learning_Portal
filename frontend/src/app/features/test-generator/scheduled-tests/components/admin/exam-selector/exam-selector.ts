import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  SmeExamPattern,
  SmeExamSummary,
  formatSectionLabel,
  friendlyExamCode,
} from '../../../models/sme-test.models';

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
  @Input() description = 'Pick an exam to load the official pattern, section rules, and marking scheme.';
  @Output() selectedExamCodeChange = new EventEmitter<string>();

  readonly formatSectionLabel = formatSectionLabel;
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

  totalSubjects(): number {
    return this.pattern?.subjects?.length ?? 0;
  }

  trackByExam(_: number, exam: SmeExamSummary): string {
    return exam.examCode;
  }
}

