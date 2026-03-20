import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-custom-tests',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './custom-tests.component.html',
})
export class CustomTestsComponent {
  constructor(private router:Router) {}

  subjects = ['Mathematics', 'Science', 'History', 'English', 'Geography'];

  topicsBySubject: Record<string, string[]> = {
    Mathematics: ['Algebra', 'Geometry', 'Calculus', 'Statistics', 'Trigonometry', 'Number Theory'],
    Science: ['Physics', 'Chemistry', 'Biology', 'Earth Science', 'Astronomy'],
    History: ['Ancient History', 'Modern History', 'World Wars', 'American History', 'European History'],
    English: ['Grammar', 'Literature', 'Writing', 'Poetry', 'Comprehension'],
    Geography: ['Physical Geography', 'Human Geography', 'Map Skills', 'Climate', 'Geopolitics'],
  };

  difficulties = ['Easy', 'Medium', 'Hard', 'Expert'];
  questionOptions = ['5 Questions', '10 Questions', '15 Questions', '20 Questions', '25 Questions'];
  timerOptions = ['No Timer', '5 Minutes', '10 Minutes', '15 Minutes', '20 Minutes', '30 Minutes'];

  selectedSubject = 'Mathematics';
  selectedTopic = 'Algebra';
  selectedDifficulty = 'Medium';
  selectedQuestions = '5 Questions';
  selectedTimer = '10 Minutes';

  get topics(): string[] {
    return this.topicsBySubject[this.selectedSubject] || [];
  }

  onSubjectChange(): void {
    this.selectedTopic = this.topics[0] || '';
  }

  generateTest(): void {
    this.router.navigate([
  'student/test-generator/exam/custom-test',
  this.selectedSubject,
  this.selectedTopic,
  this.selectedDifficulty,
  this.selectedQuestions,
  this.selectedTimer
]);
    // Hook up your test generation logic here
  }
}
