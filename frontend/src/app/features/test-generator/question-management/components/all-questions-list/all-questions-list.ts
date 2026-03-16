import { Component, OnInit, signal } from '@angular/core';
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

  // Signals
  questions = signal<QuestionResponse[]>([]);
  allQuestions = signal<QuestionResponse[]>([]);

  // Filters from query params
  subject?: string;
  topic?: string;
  chapter?: string;

  constructor(
    private questionService: QuestionService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {

    // Read query parameters
    this.route.queryParams.subscribe(params => {
      this.subject = params['subject'];
      this.topic = params['topic'];
      this.chapter = params['chapter'];

      this.loadQuestions();
    });

  }

  loadQuestions(): void {

    this.questionService.getAllQuestions().subscribe({
      next: (data: QuestionResponse[]) => {

        this.allQuestions.set(data);

        let filtered = data;

        // Apply filters if coming from Question Bank
        if (this.subject && this.topic && this.chapter) {
          filtered = data.filter(q =>
            q.subjectName === this.subject &&
            q.topicName === this.topic &&
            q.chapterName === this.chapter
          );
        }

        this.questions.set(filtered);

        console.log('Filtered Questions:', filtered);
      },
      error: (err) => {
        console.error('Error fetching questions:', err);
      }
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
        console.error('Delete failed:', err);
      }
    });

  }

  // Optional: Show all questions again
  clearFilter(): void {
    this.questions.set(this.allQuestions());
  }

}