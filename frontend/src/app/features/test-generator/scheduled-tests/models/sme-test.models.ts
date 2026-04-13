export interface UiPageResult<T> {
  items: T[];
  page: number;
  size: number;
  total: number;
  totalPages: number;
}

export interface SpringPageResponse<T> {
  content?: T[];
  number?: number;
  size?: number;
  totalElements?: number;
  totalPages?: number;
  first?: boolean;
  last?: boolean;
  empty?: boolean;
}

export interface SmeExamSummary {
  examCode: string;
  examName: string;
}

export interface SmeExamPatternSection {
  sectionName: string | null;
  questionType: string;
  questionCount: number;
  marksPerQuestion: number;
  negativeMarks: number | null;
}

export interface SmeExamPatternSubject {
  subjectId: number;
  subjectName: string;
  sections: SmeExamPatternSection[];
}

export interface SmeExamPattern {
  examCode: string;
  examName: string;
  version: string;
  durationMinutes: number;
  subjects: SmeExamPatternSubject[];
}

export interface SmeExamPatternSectionDraft {
  sectionName: string | null;
  questionType: string;
  questionCount: number;
  marksPerQuestion: number;
  negativeMarks: number | null;
}

export interface SmeExamPatternSubjectDraft {
  subjectId: number;
  subjectName: string;
  sections: SmeExamPatternSectionDraft[];
}

export interface SmeExamPatternUpsertRequest {
  examName?: string | null;
  version?: string | null;
  durationMinutes?: number | null;
  subjects: SmeExamPatternSubjectDraft[];
}

export interface SmeTestSchedule {
  startAt: string | null;
  endAt: string | null;
  timezone: string | null;
}

export interface SmeTestSectionProgress {
  sectionName: string | null;
  questionType: string;
  requiredCount: number;
  addedCount: number;
}

export interface SmeTestSubjectProgress {
  subjectId: number;
  subjectName: string;
  sections: SmeTestSectionProgress[];
}

export interface SmeTestQuestion {
  questionId: number;
  subjectId: number | null;
  subjectName: string | null;
  sectionName: string | null;
  questionType: string | null;
  displayOrder: number | null;
}

export interface SmeTestView {
  testId: number;
  testName: string;
  examCode: string;
  status: string;
  durationMinutes: number;
  instructions: string;
  patternVersion: string;
  schedule: SmeTestSchedule | null;
  version: number;
  subjects: SmeTestSubjectProgress[];
  questions: SmeTestQuestion[];
}

export interface StudentSmeTestSummary {
  testId: number;
  testName: string;
  examCode: string;
  status: string;
  durationMinutes: number;
  startAt: string | null;
  endAt: string | null;
  timezone: string | null;
}

export interface StudentSmeTestLaunchResponse {
  testId: number;
  testName: string | null;
}

export interface SmeQuestionOptionView {
  optionId: number;
  optionText: string | null;
  optionImageUrl: string | null;
  correct: boolean;
}

export interface SmeQuestionPreviewView {
  questionId: number;
  examId?: number | null;
  examName?: string | null;
  subjectId?: number | null;
  subjectName?: string | null;
  topicId?: number | null;
  topicName?: string | null;
  chapterId?: number | null;
  chapterName?: string | null;
  questionText?: string | null;
  questionType?: string | null;
  difficulty?: string | null;
  marks?: number | null;
  contentFormat?: string | null;
  options?: SmeQuestionOptionView[] | null;
  correctAnswer?: string | null;
  solution?: string | null;
}

export interface SmeQuestionSearchResponse {
  page: number;
  size: number;
  total: number;
  items: SmeQuestionPreviewView[];
}

export interface SmeValidationResponse {
  valid: boolean;
  errors: string[];
}

export interface SmeSuggestionSection {
  subjectId: number;
  subjectName: string;
  sectionName: string | null;
  questionType: string;
  requiredCount: number;
  addedCount: number;
  suggestedCount: number;
  questionIds: number[];
  questions?: SmeQuestionPreviewView[];
}

export interface SmeSuggestionResponse {
  sections: SmeSuggestionSection[];
}

export interface SmeAuditLogView {
  id: number;
  action: string;
  message: string;
  createdBy: number | null;
  createdAt: string | null;
}

export interface LookupOption {
  id: number;
  name: string;
  displayOrder?: number | null;
  description?: string | null;
}

export interface SmeQuestionOptionDraft {
  optionText?: string | null;
  optionImageUrl?: string | null;
  correct?: boolean;
}

export interface SmeCreateQuestionRequest {
  examName?: string | null;
  examId?: number | null;
  courseId?: number | null;
  subjectName?: string | null;
  subjectId?: number | null;
  chapterName?: string | null;
  chapterId?: number | null;
  topicName?: string | null;
  topicId?: number | null;
  teacherId?: number | null;
  questionText: string;
  contentFormat?: string | null;
  questionType: string;
  difficulty: string;
  marks: number;
  hint?: string | null;
  solution?: string | null;
  status?: string | null;
  options?: SmeQuestionOptionDraft[];
}

export interface CreateQuestionResponse {
  questionId: number | null;
  courseName?: string | null;
  subjectName?: string | null;
  chapterName?: string | null;
  topicName?: string | null;
  questionText?: string | null;
  contentFormat?: string | null;
  marks?: number | null;
  difficulty?: string | null;
  questionType?: string | null;
  hint?: string | null;
  solution?: string | null;
  status?: string | null;
  options?: Array<{
    optionText?: string | null;
    optionImageUrl?: string | null;
    correct?: boolean;
  }>;
}

export interface SmeTestCreateRequest {
  testName: string;
  examCode: string;
  instructions: string;
  startAt?: string;
  endAt?: string;
  timezone?: string;
}

export interface SmeTestUpdateRequest {
  testName?: string;
  instructions?: string;
  version: number;
}

export interface SmeAddQuestionsRequest {
  version: number;
  questions: Array<{
    questionId: number;
    sectionName?: string | null;
  }>;
}

export interface SmeRemoveQuestionsRequest {
  questionIds: number[];
  version: number;
}

export interface SmeReorderQuestionsRequest {
  questionIds: number[];
  version: number;
}

export interface SmeScheduleRequest {
  startAt: string;
  endAt: string;
  timezone: string;
  version: number;
}

export interface SmeSuggestRequest {
  difficulties?: string[];
  questionTypes?: string[];
  subjectIds?: number[];
  topicIds?: number[];
  chapterIds?: number[];
  maxPerSection?: number | null;
  apply?: boolean;
}

export interface SmeTestsListFilters {
  status?: string | null;
  examCode?: string | null;
  page?: number;
  size?: number;
}

export interface SmeQuestionSearchFilters {
  examCode?: string | null;
  subjectId?: number | null;
  topicId?: number | null;
  chapterId?: number | null;
  difficulty?: string | null;
  questionType?: string | null;
  page?: number;
  size?: number;
  patternOnly?: boolean;
}

export interface SectionSelection {
  subjectId: number;
  subjectName: string;
  sectionName: string | null;
  questionType: string;
}

export interface SectionValidationRequest {
  subjectId: number;
  sectionName: string | null;
}

export const SME_TEST_STATUS_OPTIONS = ['ALL', 'DRAFT', 'SCHEDULED', 'PUBLISHED'] as const;
export const SME_DIFFICULTY_OPTIONS = ['EASY', 'MEDIUM', 'HARD'] as const;
export const SME_QUESTION_TYPE_OPTIONS = ['MCQ', 'NAT', 'MULTI_CORRECT'] as const;
export const SME_TIMEZONE_OPTIONS = ['Asia/Calcutta', 'Asia/Kolkata', 'UTC'] as const;

export function coercePageResult<T>(source: SpringPageResponse<T> | UiPageResult<T> | null | undefined): UiPageResult<T> {
  if (!source) {
    return { items: [], page: 0, size: 20, total: 0, totalPages: 0 };
  }

  if ('items' in source && Array.isArray(source.items)) {
    return {
      items: source.items,
      page: source.page,
      size: source.size,
      total: source.total,
      totalPages: source.totalPages,
    };
  }

  const pageSource = source as SpringPageResponse<T>;
  const page = pageSource.number ?? 0;
  const size = pageSource.size ?? 20;
  const total = pageSource.totalElements ?? pageSource.content?.length ?? 0;

  return {
    items: pageSource.content ?? [],
    page,
    size,
    total,
    totalPages: pageSource.totalPages ?? Math.ceil(total / Math.max(size, 1)),
  };
}

export function sectionKey(subjectId: number | null | undefined, sectionName: string | null | undefined, questionType: string | null | undefined): string {
  return [subjectId ?? 'na', (sectionName ?? 'none').trim().toUpperCase(), (questionType ?? 'GENERIC').trim().toUpperCase()].join('::');
}

export function formatSectionLabel(sectionName: string | null | undefined, questionType: string | null | undefined): string {
  if (sectionName && questionType) {
    return `${sectionName} • ${questionType}`;
  }

  return sectionName || questionType || 'General';
}

export function questionSnippet(value: string | null | undefined, maxLength = 160): string {
  const plain = (value ?? '').replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim();

  if (!plain) {
    return 'Question statement is available in preview.';
  }

  return plain.length > maxLength ? `${plain.slice(0, maxLength).trim()}...` : plain;
}

export function percentage(done: number | null | undefined, total: number | null | undefined): number {
  const safeDone = done ?? 0;
  const safeTotal = total ?? 0;

  if (safeTotal <= 0) {
    return 0;
  }

  return Math.min(100, Math.round((safeDone / safeTotal) * 100));
}

export function friendlyStatus(status: string | null | undefined): string {
  return (status ?? 'DRAFT')
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, letter => letter.toUpperCase());
}

export function friendlyExamCode(examCode: string | null | undefined): string {
  return (examCode ?? 'Exam')
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, letter => letter.toUpperCase());
}

export function formatDateTime(value: string | null | undefined): string {
  if (!value) {
    return 'Not scheduled yet';
  }

  const parsed = new Date(value);
  if (!Number.isNaN(parsed.getTime())) {
    return new Intl.DateTimeFormat('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(parsed);
  }

  return value.replace('T', ' ');
}

export function toDateTimeLocal(value: string | null | undefined): string {
  if (!value) {
    return '';
  }

  if (value.length >= 16) {
    return value.slice(0, 16);
  }

  const parsed = new Date(value);
  if (Number.isNaN(parsed.getTime())) {
    return '';
  }

  const pad = (input: number) => input.toString().padStart(2, '0');
  return `${parsed.getFullYear()}-${pad(parsed.getMonth() + 1)}-${pad(parsed.getDate())}T${pad(parsed.getHours())}:${pad(parsed.getMinutes())}`;
}

export function parseApiError(error: unknown): string {
  const err = error as {
    error?: { message?: string; error?: string; fields?: Record<string, string> };
    message?: string;
    status?: number;
  };

  if (err?.error?.fields) {
    const fieldMessage = Object.values(err.error.fields).join(' ');
    if (fieldMessage) {
      return fieldMessage;
    }
  }

  return err?.error?.message || err?.error?.error || err?.message || 'Something went wrong while talking to the server.';
}
