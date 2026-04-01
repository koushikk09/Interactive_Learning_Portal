import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import {
  SectionSelection,
  SectionValidationRequest,
  SmeExamPatternSubject,
  SmeTestSectionProgress,
  SmeTestSubjectProgress,
  formatSectionLabel,
  percentage,
  sectionKey,
} from '../../../models/sme-test.models';

@Component({
  selector: 'app-subject-sections',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './subject-sections.html',
})
export class SubjectSectionsComponent {
  @Input() subjects: SmeTestSubjectProgress[] = [];
  @Input() patternSubjects: SmeExamPatternSubject[] = [];
  @Input() activeSelectionKey = '';
  @Output() sectionSelected = new EventEmitter<SectionSelection>();
  @Output() validateSection = new EventEmitter<SectionValidationRequest>();

  readonly percentage = percentage;
  readonly formatSectionLabel = formatSectionLabel;

  patternSection(subjectId: number, section: SmeTestSectionProgress) {
    return this.patternSubjects
      .find(subject => subject.subjectId === subjectId)
      ?.sections.find(candidate => sectionKey(subjectId, candidate.sectionName, candidate.questionType) === sectionKey(subjectId, section.sectionName, section.questionType));
  }

  selectSection(subject: SmeTestSubjectProgress, section: SmeTestSectionProgress): void {
    this.sectionSelected.emit({
      subjectId: subject.subjectId,
      subjectName: subject.subjectName,
      sectionName: section.sectionName,
      questionType: section.questionType,
    });
  }

  requestValidation(subject: SmeTestSubjectProgress, section: SmeTestSectionProgress): void {
    this.validateSection.emit({
      subjectId: subject.subjectId,
      sectionName: section.sectionName,
    });
  }

  isActive(subject: SmeTestSubjectProgress, section: SmeTestSectionProgress): boolean {
    return this.activeSelectionKey === sectionKey(subject.subjectId, section.sectionName, section.questionType);
  }

  subjectCompletion(subject: SmeTestSubjectProgress): { added: number; required: number } {
    return subject.sections.reduce(
      (acc, section) => {
        acc.added += section.addedCount ?? 0;
        acc.required += section.requiredCount ?? 0;
        return acc;
      },
      { added: 0, required: 0 },
    );
  }
}

