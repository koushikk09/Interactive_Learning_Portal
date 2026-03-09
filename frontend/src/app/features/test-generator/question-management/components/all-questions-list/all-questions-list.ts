import { Component, OnInit } from '@angular/core';
import { QuestionService } from '../../services/question.service';
import { QuestionResponse } from '../../models/question-response.model';
import { CommonModule } from '@angular/common';
import { ChangeDetectorRef } from '@angular/core';
import { signal } from '@angular/core';

@Component({
  selector: 'app-all-questions-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './all-questions-list.html',
  styleUrl: './all-questions-list.css',
})
export class AllQuestionsList implements OnInit {

questions = signal<QuestionResponse[]>([]);

  constructor(private questionService: QuestionService, private cdr: ChangeDetectorRef) {}

  ngOnInit(): void {
    this.loadQuestions();
  }

  loadQuestions(): void {
    this.questionService.getAllQuestions().subscribe({
      next: (data: QuestionResponse[]) => {
        this.questions.set(data);
          console.log('API Response:', data);
       
      },
      error: (err) => {
        console.error('Error fetching questions:', err);
      }
    });
  }

  deleteQuestion(questionNumber: number) :void{

  const confirmDelete = confirm('Are you sure you want to delete this question?');

  if (!confirmDelete) return;

  this.questionService.deleteQuestion(questionNumber).subscribe({
    next: () => {
   
      this.questions.update(qs =>
        qs.filter(q => q.questionNumber !== questionNumber)
      );
    },
    error: (err) => {
      console.error('Delete failed:', err);
    }
  });
}

}