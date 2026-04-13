import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, switchMap, tap } from 'rxjs';
import { ExamSelectorComponent } from '../../../components/admin/exam-selector/exam-selector';
import { ExamsService } from '../../../services/exams.service';
import { SmeTestsService } from '../../../services/sme-tests.service';
import { scheduledTestsLink } from '../../../services/sme-route.helper';
import {
  SmeExamPattern,
  SmeExamPatternSection,
  SmeExamPatternUpsertRequest,
  SmeExamPatternSubject,
  SmeExamSummary,
  SME_QUESTION_TYPE_OPTIONS,
  friendlyExamCode,
  parseApiError,
} from '../../../models/sme-test.models';

type PatternMode = 'existing' | 'custom';
type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-create-sme-test-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ExamSelectorComponent],
  templateUrl: './create-sme-test.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateSmeTestPage {
  private readonly fb = inject(FormBuilder);
  private readonly examsService = inject(ExamsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(false);
  readonly patternLoading = signal(false);
  readonly savingPattern = signal(false);
  readonly creating = signal(false);
  readonly exams = signal<SmeExamSummary[]>([]);
  readonly pattern = signal<SmeExamPattern | null>(null);
  readonly patternDraft = signal<SmeExamPattern | null>(null);
  readonly patternMode = signal<PatternMode>('existing');
  readonly toast = signal<ToastState>(null);
  readonly questionTypes = [...SME_QUESTION_TYPE_OPTIONS];
  readonly scheduledTestsLink = scheduledTestsLink;
  readonly initialPatternMode: PatternMode;

  readonly form = this.fb.nonNullable.group({
    examCode: ['', Validators.required],
    testName: ['', [Validators.required, Validators.minLength(4)]],
    instructions: ['Attempt every section according to the selected pattern.'],
  });

  constructor() {
    this.initialPatternMode = this.route.snapshot.queryParamMap.get('mode') === 'new' ? 'custom' : 'existing';
    this.patternMode.set(this.initialPatternMode);
    this.loadExams();
  }
  friendlyExamCode = friendlyExamCode;

  activePattern(): SmeExamPattern | null {
    return this.patternMode() === 'custom' ? this.patternDraft() : this.pattern();
  }

  activeSubjects(): SmeExamPatternSubject[] {
    return this.activePattern()?.subjects ?? [];
  }

  totalQuestions(): number {
    return this.getPatternQuestionTotal(this.activePattern());
  }

  selectExam(examCode: string): void {
    this.form.patchValue({ examCode });
    if (this.initialPatternMode === 'existing') {
      this.patternMode.set('existing');
    }
    this.patternDraft.set(null);

    if (!examCode) {
      this.pattern.set(null);
      return;
    }

    this.patternLoading.set(true);
    this.examsService
      .getExamPattern(examCode)
      .pipe(
        finalize(() => this.patternLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: pattern => {
          this.pattern.set(pattern);
          this.patternDraft.set(this.clonePattern(pattern));

          if (!this.form.controls.testName.value.trim()) {
            this.form.patchValue({
              testName: `${pattern.examName || friendlyExamCode(pattern.examCode)} Mock ${new Date().getFullYear()}`,
            });
          }
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  setPatternMode(mode: PatternMode): void {
    this.patternMode.set(mode);
    if (mode === 'custom' && !this.patternDraft()) {
      this.patternDraft.set(this.clonePattern(this.pattern()));
    }

    if (mode === 'custom') {
      this.updateDraft(draft => {
        if (!draft.version || draft.version === 'FIXED' || draft.version === 'DEFAULT') {
          draft.version = this.generateCustomVersion();
        }
      });
    }
  }

  resetPatternDraft(): void {
    const source = this.pattern();
    if (!source) {
      return;
    }

    this.patternDraft.set(this.clonePattern(source));
    this.showToast('success', 'Pattern draft reset to the current exam pattern.');
  }

  addSection(subjectIndex: number): void {
    this.updateDraft(draft => {
      const subject = draft.subjects[subjectIndex];
      if (!subject) {
        return;
      }

      const nextIndex = subject.sections.length + 1;
      const template = subject.sections[0] || this.defaultSection(nextIndex);
      subject.sections = [
        ...subject.sections,
        {
          sectionName: `Section ${nextIndex}`,
          questionType: template.questionType || 'MCQ',
          questionCount: template.questionCount ?? 0,
          marksPerQuestion: template.marksPerQuestion ?? 1,
          negativeMarks: template.negativeMarks ?? 0,
        },
      ];
    });
  }

  removeSection(subjectIndex: number, sectionIndex: number): void {
    this.updateDraft(draft => {
      const subject = draft.subjects[subjectIndex];
      if (!subject || subject.sections.length <= 1) {
        return;
      }

      subject.sections = subject.sections.filter((_, index) => index !== sectionIndex);
    });
  }

  updatePatternField(field: keyof Pick<SmeExamPattern, 'examName' | 'version' | 'durationMinutes'>, value: string): void {
    this.updateDraft(draft => {
      if (field === 'durationMinutes') {
        draft[field] = value === '' ? 0 : Number(value);
        return;
      }

      draft[field] = value;
    });
  }

  updateSectionField(
    subjectIndex: number,
    sectionIndex: number,
    field: keyof SmeExamPatternSection,
    value: string,
  ): void {
    this.updateDraft(draft => {
      const section = draft.subjects[subjectIndex]?.sections[sectionIndex];
      if (!section) {
        return;
      }

      if (field === 'questionCount' || field === 'marksPerQuestion') {
        section[field] = value === '' ? 0 : Number(value);
        return;
      }

      if (field === 'negativeMarks') {
        section[field] = value === '' ? null : Number(value);
        return;
      }

      section[field] = value as never;
    });
  }

  createTest(): void {
    const examCode = this.form.controls.examCode.value;
    this.form.markAllAsTouched();

    if (!examCode || this.form.invalid || !this.pattern()) {
      this.showToast('error', 'Pick an exam and confirm the pattern before creating the draft.');
      return;
    }

    const payload = {
      examCode,
      testName: this.form.controls.testName.value.trim(),
      instructions: this.form.controls.instructions.value.trim(),
    };

    this.creating.set(true);

    const createRequest$ =
      this.patternMode() === 'custom'
        ? this.savePatternDraft$(examCode).pipe(switchMap(() => this.testsService.createTest(payload)))
        : this.testsService.createTest(payload);

    createRequest$
      .pipe(
        finalize(() => this.creating.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: test => {
          this.showToast('success', `${test.testName} created.`);
          this.router.navigate(this.scheduledTestsLink(test.testId, 'builder'));
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  savePatternDraft(): void {
    const examCode = this.form.controls.examCode.value;
    if (!examCode) {
      this.showToast('error', 'Pick an exam before saving a custom pattern.');
      return;
    }

    this.savePatternDraft$(examCode)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: saved => {
          this.pattern.set(saved);
          this.patternDraft.set(this.clonePattern(saved));
          this.showToast('success', 'Custom pattern saved.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  getDurationLabel(): string {
    const minutes = this.patternDraft()?.durationMinutes ?? this.pattern()?.durationMinutes ?? 0;
    if (!minutes) {
      return '--';
    }

    const hours = Math.floor(minutes / 60);
    const remainder = minutes % 60;

    if (hours && remainder) {
      return `${hours}h ${remainder}m`;
    }

    if (hours) {
      return `${hours}h`;
    }

    return `${minutes}m`;
  }

  getPatternQuestionTotal(pattern: SmeExamPattern | null = this.patternDraft()): number {
    return (pattern?.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.questionCount ?? 0), 0),
      0,
    );
  }

  trackBySubject(_: number, subject: SmeExamPatternSubject): number {
    return subject.subjectId;
  }

  trackBySection(_: number, section: SmeExamPatternSection): string {
    return [section.sectionName ?? '', section.questionType ?? ''].join('::');
  }

  private loadExams(): void {
    this.loading.set(true);
    this.examsService
      .getExams()
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: exams => this.exams.set(exams.length ? exams : this.getFallbackExams()),
        error: () => this.exams.set(this.getFallbackExams()),
      });
  }

  private updateDraft(mutator: (draft: SmeExamPattern) => void): void {
    const current = this.patternDraft() || this.pattern();
    if (!current) {
      return;
    }

    const clone = this.clonePattern(current);
    if (!clone) {
      return;
    }

    mutator(clone);
    this.patternDraft.set(clone);
    this.patternMode.set('custom');
  }

  private savePatternDraft$(examCode: string) {
    const draft = this.patternDraft();
    if (!draft) {
      throw new Error('No pattern draft is available to save.');
    }

    this.savingPattern.set(true);
    return this.testsService.saveExamPattern(examCode, this.toUpsertRequest(draft)).pipe(
      tap(saved => {
        this.pattern.set(saved);
        this.patternDraft.set(this.clonePattern(saved));
        this.patternMode.set('custom');
      }),
      finalize(() => this.savingPattern.set(false)),
      takeUntilDestroyed(this.destroyRef),
    );
  }

  private defaultSection(index: number): SmeExamPatternSection {
    return {
      sectionName: `Section ${index}`,
      questionType: 'MCQ',
      questionCount: 0,
      marksPerQuestion: 1,
      negativeMarks: 0,
    };
  }

  private getFallbackExams(): SmeExamSummary[] {
    return [
      { examCode: 'JEE_MAIN', examName: 'JEE Mains' },
      { examCode: 'NEET_UG', examName: 'NEET (UG)' },
      { examCode: 'BITSAT', examName: 'BITSAT' },
      { examCode: 'TS_AP_EAPCET', examName: 'TS/AP EAPCET' },
      { examCode: 'VITEEE', examName: 'VITEEE' },
      { examCode: 'AEEE', examName: 'AEEE' },
      { examCode: 'SRMJEE', examName: 'SRMJEE' },
      { examCode: 'MANIPAL_MET', examName: 'Manipal MET' },
      { examCode: 'MHT_CET', examName: 'MHT CET' },
      { examCode: 'KCET', examName: 'KCET' },
      { examCode: 'CG_PET', examName: 'CG PET' },
      { examCode: 'WBJEE', examName: 'WBJEE' },
      { examCode: 'JEE_ADVANCED', examName: 'JEE Advanced' },
      { examCode: 'COMEDK_UGET', examName: 'COMEDK UGET' },
      { examCode: 'CPGET', examName: 'CPGET' },
    ];
  }

  private generateCustomVersion(): string {
    const now = new Date();
    const pad = (value: number) => value.toString().padStart(2, '0');
    return `CUSTOM-${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}-${pad(now.getHours())}${pad(
      now.getMinutes(),
    )}`;
  }

  private toUpsertRequest(pattern: SmeExamPattern): SmeExamPatternUpsertRequest {
    return {
      examName: pattern.examName,
      version: pattern.version,
      durationMinutes: pattern.durationMinutes,
      subjects: (pattern.subjects ?? []).map(subject => ({
        subjectId: subject.subjectId,
        subjectName: subject.subjectName,
        sections: subject.sections.map(section => ({
          sectionName: section.sectionName,
          questionType: section.questionType,
          questionCount: section.questionCount ?? 0,
          marksPerQuestion: section.marksPerQuestion ?? 0,
          negativeMarks: section.negativeMarks ?? null,
        })),
      })),
    };
  }

  private clonePattern(pattern: SmeExamPattern | null): SmeExamPattern | null {
    if (!pattern) {
      return null;
    }

    return JSON.parse(JSON.stringify(pattern)) as SmeExamPattern;
  }

  private showToast(tone: 'success' | 'error', message: string): void {
    this.toast.set({ tone, message });
    window.setTimeout(() => {
      if (this.toast()?.message === message) {
        this.toast.set(null);
      }
    }, 4000);
  }
}
