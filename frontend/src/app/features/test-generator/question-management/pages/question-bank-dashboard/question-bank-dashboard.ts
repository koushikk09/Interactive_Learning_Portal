import { ChangeDetectionStrategy, Component, computed, effect, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { QuestionService } from '../../services/question.service';

interface QuestionBankApiRow {
  subjectName?: string | null;
  subjectId?: number | null;
  topicId?: number | null;
  chapterId?: number | null;
  topicName?: string | null;
  chapterName?: string | null;
  questionCount?: number | null;
  difficulty?: string | null;
}

interface QuestionBank {
  subject: string;
  subjectId: number;
  topicId: number;
  chapterId: number;
  topic: string;
  chapter: string;
  questions: number;
  difficulty: 'Easy' | 'Medium' | 'Hard';
}

@Component({
  selector: 'app-question-bank-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './question-bank-dashboard.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class QuestionBankDashboard implements OnInit {
  constructor(
    private router: Router,
    private questionService: QuestionService
  ) {}

  banks = signal<QuestionBank[]>([]);
  searchText = signal('');
  topics = signal<string[]>([]);
  selectedTopic = signal<string>('');
  filteredBanks = signal<QuestionBank[]>([]);
  summaryLoaded = signal(false);
  totalQuestionCount = signal(0);

  ngOnInit() {
    this.questionService.getQuestionSummary().subscribe({
      next: (res: any) => {
        this.totalQuestionCount.set(Number(res?.totalQuestions ?? 0));
        this.summaryLoaded.set(true);
      },
      error: (err) => {
        console.error('Failed to load question summary:', err);
        this.summaryLoaded.set(true);
      }
    });

    this.questionService.getQuestionBanks().subscribe({
      next: (res) => {
        const banks = (res ?? []).map((row: QuestionBankApiRow) => ({
          subject: row.subjectName ?? 'Unknown Subject',
          topic: row.topicName ?? 'General',
          chapter: row.chapterName ?? 'General',
          subjectId: row.subjectId ?? 0,
          topicId: row.topicId ?? 0,
          chapterId: row.chapterId ?? 0,
          questions: row.questionCount ?? 0,
          difficulty: this.mapDifficulty(row.difficulty ?? 'MEDIUM')
        }));
        this.banks.set(banks);
      },
      error: (err) => {
        console.error('Failed to load question banks:', err);
      }
    });
  }

  questionBanks = computed<QuestionBank[]>(() => this.banks());
  totalQuestions = computed(() => this.totalQuestionCount());

  filterEffect = effect(() => {
    const banks = this.questionBanks();
    const selected = this.selectedTopic();
    const search = this.searchText().toLowerCase().trim();

    const uniqueTopics = new Set(banks.map(b => b.topic));
    this.topics.set(Array.from(uniqueTopics));

    let filtered = banks;

    if (selected) {
      filtered = filtered.filter(b =>
        b.topic.toLowerCase() === selected.toLowerCase()
      );
    }

    if (search) {
      filtered = filtered.filter(b =>
        b.topic.toLowerCase().includes(search) ||
        b.subject.toLowerCase().includes(search) ||
        b.chapter.toLowerCase().includes(search)
      );
    }

    this.filteredBanks.set(filtered);
  });

  topicsCount = computed(() => {
    const uniqueTopics = new Set(this.questionBanks().map((b: QuestionBank) => b.topicId));
    return uniqueTopics.size;
  });

  chaptersCount = computed(() => {
    const uniqueChapters = new Set(this.questionBanks().map((b: QuestionBank) => b.chapterId));
    return uniqueChapters.size;
  });

  mapDifficulty(level: string): 'Easy' | 'Medium' | 'Hard' {
    switch (level) {
      case 'EASY': return 'Easy';
      case 'MEDIUM': return 'Medium';
      case 'HARD': return 'Hard';
      default: return 'Medium';
    }
  }

  getDifficultyClass(level: string): string {
    switch (level) {
      case 'Easy': return 'bg-green-100 text-green-600';
      case 'Medium': return 'bg-yellow-100 text-yellow-600';
      case 'Hard': return 'bg-red-100 text-red-600';
      default: return '';
    }
  }

  viewQuestions(bank: QuestionBank) {
    console.log('Clicked bank:', bank);

    this.router.navigate(
      ['/instructor/test-generator/question-management/all-questions'],
      {
        queryParams: {
          subjectId: bank.subjectId,
          topicId: bank.topicId,
          chapterId: bank.chapterId
        }
      }
    );
  }

  onTopicChange(event: any) {
    this.selectedTopic.set(event.target.value);
  }

  goToCreateQuestion() {
    this.router.navigate([
      '/instructor/test-generator/question-management/create-question'
    ]);
  }

  gotoUploadBulk() {
    this.router.navigate([
      '/instructor/test-generator/question-management/upload-bulk'
    ]);
  }
}
