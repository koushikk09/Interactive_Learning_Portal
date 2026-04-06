import { ChangeDetectionStrategy, Component, signal, computed, effect } from '@angular/core';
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

  // ✅ Store full summary response
  summary = signal<any>(null);
  searchText = signal('');

  // ✅ Topic filter
  topics = signal<string[]>([]);
  selectedTopic = signal<string>('');

  // ✅ Filtered banks (NEW)
  filteredBanks = signal<QuestionBank[]>([]);

  ngOnInit() {
    this.questionService.getQuestionSummary().subscribe({
      next: (res) => {
        console.log('Question summary loaded:', res);
        this.summary.set(res);
      },
      error: (err) => {
        console.error('Failed to load question summary:', err);
      }
    });
  }

  // ✅ Convert backend → UI model
  questionBanks = computed<QuestionBank[]>(() => {
    const data = this.summary();
    if (!data) return [];

    return data.banks.map((b: any) => ({
      subject: b.subjectName,
      topic: b.topicName,
      chapter: b.chapterName,
      subjectId: b.subjectId,
      topicId: b.topicId,
      chapterId: b.chapterId,
      questions: b.questionCount,
      difficulty: this.mapDifficulty(b.difficulty)
    }));
  });

  // ✅ AUTO RUN when data OR filter changes
  filterEffect = effect(() => {

  const banks = this.questionBanks();
  const selected = this.selectedTopic();
  const search = this.searchText().toLowerCase().trim();

  // ✅ topics generation
  const uniqueTopics = new Set(banks.map(b => b.topic));
  this.topics.set(Array.from(uniqueTopics));

  // ✅ filtering logic (topic + search)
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

  // ✅ Stats
  totalQuestions = computed(() => this.summary()?.totalQuestions ?? 0);
 
 

  topicsCount = computed(() => {
  const data = this.summary();
  if (!data?.banks) return 0;

  const uniqueTopics = new Set(
    data.banks.map((b: any) => b.topicId)
  );

  return uniqueTopics.size;
});

chaptersCount = computed(() => {
  const data = this.summary();
  if (!data?.banks) return 0;

  const uniqueChapters = new Set(
    data.banks.map((b: any) => b.chapterId)
  );

  return uniqueChapters.size;
});

  // ✅ Difficulty Mapping
  mapDifficulty(level: string): 'Easy' | 'Medium' | 'Hard' {
    switch (level) {
      case 'EASY': return 'Easy';
      case 'MEDIUM': return 'Medium';
      case 'HARD': return 'Hard';
      default: return 'Medium';
    }
  }

  // ✅ Difficulty Badge
  getDifficultyClass(level: string): string {
    switch (level) {
      case 'Easy': return 'bg-green-100 text-green-600';
      case 'Medium': return 'bg-yellow-100 text-yellow-600';
      case 'Hard': return 'bg-red-100 text-red-600';
      default: return '';
    }
  }

  // ✅ Navigation (UNCHANGED)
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

  // ✅ Topic change handler (for UI)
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
