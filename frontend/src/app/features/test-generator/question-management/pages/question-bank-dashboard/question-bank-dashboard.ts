import { ChangeDetectionStrategy, Component, computed, effect, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { QuestionService } from '../../services/question.service';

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
export class QuestionBankDashboard {
  constructor(
    private router: Router,
    private questionService: QuestionService
  ) {}

  banks = signal<QuestionBank[]>([]);
  searchText = signal('');
  topics = signal<string[]>([]);
  selectedTopic = signal<string>('');
  filteredBanks = signal<QuestionBank[]>([]);

  ngOnInit() {
    this.questionService.getQuestionBanks().subscribe({
      next: (res) => {
<<<<<<< HEAD
        const banks = (res ?? []).map((b: any) => ({
          subject: b.subjectName,
          topic: b.topicName,
          chapter: b.chapterName,
          subjectId: b.subjectId,
          topicId: b.topicId,
          chapterId: b.chapterId,
          questions: b.questionCount,
          difficulty: this.mapDifficulty(b.difficulty)
        }));
        this.banks.set(banks);
=======
        console.log('Question summary loaded:', res);
        this.summary.set(res);
>>>>>>> db15498b7f29b99a2fe6668f100e77701e4ec508
      },
      error: (err) => {
        console.error('Failed to load question banks:', err);
      }
    });
  }

  questionBanks = computed<QuestionBank[]>(() => this.banks());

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

  totalQuestions = computed(() =>
    this.questionBanks().reduce((total, bank) => total + (Number(bank.questions) || 0), 0)
  );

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
