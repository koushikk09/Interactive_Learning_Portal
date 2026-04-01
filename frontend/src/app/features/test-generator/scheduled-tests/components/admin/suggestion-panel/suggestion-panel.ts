import { CommonModule } from '@angular/common';
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { FormsModule } from '@angular/forms';
import {
  LookupOption,
  SME_DIFFICULTY_OPTIONS,
  SME_QUESTION_TYPE_OPTIONS,
  SmeSuggestRequest,
  SmeSuggestionSection,
  formatSectionLabel,
} from '../../../models/sme-test.models';
import { QuestionCardComponent } from '../question-card/question-card';

@Component({
  selector: 'app-suggestion-panel',
  standalone: true,
  imports: [CommonModule, FormsModule, QuestionCardComponent],
  templateUrl: './suggestion-panel.html',
})
export class SuggestionPanelComponent {
  @Input() sections: SmeSuggestionSection[] = [];
  @Input() availableSubjects: LookupOption[] = [];
  @Input() busy = false;
  @Input() applyBusy = false;
  @Output() generate = new EventEmitter<SmeSuggestRequest>();
  @Output() autoFill = new EventEmitter<SmeSuggestRequest>();
  @Output() applySection = new EventEmitter<SmeSuggestionSection>();
  @Output() applyAll = new EventEmitter<SmeSuggestionSection[]>();
  @Output() previewQuestion = new EventEmitter<number>();

  readonly difficulties = [...SME_DIFFICULTY_OPTIONS];
  readonly questionTypes = [...SME_QUESTION_TYPE_OPTIONS];
  readonly formatSectionLabel = formatSectionLabel;

  request: SmeSuggestRequest = {
    difficulties: [],
    questionTypes: [],
    subjectIds: [],
    topicIds: [],
    chapterIds: [],
    maxPerSection: 3,
    apply: false,
  };

  toggleDifficulty(value: string): void {
    this.request.difficulties = this.toggleValue(this.request.difficulties, value);
  }

  toggleQuestionType(value: string): void {
    this.request.questionTypes = this.toggleValue(this.request.questionTypes, value);
  }

  toggleSubject(value: number): void {
    this.request.subjectIds = this.toggleValue(this.request.subjectIds, value);
  }

  requestSuggestions(): void {
    this.generate.emit({ ...this.request, apply: false });
  }

  requestAutoFill(): void {
    this.autoFill.emit({ ...this.request, apply: true });
  }

  emitPreview(questionId: number): void {
    this.previewQuestion.emit(questionId);
  }

  private toggleValue<T>(values: T[] | undefined, value: T): T[] {
    const currentValues = values ?? [];
    return currentValues.includes(value) ? currentValues.filter(item => item !== value) : [...currentValues, value];
  }
}

