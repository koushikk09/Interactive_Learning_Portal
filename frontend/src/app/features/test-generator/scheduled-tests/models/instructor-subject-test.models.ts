export interface InstructorLookupOption {
  id: number;
  name: string;
}

export interface InstructorQuestionOptionView {
  id: number;
  optionText: string | null;
  optionImageUrl: string | null;
  correct: boolean;
}

export interface InstructorQuestionView {
  questionId: number;
  examId: number | null;
  examName: string | null;
  subjectId: number | null;
  subjectName: string | null;
  topicId: number | null;
  topicName: string | null;
  chapterId: number | null;
  chapterName: string | null;
  questionText: string | null;
  questionType: string | null;
  difficulty: string | null;
  marks: number | null;
  numericalMin: number | null;
  numericalMax: number | null;
  options: InstructorQuestionOptionView[];
}

export interface InstructorSubjectTestView {
  testId: number;
  creatorId: number;
  testName: string;
  examId: number;
  examName: string | null;
  subjectId: number;
  subjectName: string | null;
  status: string;
  totalQuestions: number | null;
  totalMarks: number | null;
  durationMinutes: number | null;
  startTime: string | null;
  endTime: string | null;
  questions: InstructorQuestionView[];
}

export interface InstructorSubjectTestCreateRequest {
  testName: string;
  examId: number;
  subjectId: number;
  durationMinutes?: number | null;
  startTime: string;
  endTime: string;
  questionIds: number[];
}

export interface InstructorSubjectTestUpdateRequest {
  testName?: string | null;
  examId?: number | null;
  subjectId?: number | null;
  durationMinutes?: number | null;
  startTime?: string | null;
  endTime?: string | null;
}

export interface InstructorQuestionSearchFilters {
  examId: number;
  subjectId: number;
  topicId?: number | null;
  chapterId?: number | null;
  questionType?: string | null;
  search?: string | null;
}

export interface InstructorQuestionMutationRequest {
  questionIds: number[];
}

export const INSTRUCTOR_QUESTION_TYPE_OPTIONS = ['ALL', 'MCQ', 'MSQ', 'NUMERICAL'] as const;

export function friendlyStatusLabel(status: string | null | undefined): string {
  return (status ?? 'DRAFT')
    .toLowerCase()
    .replace(/_/g, ' ')
    .replace(/\b\w/g, letter => letter.toUpperCase());
}

export function formatDateTime(value: string | null | undefined): string {
  if (!value) {
    return 'Not scheduled';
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

export function questionSnippet(value: string | null | undefined, maxLength = 150): string {
  const plain = (value ?? '').replace(/<[^>]+>/g, ' ').replace(/\s+/g, ' ').trim();
  if (!plain) {
    return 'Question text is available after loading.';
  }
  return plain.length > maxLength ? `${plain.slice(0, maxLength).trim()}...` : plain;
}

export function parseApiError(error: unknown): string {
  const err = error as {
    error?: { message?: string; error?: string; fields?: Record<string, string> };
    message?: string;
  };

  if (err?.error?.fields) {
    const fieldMessage = Object.values(err.error.fields).join(' ');
    if (fieldMessage) {
      return fieldMessage;
    }
  }

  return err?.error?.message || err?.error?.error || err?.message || 'Something went wrong while talking to the server.';
}
