import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-select-exam',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './select-exam.html'
})
export class SelectExamComponent {

   
  currentStep: number = 1;
  selectedExam: string | null = null;
  selectedType: string | null = null;

  exams = [
    {
      name: 'JEE',
      display: 'JEE Mains',
      description: 'Engineering entrance exam for top IITs and NITs',
      icon: '🎯',
      popular: true
    },
    {
      name: 'BITSAT',
      display: 'BITSAT',
      description: 'BITS Pilani entrance exam for engineering',
      icon: '🔬',
      popular: false
    },
    {
      name: 'NEET',
      display: 'NEET',
      description: 'Medical entrance exam for MBBS and BDS',
      icon: '🩺',
      popular: true
    },
    {
      name: 'EAMCET',
      display: 'EAMCET',
      description: 'AP & Telangana engineering entrance',
      icon: '📐',
      popular: false
    }
  ];

  courseTypes = [
  {
    key: 'test',
    title: 'Test Generator',
    description: 'Practice with unlimited tests',
    icon: '📝'
  },
  {
    key: 'video',
    title: 'Video Lectures',
    description: 'Comprehensive video lectures',
    icon: '🎥'
  },
  {
    key: 'worksheet',
    title: 'Worksheets',
    description: 'Printable practice sheets',
    icon: '📄'
  },
  {
    key: 'combo',
    title: 'Combo Plans',
    description: 'Tests + Videos + Worksheets',
    icon: '🎁'
  }
];

  constructor(private router: Router) {}

  
  // Step 1 → Select Exam
  exploreExam(exam: string) {
    this.selectedExam = exam;
    this.currentStep = 2;
  }

  // Step 2 → Select Course Type
  selectCourseType(type: string) {
    if (!this.selectedExam) return;
    this.currentStep = 3;

    this.router.navigate([
      '/buy-courses/courses',
      this.selectedExam.toLowerCase(),
      type
    ]);
  }

}