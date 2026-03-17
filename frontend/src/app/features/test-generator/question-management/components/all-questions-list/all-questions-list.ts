import { Component, OnInit, signal, effect } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-all-questions-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './all-questions-list.html',
  styleUrl: './all-questions-list.css',
})
export class AllQuestionsList implements OnInit {

  // ✅ Signals
  questions = signal<QuestionResponse[]>([]);
  allQuestions = signal<QuestionResponse[]>([]);

  // ✅ Filters
  subject?: string;
  topic?: string;
  chapter?: string;

  constructor(
    private questionService: QuestionService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  filterEffect = effect(() => {

    const data = this.questionService.questions();

    if (!data || data.length === 0) return;

    this.allQuestions.set(data);

    let filtered = data;

    if (this.subject && this.topic && this.chapter) {
      filtered = data.filter(q =>
        q.subjectName === this.subject &&
        q.topicName === this.topic &&
        q.chapterName === this.chapter
      );
    }

    this.questions.set(filtered);

  });

  ngOnInit(): void {

    // ✅ Call API ONLY ONCE (cached in service)
    this.questionService.loadQuestions();

    // ✅ Listen to query params
    this.route.queryParams.subscribe(params => {
      this.subject = params['subject'];
      this.topic = params['topic'];
      this.chapter = params['chapter'];
    });

   

  }

  editQuestion(questionNumber: number): void {
    this.router.navigate([
      'instructor/test-generator/question-management/update-question',
      questionNumber
    ]);
  }

  deleteQuestion(questionText: string): void {

    const confirmDelete = confirm('Are you sure you want to delete this question?');
    if (!confirmDelete) return;

    this.questionService.deleteQuestion(questionText).subscribe({
      next: () => {
        this.questions.update(qs =>
          qs.filter(q => q.questionText !== questionText)
        );

        this.allQuestions.update(qs =>
          qs.filter(q => q.questionText !== questionText)
        );
      },
      error: (err) => {
        alert('Failed to delete question. Please try again.');
        console.error('Delete failed:', err);
      }
    });

  }

  clearFilter(): void {
    this.questions.set(this.allQuestions());
  }

}