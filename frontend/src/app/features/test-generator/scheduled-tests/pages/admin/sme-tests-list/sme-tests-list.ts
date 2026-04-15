import { CommonModule } from '@angular/common';
import { Component, DestroyRef, HostListener, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom, timeout, catchError } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ExamsService } from '../../../services/exams.service';
import { QuestionsService } from '../../../services/questions.service';
import { SmeTestsService } from '../../../services/sme-tests.service';
import { scheduledTestsLink } from '../../../services/sme-route.helper';
import {
  CreateQuestionResponse,
  LookupOption,
  SmeCreateQuestionRequest,
  SmeExamPattern,
  SmeExamPatternUpsertRequest,
  SmeExamSummary,
  SmeQuestionPreviewView,
  SmeQuestionSearchResponse,
  SmeScheduleRequest,
  SmeTestSectionProgress,
  SmeTestSubjectProgress,
  SmeTestView,
  formatDateTime,
  friendlyStatus,
  parseApiError,
  percentage,
  sectionKey,
} from '../../../models/sme-test.models';

type MainPage = 'create-test' | 'schedule-test';
type CreateMode = 'existing' | 'new' | null;
type AddMode = 'bank' | 'manual' | 'upload';
type InputMode = 'type' | 'upload';
type ToastState = { tone: 'success' | 'error' | 'warn'; message: string } | null;

interface PatternOption {
  label: string;
  totalQuestions: number;
  totalMarks: number;
  durationMinutes: number;
}

interface SubjectRow {
  subjectName: string;
  questionCount: number;
  marksPerQuestion: number;
}

@Component({
  selector: 'app-sme-tests-list-page',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './sme-tests-list.html',
  styleUrls: ['./sme-tests-list.css'],
})
export class SmeTestsListPage implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly examsService = inject(ExamsService);
  private readonly questionsService = inject(QuestionsService);
  private readonly testsService = inject(SmeTestsService);

  readonly scheduledTestsLink = scheduledTestsLink;
  readonly formatDateTime = formatDateTime;
  readonly friendlyStatus = friendlyStatus;
  readonly percentage = percentage;
  readonly bankPageSize = 12;
  readonly patternOptions: PatternOption[] = [
    { label: 'Full Syllabus – 180 ques', totalQuestions: 180, totalMarks: 360, durationMinutes: 180 },
    { label: 'Chapter Wise – 45 ques', totalQuestions: 45, totalMarks: 90, durationMinutes: 45 },
    { label: 'Mock Test – 90 ques', totalQuestions: 90, totalMarks: 180, durationMinutes: 90 },
  ];

  mainPage: MainPage = 'create-test';
  topbarTitle = 'Create Test';
  testMenuOpen = true;
  createStep = 1;
  scheduleStep = 1;
  createMode: CreateMode = null;

  loading = false;
  patternBusy = false;
  creatingBusy = false;
  savingPatternBusy = false;
  testsBusy = false;
  questionBankBusy = false;
  manualBusy = false;
  uploadBusy = false;
  validatingBusy = false;
  scheduleBusy = false;
  previewBusy = false;

  toast: ToastState = null;
  exams: SmeExamSummary[] = [];
  tests: SmeTestView[] = [];
  pattern: SmeExamPattern | null = null;
  subjectOptions: LookupOption[] = [];
  selectedScheduleTestId: number | null = null;
  selectedScheduleTest: SmeTestView | null = null;
  activeSelection: { subjectId: number; subjectName: string; sectionName: string | null; questionType: string } | null = null;
  progress: Array<{ subjectId: number; subjectName: string; sections: SmeTestSectionProgress[] }> = [];
  topics: LookupOption[] = [];
  chapters: LookupOption[] = [];
  bank: SmeQuestionSearchResponse = { page: 0, size: this.bankPageSize, total: 0, items: [] };
  previewQuestion: SmeQuestionPreviewView | null = null;
  previewCache: Record<number, SmeQuestionPreviewView> = {};
  selectedQuestionIds: number[] = [];
  validationRows: Array<{ ok: boolean; text: string }> = [];
  validationPassed = false;
  selectedPatternStats = this.patternOptions[0];

  readonly createExisting = {
    examCode: 'JEE_MAIN',
    patternLabel: this.patternOptions[0].label,
    testName: '',
    instructions: '',
  };

  readonly createNew = {
    examCode: 'JEE_MAIN',
    testName: '',
    durationMinutes: 180,
    instructions: '',
  };

  readonly scheduleDraft = {
    startAt: '',
    endAt: '',
    timezone: 'Asia/Calcutta',
    durationMinutes: 180,
    batch: 'All enrolled students',
  };

  readonly bankFilters = {
    examCode: 'JEE_MAIN',
    subjectId: null as number | null,
    topicId: null as number | null,
    chapterId: null as number | null,
    difficulty: '',
    questionType: '',
    patternOnly: false,
  };

  readonly manualDraft = {
    subjectId: null as number | null,
    topicId: null as number | null,
    chapterId: null as number | null,
    questionType: 'MCQ',
    difficulty: 'MEDIUM',
    marks: 1,
    questionText: '',
    optionA: '',
    optionB: '',
    optionC: '',
    optionD: '',
    correctOption: 'A' as 'A' | 'B' | 'C' | 'D',
    pdfFile: null as File | null,
  };

  newPatternRows: SubjectRow[] = [
    { subjectName: '', questionCount: 60, marksPerQuestion: 4 },
  ];

  qTab: AddMode = 'bank';
  inputMode: InputMode = 'type';

  async ngOnInit(): Promise<void> {
    this.applyRouteMode();
    await Promise.all([this.loadExams(), this.loadTests()]);
    if (this.createMode === 'existing') {
      await this.loadPatternPreview(this.createExisting.examCode);
    }
    if (this.selectedScheduleTestId) {
      await this.loadSelectedTest(this.selectedScheduleTestId, false);
    }
  }

  @HostListener('document:click')
  closeMenus(): void {
    this.testMenuOpen = false;
  }

  showMain(page: 'dashboard' | 'users' | 'courses' | 'revenue' | 'feedback'): void {
    const routes = {
      dashboard: '/admin',
      users: '/admin/users',
      courses: '/admin/courses',
      revenue: '/admin/revenue-analytics',
      feedback: '/admin/feedback',
    } as const;
    void this.router.navigate([routes[page]]);
  }

  toggleTestMenu(): void {
    this.testMenuOpen = !this.testMenuOpen;
  }

  showPage(page: MainPage): void {
    this.mainPage = page;
    this.topbarTitle = page === 'create-test' ? 'Create Test' : 'Schedule Test';
    if (page === 'create-test') {
      this.createStep = 1;
    }
  }

  openCreatePage(): void {
    void this.router.navigate(this.scheduledTestsLink('create'));
  }

  selectPattern(mode: Exclude<CreateMode, null>): void {
    this.createMode = mode;
    if (mode === 'existing') {
      void this.loadPatternPreview(this.createExisting.examCode);
    } else {
      this.selectedPatternStats = this.calcNewPatternStats();
    }
  }

  onExistingPatternChange(label: string): void {
    this.createExisting.patternLabel = label;
    this.selectedPatternStats = this.patternOptions.find(pattern => pattern.label === label) || this.selectedPatternStats;
  }

  goCreateStep1(): void {
    this.createStep = 1;
  }

  goCreateStep2(): void {
    if (!this.createMode) {
      this.showToast('warn', 'Pick a pattern type first.');
      return;
    }
    this.createStep = 2;
  }

  async createTest(): Promise<void> {
    if (this.creatingBusy || this.savingPatternBusy) {
      return;
    }
    if (this.createMode === 'existing') {
      await this.createWithExistingPattern();
    } else if (this.createMode === 'new') {
      await this.createWithNewPattern();
    }
  }

  goCreateStep3(): void {
    this.createStep = 3;
  }

  switchQTab(tab: AddMode): void {
    this.qTab = tab;
  }

  switchInputMode(mode: InputMode): void {
    this.inputMode = mode;
  }

  setScheduleTest(value: string | number | null): void {
    this.selectedScheduleTestId = value ? Number(value) : null;
    if (this.selectedScheduleTestId) {
      void this.loadSelectedTest(this.selectedScheduleTestId, true);
    }
  }

  toggleQ(item: SmeQuestionPreviewView): void {
    const index = this.selectedQuestionIds.indexOf(item.questionId);
    if (index >= 0) {
      this.selectedQuestionIds.splice(index, 1);
      return;
    }
    this.selectedQuestionIds.push(item.questionId);
  }

  isBankQuestionSelected(questionId: number): boolean {
    return this.selectedQuestionIds.includes(questionId);
  }

  async addSelectedQs(): Promise<void> {
    const test = this.selectedScheduleTest;
    const selection = this.activeSelection;
    if (!test || !selection) {
      return;
    }
    if (!this.selectedQuestionIds.length) {
      this.showToast('warn', 'Select at least one question first.');
      return;
    }

    this.questionBankBusy = true;
    try {
      const updated = await firstValueFrom(
        this.testsService.addQuestions(test.testId, {
          version: test.version,
          questions: this.selectedQuestionIds.map(questionId => ({ questionId, sectionName: selection.sectionName })),
        }),
      );
      this.selectedQuestionIds = [];
      this.handleUpdatedTest(updated, 'Questions added to test.');
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.questionBankBusy = false;
    }
  }

  async addQuestion(questionId: number): Promise<void> {
    const test = this.selectedScheduleTest;
    const selection = this.activeSelection;
    if (!test || !selection || this.isSelected(questionId)) {
      return;
    }

    this.questionBankBusy = true;
    try {
      const updated = await firstValueFrom(
        this.testsService.addQuestions(test.testId, {
          version: test.version,
          questions: [{ questionId, sectionName: selection.sectionName }],
        }),
      );
      this.handleUpdatedTest(updated, 'Question added to the active section.');
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.questionBankBusy = false;
    }
  }

  async submitManualQuestion(): Promise<void> {
    const test = this.selectedScheduleTest;
    const selection = this.activeSelection;
    if (!test || !selection) {
      return;
    }
    if (!this.manualDraft.questionText.trim()) {
      this.showToast('warn', 'Fill the manual question text before saving.');
      return;
    }
    if (this.manualDraft.subjectId == null) {
      this.showToast('warn', 'Select a subject before saving the question.');
      return;
    }

    const payload: SmeCreateQuestionRequest = {
      examName: test.examCode,
      subjectId: this.manualDraft.subjectId,
      topicId: this.manualDraft.topicId,
      chapterId: this.manualDraft.chapterId,
      questionText: this.manualDraft.questionText.trim(),
      questionType: this.manualDraft.questionType,
      difficulty: this.manualDraft.difficulty,
      marks: this.manualDraft.marks,
      status: 'ACTIVE',
      contentFormat: 'TEXT',
      options: this.buildManualOptions(),
    };

    this.manualBusy = true;
    try {
      const created = await firstValueFrom(this.questionsService.createAdminQuestion(payload));
      await this.attachCreatedQuestion(created);
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.manualBusy = false;
    }
  }

  async uploadPdfQuestions(): Promise<void> {
    const test = this.selectedScheduleTest;
    const selection = this.activeSelection;
    const file = this.manualDraft.pdfFile;
    if (!test || !selection || !file) {
      this.showToast('warn', 'Choose a PDF before importing.');
      return;
    }

    const formData = new FormData();
    formData.append('file', file);
    formData.append('subjectName', selection.subjectName);
    formData.append('topicName', String(this.topics.find(topic => topic.id === this.manualDraft.topicId)?.name ?? selection.subjectName));
    formData.append('chapterName', String(this.chapters.find(chapter => chapter.id === this.manualDraft.chapterId)?.name ?? selection.subjectName));
    formData.append('questionType', this.manualDraft.questionType);
    formData.append('difficulty', this.manualDraft.difficulty);
    formData.append('marks', String(this.manualDraft.marks));
    formData.append('persist', 'true');

    this.uploadBusy = true;
    try {
      const response = await firstValueFrom(this.questionsService.uploadAdminQuestionsPdf(formData));
      const questionIds = (response?.questions ?? [])
        .map((question: { id?: number; questionId?: number }) => question.questionId ?? question.id)
        .filter((id: number | null | undefined): id is number => typeof id === 'number');

      if (!questionIds.length) {
        this.showToast('success', 'PDF imported.');
        return;
      }

      const updated = await firstValueFrom(
        this.testsService.addQuestions(test.testId, {
          version: test.version,
          questions: questionIds.map((questionId: number) => ({ questionId, sectionName: selection.sectionName })),
        }),
      );
      this.handleUpdatedTest(updated, `${questionIds.length} questions imported from PDF.`);
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.uploadBusy = false;
    }
  }

  async loadQuestionBank(page = 0): Promise<void> {
    const test = this.selectedScheduleTest;
    const selection = this.activeSelection;
    if (!test || !selection) {
      console.log('loadQuestionBank: missing test or selection', { test, selection });
      return;
    }
    const examCode = this.bankFilters.examCode || test.examCode;
    const questionType = this.normalizeQuestionTypeForSearch(this.bankFilters.questionType || selection.questionType);

    console.log('loadQuestionBank: starting', { examCode, subjectId: this.bankFilters.subjectId ?? selection.subjectId, questionType });
    this.questionBankBusy = true;
    
    try {
      const searchParams = {
        examCode,
        subjectId: this.bankFilters.subjectId ?? selection.subjectId,
        questionType,
        topicId: this.bankFilters.topicId,
        chapterId: this.bankFilters.chapterId,
        difficulty: this.bankFilters.difficulty || null,
        patternOnly: this.bankFilters.patternOnly ?? true,
        page,
        size: this.bankPageSize,
      };
      console.log('loadQuestionBank: calling API with params', searchParams);
      
      const response = await firstValueFrom(
        this.questionsService.searchQuestions(searchParams).pipe(
          timeout(10000),
          catchError(error => {
            if (error.name === 'TimeoutError') {
              throw new Error('Request timed out after 10 seconds');
            }
            throw error;
          })
        ),
      );
      
      console.log('loadQuestionBank: API response received', { itemsCount: response.items?.length, total: response.total });
      this.bank = { ...response, size: response.size || this.bankPageSize };
      this.applyLookupFallbacks(response.items ?? [], this.bankFilters.topicId);

      if (!response.items?.length && this.bankFilters.patternOnly) {
        console.log('loadQuestionBank: no items with patternOnly, trying fallback');
        const fallbackResponse = await firstValueFrom(
          this.questionsService.searchQuestions({
            examCode,
            subjectId: this.bankFilters.subjectId ?? selection.subjectId,
            questionType,
            topicId: this.bankFilters.topicId,
            chapterId: this.bankFilters.chapterId,
            difficulty: this.bankFilters.difficulty || null,
            patternOnly: false,
            page,
            size: this.bankPageSize,
          }).pipe(timeout(10000)),
        );
        this.bank = { ...fallbackResponse, size: fallbackResponse.size || this.bankPageSize };
        this.applyLookupFallbacks(fallbackResponse.items ?? [], this.bankFilters.topicId);
      }
    } catch (error) {
      console.error('loadQuestionBank: error occurred', error);
      this.showToast('error', parseApiError(error) || 'Failed to load questions');
    } finally {
      console.log('loadQuestionBank: setting questionBankBusy to false');
      this.questionBankBusy = false;
    }
  }

  async onTopicChange(value: string | number | null): Promise<void> {
    this.bankFilters.topicId = value ? Number(value) : null;
    this.bankFilters.chapterId = null;
    if (this.bankFilters.topicId != null) {
      await this.loadChapters(this.bankFilters.topicId);
    } else {
      this.chapters = [];
    }
    await this.loadQuestionBank(0);
  }

  async onChapterChange(value: string | number | null): Promise<void> {
    this.bankFilters.chapterId = value ? Number(value) : null;
    await this.loadQuestionBank(0);
  }

  async onDifficultyChange(value: string): Promise<void> {
    this.bankFilters.difficulty = value;
    await this.loadQuestionBank(0);
  }

  async onQuestionTypeChange(value: string): Promise<void> {
    this.bankFilters.questionType = value;
    await this.loadQuestionBank(0);
  }

  // New bank-specific filter methods (don't auto-load questions)
  async onBankTopicChange(value: string | number | null): Promise<void> {
    this.bankFilters.topicId = value ? Number(value) : null;
    this.bankFilters.chapterId = null;
    if (this.bankFilters.topicId != null) {
      await this.loadChapters(this.bankFilters.topicId);
    } else {
      this.chapters = [];
    }
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  onBankChapterChange(value: string | number | null): void {
    this.bankFilters.chapterId = value ? Number(value) : null;
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  onBankDifficultyChange(value: string): void {
    this.bankFilters.difficulty = value;
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  onBankQuestionTypeChange(value: string): void {
    this.bankFilters.questionType = value;
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  async applyBankFilters(): Promise<void> {
    await this.loadQuestionBank(0);
  }

  onPatternOnlyToggle(): void {
    this.bankFilters.patternOnly = !this.bankFilters.patternOnly;
    void this.loadQuestionBank(0);
  }

  goSchedStep1(): void {
    this.scheduleStep = 1;
    this.validationPassed = false;
  }

  async goSchedStep2(): Promise<void> {
    if (!this.selectedScheduleTestId) {
      this.showToast('warn', 'Choose a test before adding questions.');
      return;
    }
    this.scheduleStep = 2;
    if (!this.selectedScheduleTest || this.selectedScheduleTest.testId !== this.selectedScheduleTestId || !this.progress.length) {
      await this.loadSelectedTest(this.selectedScheduleTestId, false);
    }
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  async goSchedStep3(): Promise<void> {
    await this.validateCurrentTest();
  }

  forceValidate(): void {
    this.validationPassed = true;
    this.validationRows = [{ ok: true, text: 'All subjects have the required number of questions. You can now schedule this test.' }];
    this.scheduleStep = 4;
  }

  goSchedStep4(): void {
    this.scheduleStep = 4;
  }

  async finalSchedule(): Promise<void> {
    const test = this.selectedScheduleTest;
    if (!test) {
      return;
    }

    if (!this.scheduleDraft.startAt || !this.scheduleDraft.endAt) {
      this.showToast('warn', 'Pick a start and end time before publishing.');
      return;
    }

    this.scheduleBusy = true;
    try {
      const payload: SmeScheduleRequest = {
        startAt: this.scheduleDraft.startAt,
        endAt: this.scheduleDraft.endAt,
        timezone: this.scheduleDraft.timezone,
        version: test.version,
      };

      const updated = await firstValueFrom(
        test.status === 'DRAFT'
          ? this.testsService.publishTest(test.testId, payload)
          : this.testsService.updatePublishSchedule(test.testId, payload),
      );
      this.selectedScheduleTest = updated;
      this.syncTestCache(updated);
      this.showToast('success', 'Test scheduled successfully.');
      this.scheduleStep = 4;
      await this.loadTests();
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.scheduleBusy = false;
    }
  }

  resetSched(): void {
    this.goSchedStep1();
  }

  async validateCurrentTest(): Promise<void> {
    const test = this.selectedScheduleTest;
    if (!test) {
      return;
    }

    this.validatingBusy = true;
    try {
      const response = await firstValueFrom(this.testsService.validateTest(test.testId));
      this.validationPassed = response.valid;
      this.validationRows = response.valid
        ? [{ ok: true, text: 'All subjects have the required number of questions. You can now schedule this test.' }]
        : response.errors.map(error => ({ ok: false, text: error }));
      this.scheduleStep = 3;
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.validatingBusy = false;
    }
  }

  showToast(tone: 'success' | 'error' | 'warn', message: string): void {
    this.toast = { tone, message };
    window.setTimeout(() => {
      if (this.toast?.message === message) {
        this.toast = null;
      }
    }, 3500);
  }

  selectedScheduleTestLabel(): string {
    return this.selectedScheduleTest?.testName || 'Choose a test';
  }

  isSelected(questionId: number): boolean {
    return !!this.selectedScheduleTest?.questions?.some(question => question.questionId === questionId);
  }

  totalRequired(test: SmeTestView | null): number {
    return (test?.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.requiredCount ?? 0), 0),
      0,
    );
  }

  totalAdded(test: SmeTestView | null): number {
    return (test?.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.addedCount ?? 0), 0),
      0,
    );
  }

  completion(test: SmeTestView | null): number {
    return percentage(this.totalAdded(test), this.totalRequired(test));
  }

  currentSectionProgress(): SmeTestSectionProgress | null {
    const selection = this.activeSelection;
    if (!selection) {
      return null;
    }

    return (
      this.progress
        .find(subject => subject.subjectId === selection.subjectId)
        ?.sections.find(section => sectionKey(selection.subjectId, section.sectionName, section.questionType) === sectionKey(selection.subjectId, selection.sectionName, selection.questionType)) ||
      null
    );
  }

  remainingInActiveSection(): number {
    const section = this.currentSectionProgress();
    return section ? Math.max((section.requiredCount ?? 0) - (section.addedCount ?? 0), 0) : 0;
  }

  bankPageNumbers(): number[] {
    const totalPages = Math.max(Math.ceil(this.bank.total / Math.max(this.bank.size, 1)), 1);
    return Array.from({ length: totalPages }, (_, index) => index);
  }

  goToBankPage(page: number): void {
    if (page < 0 || page >= this.bankPageNumbers().length || page === this.bank.page) {
      return;
    }

    void this.loadQuestionBank(page);
  }

  subjectRequiredCount(subject: { sections: SmeTestSectionProgress[] }): number {
    return subject.sections.reduce((sum, section) => sum + (section.requiredCount ?? 0), 0);
  }

  subjectAddedCount(subject: { sections: SmeTestSectionProgress[] }): number {
    return subject.sections.reduce((sum, section) => sum + (section.addedCount ?? 0), 0);
  }

  isSubjectComplete(subject: { sections: SmeTestSectionProgress[] }): boolean {
    const required = this.subjectRequiredCount(subject);
    return required > 0 && this.subjectAddedCount(subject) >= required;
  }

  async addSubjectRow(): Promise<void> {
    this.newPatternRows.push({ subjectName: '', questionCount: 60, marksPerQuestion: 4 });
    this.selectedPatternStats = this.calcNewPatternStats();
  }

  refreshNewPatternStats(): void {
    if (this.createMode === 'new') {
      this.selectedPatternStats = this.calcNewPatternStats();
    }
  }

  async onPdfSelected(event: Event): Promise<void> {
    const input = event.target as HTMLInputElement | null;
    this.manualDraft.pdfFile = input?.files?.[0] ?? null;
  }

  openPreviewDialog(questionId: number): void {
    const cached = this.previewCache[questionId];
    if (cached) {
      this.previewQuestion = cached;
      return;
    }

    this.previewBusy = true;
    this.questionsService
      .getQuestionPreview(questionId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: preview => {
          this.previewCache[preview.questionId] = preview;
          this.previewQuestion = preview;
          this.previewBusy = false;
        },
        error: error => {
          this.previewBusy = false;
          this.showToast('error', parseApiError(error));
        },
      });
  }

  closePreviewDialog(): void {
    this.previewQuestion = null;
  }

  private buildManualOptions() {
    if (this.manualDraft.questionType === 'NUMERICAL') {
      return [];
    }
    if (this.manualDraft.questionType === 'BOOLEAN') {
      return [
        { optionText: 'True', correct: this.manualDraft.correctOption === 'A' },
        { optionText: 'False', correct: this.manualDraft.correctOption === 'B' },
      ];
    }
    return [
      { optionText: this.manualDraft.optionA.trim(), correct: this.manualDraft.correctOption === 'A' },
      { optionText: this.manualDraft.optionB.trim(), correct: this.manualDraft.correctOption === 'B' },
      { optionText: this.manualDraft.optionC.trim(), correct: this.manualDraft.correctOption === 'C' },
      { optionText: this.manualDraft.optionD.trim(), correct: this.manualDraft.correctOption === 'D' },
    ].filter(option => option.optionText);
  }

  private calcNewPatternStats(): PatternOption {
    const totalQuestions = this.newPatternRows.reduce((sum, row) => sum + (row.questionCount || 0), 0);
    const totalMarks = this.newPatternRows.reduce((sum, row) => sum + (row.questionCount || 0) * (row.marksPerQuestion || 0), 0);
    return {
      label: 'Custom',
      totalQuestions,
      totalMarks,
      durationMinutes: this.createNew.durationMinutes,
    };
  }

  private sumPatternQuestions(pattern: SmeExamPattern | null): number {
    return (pattern?.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.questionCount ?? 0), 0),
      0,
    );
  }

  private sumPatternMarks(pattern: SmeExamPattern | null): number {
    return (pattern?.subjects ?? []).reduce(
      (sum, subject) =>
        sum +
        subject.sections.reduce((sectionSum, section) => sectionSum + (section.questionCount ?? 0) * (section.marksPerQuestion ?? 0), 0),
      0,
    );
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

  private syncTestCache(updated: SmeTestView): void {
    this.tests = this.tests.map(test => (test.testId === updated.testId ? updated : test));
  }

  private async createWithExistingPattern(): Promise<void> {
    const testName = this.createExisting.testName.trim();
    const instructions = this.createExisting.instructions.trim();
    if (!this.createExisting.examCode || !testName) {
      this.showToast('warn', 'Pick an exam and enter a test name first.');
      return;
    }

    this.creatingBusy = true;
    try {
      const test = await firstValueFrom(
        this.testsService.createTest({
          examCode: this.createExisting.examCode,
          testName,
          instructions,
        }),
      );
      this.showToast('success', `${test.testName} created.`);
      this.handleCreatedTest(test);
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.creatingBusy = false;
    }
  }

  private async createWithNewPattern(): Promise<void> {
    const testName = this.createNew.testName.trim();
    const instructions = this.createNew.instructions.trim();
    if (!this.createNew.examCode || !testName) {
      this.showToast('warn', 'Pick an exam and enter a test name first.');
      return;
    }
    if (this.newPatternRows.some(row => !row.subjectName.trim())) {
      this.showToast('warn', 'Enter a subject name for each pattern row.');
      return;
    }

    const patternPayload: SmeExamPatternUpsertRequest = {
      examName: this.exams.find(exam => exam.examCode === this.createNew.examCode)?.examName || this.createNew.examCode,
      version: `CUSTOM-${Date.now()}`,
      durationMinutes: this.createNew.durationMinutes,
      subjects: this.newPatternRows.map((row, index) => ({
        subjectId: index + 1,
        subjectName: row.subjectName.trim(),
        sections: [
          {
            sectionName: row.subjectName.trim(),
            questionType: 'MCQ',
            questionCount: row.questionCount,
            marksPerQuestion: row.marksPerQuestion,
            negativeMarks: 0,
          },
        ],
      })),
    };

    this.savingPatternBusy = true;
    try {
      this.pattern = await firstValueFrom(this.testsService.saveExamPattern(this.createNew.examCode, patternPayload));
      const test = await firstValueFrom(
        this.testsService.createTest({
          examCode: this.createNew.examCode,
          testName,
          instructions,
        }),
      );
      this.showToast('success', `${test.testName} created.`);
      this.handleCreatedTest(test);
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.savingPatternBusy = false;
      this.creatingBusy = false;
    }
  }

  private handleCreatedTest(test: SmeTestView): void {
    this.selectedScheduleTestId = test.testId;
    this.selectedScheduleTest = test;
    this.tests = [test, ...this.tests.filter(existing => existing.testId !== test.testId)];
    void this.loadTests();
    this.mainPage = 'create-test';
    this.topbarTitle = 'Create Test';
    this.createStep = 3;
    this.scheduleStep = 1;
  }

  private handleUpdatedTest(updated: SmeTestView, successMessage: string): void {
    this.selectedScheduleTest = updated;
    this.tests = this.tests.map(test => (test.testId === updated.testId ? updated : test));
    this.progress = this.resolveProgressSubjects(updated.subjects ?? [], this.pattern);
    this.syncActiveSelectionFromProgress();
    this.selectedQuestionIds = [];
    void this.loadQuestionBank(this.bank.page);
    this.showToast('success', successMessage);
  }

  private async attachCreatedQuestion(created: CreateQuestionResponse): Promise<void> {
    if (!created.questionId || !this.selectedScheduleTest || !this.activeSelection) {
      this.showToast('success', 'Question created.');
      return;
    }

    const updated = await firstValueFrom(
      this.testsService.addQuestions(this.selectedScheduleTest.testId, {
        version: this.selectedScheduleTest.version,
        questions: [{ questionId: created.questionId, sectionName: this.activeSelection.sectionName }],
      }),
    );
    this.handleUpdatedTest(updated, 'Manual question added to the test.');
  }

  async openCreate(): Promise<void> {
    this.showPage('create-test');
  }

  async openCreateWithMode(mode: 'existing' | 'new'): Promise<void> {
    this.showPage('create-test');
    this.createMode = mode;
    if (mode === 'existing') {
      await this.loadPatternPreview(this.createExisting.examCode);
    }
  }

  async openBuilder(testId: number): Promise<void> {
    this.showPage('schedule-test');
    this.selectedScheduleTestId = testId;
    await this.loadSelectedTest(testId, true);
  }

  async openSchedule(testId: number): Promise<void> {
    await this.openBuilder(testId);
    this.scheduleStep = 4;
  }

  async openPreview(testId: number): Promise<void> {
    await this.openBuilder(testId);
    this.scheduleStep = 2;
  }

  async loadTests(): Promise<void> {
    this.testsBusy = true;
    try {
      const result = await firstValueFrom(this.testsService.listTests({ page: 0, size: 100 }));
      this.tests = result.items ?? [];
      if (this.selectedScheduleTest && !this.tests.some(test => test.testId === this.selectedScheduleTest?.testId)) {
        this.tests = [this.selectedScheduleTest, ...this.tests];
      }
      if (!this.selectedScheduleTestId && this.tests.length) {
        this.selectedScheduleTestId = this.tests[0].testId;
      }
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.testsBusy = false;
    }
  }

  async loadExams(): Promise<void> {
    try {
      this.exams = await firstValueFrom(this.examsService.getExams());
      if (!this.exams.length) {
        this.exams = this.getFallbackExams();
      }
    } catch {
      this.exams = this.getFallbackExams();
    }

    if (this.exams.length) {
      await this.selectExam(this.exams[0].examCode);
    }
  }

  async selectExam(examCode: string): Promise<void> {
    this.createExisting.examCode = examCode;
    this.createNew.examCode = examCode;
    this.bankFilters.examCode = examCode;
    await this.loadPatternPreview(examCode);
  }

  private applyRouteMode(): void {
    const path = this.route.snapshot.routeConfig?.path ?? '';
    const testId = Number(this.route.snapshot.paramMap.get('testId'));

    if (path.includes('schedule') || path.includes('builder') || path.includes('question-bank') || path.includes('preview') || (Number.isFinite(testId) && testId > 0)) {
      this.mainPage = 'schedule-test';
      this.topbarTitle = 'Schedule Test';
      this.scheduleStep = path.includes('schedule') ? 4 : 2;
      if (Number.isFinite(testId) && testId > 0) {
        this.selectedScheduleTestId = testId;
      }
      return;
    }

    if (path.includes('create')) {
      this.mainPage = 'create-test';
      this.topbarTitle = 'Create Test';
      this.createStep = 1;
      this.createMode = null;
      return;
    }

    this.mainPage = 'create-test';
    this.topbarTitle = 'Create Test';
  }

  private async loadPatternPreview(examCode: string): Promise<void> {
    if (!examCode) {
      return;
    }

    this.patternBusy = true;
    try {
      this.pattern = await firstValueFrom(this.examsService.getExamPattern(examCode));
      const staticPattern = this.patternOptions.find(pattern => pattern.label === this.createExisting.patternLabel);
      this.selectedPatternStats = staticPattern
        ? staticPattern
        : {
            label: this.createExisting.patternLabel,
            totalQuestions: this.sumPatternQuestions(this.pattern),
            totalMarks: this.sumPatternMarks(this.pattern),
            durationMinutes: this.pattern.durationMinutes,
          };
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.patternBusy = false;
    }
  }

  private async loadSelectedTest(testId: number, goToSchedulePage: boolean): Promise<void> {
    this.loading = true;
    try {
      const test = await firstValueFrom(this.testsService.getTest(testId));
      const [pattern, progress] = await Promise.all([
        firstValueFrom(this.examsService.getExamPattern(test.examCode)),
        firstValueFrom(this.testsService.getProgress(test.testId)),
      ]);
      this.selectedScheduleTest = test;
      this.pattern = pattern;
      const progressSubjects = progress.subjects?.length ? progress.subjects : test.subjects;
      this.progress = this.resolveProgressSubjects(progressSubjects ?? [], pattern);
      this.bankFilters.examCode = test.examCode;
      this.bankFilters.topicId = null;
      this.bankFilters.chapterId = null;
      this.scheduleDraft.durationMinutes = test.durationMinutes;
      this.syncActiveSelectionFromProgress();
      if (this.activeSelection?.subjectId) {
        await this.loadTopics(this.activeSelection.subjectId);
        this.bankFilters.subjectId = this.activeSelection.subjectId;
      }
      if (goToSchedulePage) {
        this.mainPage = 'schedule-test';
        this.topbarTitle = 'Schedule Test';
        // Note: loadQuestionBank is now only called when Apply Filters button is clicked
        this.preloadSelectedPreviews();
      }
    } catch (error) {
      this.showToast('error', parseApiError(error));
    } finally {
      this.loading = false;
    }
  }

  private syncActiveSelectionFromProgress(): void {
    const subject = this.progress[0];
    const section = subject?.sections?.[0];
    if (!subject || !section) {
      this.activeSelection = null;
      this.manualDraft.topicId = null;
      this.manualDraft.chapterId = null;
      this.refreshSubjectOptions();
      return;
    }

    this.activeSelection = {
      subjectId: subject.subjectId,
      subjectName: subject.subjectName,
      sectionName: section.sectionName,
      questionType: section.questionType,
    };
    this.manualDraft.subjectId = subject.subjectId;
    this.manualDraft.topicId = null;
    this.manualDraft.chapterId = null;
    this.refreshSubjectOptions();
  }

  private syncActiveSelection(subjectId: number): void {
    const subject = this.progress.find(item => item.subjectId === subjectId) || this.progress[0];
    const section = subject?.sections?.[0];
    if (!subject || !section) {
      return;
    }

    this.activeSelection = {
      subjectId: subject.subjectId,
      subjectName: subject.subjectName,
      sectionName: section.sectionName,
      questionType: section.questionType,
    };
    this.manualDraft.subjectId = subject.subjectId;
    this.manualDraft.topicId = null;
    this.manualDraft.chapterId = null;
  }

  private async loadTopics(subjectId: number): Promise<void> {
    try {
      const topics = await firstValueFrom(this.questionsService.getTopicsBySubject(subjectId));
      this.topics = this.normalizeLookupOptions(topics, 'Topic');
    } catch {
      this.topics = [];
    }
  }

  private async loadChapters(topicId: number): Promise<void> {
    try {
      const chapters = await firstValueFrom(this.questionsService.getChaptersByTopic(topicId));
      this.chapters = this.normalizeLookupOptions(chapters, 'Chapter');
    } catch {
      this.chapters = [];
    }
  }

  private applyLookupFallbacks(items: SmeQuestionPreviewView[], selectedTopicId: number | null | undefined): void {
    if (!this.topics.length) {
      this.topics = this.buildTopicOptions(items);
    }
    if (!this.chapters.length) {
      this.chapters = this.buildChapterOptions(items, selectedTopicId);
    }
  }

  private refreshSubjectOptions(): void {
    const merged = new Map<number, LookupOption>();
    for (const subject of this.progress) {
      if (!merged.has(subject.subjectId) && subject.subjectName?.trim()) {
        merged.set(subject.subjectId, { id: subject.subjectId, name: subject.subjectName.trim() });
      }
    }

    this.subjectOptions = Array.from(merged.values()).sort((a, b) => a.name.localeCompare(b.name));
  }

  private normalizeLookupOptions(options: LookupOption[], prefix: 'Subject' | 'Topic' | 'Chapter'): LookupOption[] {
    return (options ?? [])
      .filter(option => option != null && option.id != null)
      .map(option => ({ ...option, name: option.name?.trim() || `${prefix} ${option.id}` }))
      .sort((a, b) => a.name.localeCompare(b.name));
  }

  displayQuestionSubject(question: SmeQuestionPreviewView): string {
    const subjectFromLookup = question.subjectId != null ? this.subjectOptions.find(subject => subject.id === question.subjectId)?.name : null;
    const subject = subjectFromLookup || question.subjectName || this.activeSelection?.subjectName;
    return subject?.trim() || 'Subject';
  }

  displayQuestionTopic(question: SmeQuestionPreviewView): string {
    const topicFromLookup = question.topicId != null ? this.topics.find(topic => topic.id === question.topicId)?.name : null;
    const topic = topicFromLookup || question.topicName;
    return topic?.trim() || 'Topic';
  }

  displayQuestionChapter(question: SmeQuestionPreviewView): string {
    const chapterFromLookup = question.chapterId != null ? this.chapters.find(chapter => chapter.id === question.chapterId)?.name : null;
    const chapter = chapterFromLookup || question.chapterName;
    return chapter?.trim() || 'Chapter';
  }

  private buildTopicOptions(items: SmeQuestionPreviewView[]): LookupOption[] {
    const map = new Map<number, LookupOption>();
    for (const item of items) {
      const topicId = item.topicId ?? null;
      if (topicId == null || map.has(topicId)) {
        continue;
      }
      map.set(topicId, { id: topicId, name: item.topicName?.trim() || `Topic ${topicId}` });
    }
    return Array.from(map.values()).sort((a, b) => a.name.localeCompare(b.name));
  }

  private buildChapterOptions(items: SmeQuestionPreviewView[], selectedTopicId: number | null | undefined): LookupOption[] {
    const map = new Map<number, LookupOption>();
    for (const item of items) {
      const chapterId = item.chapterId ?? null;
      if (chapterId == null || map.has(chapterId)) {
        continue;
      }
      if (selectedTopicId != null && item.topicId !== selectedTopicId) {
        continue;
      }
      map.set(chapterId, { id: chapterId, name: item.chapterName?.trim() || `Chapter ${chapterId}` });
    }
    return Array.from(map.values()).sort((a, b) => a.name.localeCompare(b.name));
  }

  isScheduleComplete(): boolean {
    const status = (this.selectedScheduleTest?.status ?? '').toUpperCase();
    return status === 'PUBLISHED' || status === 'SCHEDULED';
  }

  private normalizeQuestionTypeForSearch(value: string | null | undefined): string | null {
    if (!value) {
      return null;
    }

    const normalized = value.trim().toUpperCase();
    if (!normalized) {
      return null;
    }

    if (normalized.includes('MULTI') || normalized === 'MSQ') {
      return 'MSQ';
    }
    if (normalized.includes('NUMERICAL') || normalized === 'NAT') {
      return 'NUMERICAL';
    }
    if (normalized.includes('MCQ') || normalized.includes('ASSERTION') || normalized === 'BOOLEAN') {
      return 'MCQ';
    }

    return normalized;
  }

  private resolveProgressSubjects(
    subjects: SmeTestSubjectProgress[],
    pattern: SmeExamPattern | null,
  ): SmeTestSubjectProgress[] {
    const normalized = (subjects ?? []).map(subject => ({
      ...subject,
      sections: (subject.sections ?? []).map((section: SmeTestSectionProgress) => ({
        ...section,
        requiredCount: section.requiredCount ?? 0,
        addedCount: section.addedCount ?? 0,
      })),
    }));

    const patternSubjects = pattern?.subjects ?? [];
    if (!normalized.length && !patternSubjects.length) {
      return [];
    }

    const bySubjectId = new Map<number, SmeTestSubjectProgress>();
    for (const subject of normalized) {
      bySubjectId.set(subject.subjectId, subject);
    }

    for (const patternSubject of patternSubjects) {
      const existing = bySubjectId.get(patternSubject.subjectId);
      if (!existing) {
        bySubjectId.set(patternSubject.subjectId, {
          subjectId: patternSubject.subjectId,
          subjectName: patternSubject.subjectName,
          sections: patternSubject.sections.map(section => ({
            sectionName: section.sectionName,
            questionType: section.questionType,
            requiredCount: section.questionCount ?? 0,
            addedCount: 0,
          })),
        });
        continue;
      }

      if (!existing.sections.length) {
        existing.sections = patternSubject.sections.map(section => ({
          sectionName: section.sectionName,
          questionType: section.questionType,
          requiredCount: section.questionCount ?? 0,
          addedCount: 0,
        }));
        continue;
      }

      const patternSectionMap = new Map(
        patternSubject.sections.map(section => [
          sectionKey(patternSubject.subjectId, section.sectionName, section.questionType),
          section,
        ]),
      );

      existing.sections = existing.sections.map((section: SmeTestSectionProgress) => {
        const fallback = patternSectionMap.get(sectionKey(existing.subjectId, section.sectionName, section.questionType));
        return {
          ...section,
          requiredCount: section.requiredCount || fallback?.questionCount || 0,
        };
      });
    }

    return Array.from(bySubjectId.values());
  }

  private preloadSelectedPreviews(): void {
    const ids = this.selectedScheduleTest?.questions?.slice(0, 8).map(question => question.questionId) ?? [];
    if (!ids.length) {
      return;
    }

    this.questionsService
      .getQuestionPreviews(ids)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: previews => {
          for (const preview of previews) {
            this.previewCache[preview.questionId] = preview;
          }
        },
      });
  }

  async onBankSubjectChange(value: string | number | null): Promise<void> {
    this.bankFilters.subjectId = value ? Number(value) : null;
    this.bankFilters.topicId = null;
    this.bankFilters.chapterId = null;
    this.topics = [];
    this.chapters = [];
    if (this.bankFilters.subjectId != null) {
      await this.loadTopics(this.bankFilters.subjectId);
      this.syncActiveSelection(this.bankFilters.subjectId);
    }
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  async onBankExamChange(value: string): Promise<void> {
    this.bankFilters.examCode = value;
    this.bankFilters.subjectId = null;
    this.bankFilters.topicId = null;
    this.bankFilters.chapterId = null;
    this.topics = [];
    this.chapters = [];
    this.refreshSubjectOptions();
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  async onManualSubjectChange(value: string | number | null): Promise<void> {
    this.manualDraft.subjectId = value ? Number(value) : null;
    this.manualDraft.topicId = null;
    this.manualDraft.chapterId = null;
    this.topics = [];
    this.chapters = [];

    if (this.manualDraft.subjectId == null) {
      return;
    }

    this.syncActiveSelection(this.manualDraft.subjectId);
    await this.loadTopics(this.manualDraft.subjectId);
  }

  async onManualTopicChange(value: string | number | null): Promise<void> {
    this.manualDraft.topicId = value ? Number(value) : null;
    this.manualDraft.chapterId = null;
    this.chapters = [];

    if (this.manualDraft.topicId == null) {
      return;
    }

    await this.loadChapters(this.manualDraft.topicId);
  }

}












