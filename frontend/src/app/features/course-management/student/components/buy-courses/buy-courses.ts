import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ExamService } from '../../services/exam-service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-buy-courses',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './buy-courses.html'
})
export class BuyCoursesComponent implements OnInit {

  exams = signal<any[]>([]);
  selectedExam = signal<any | null>(null);

  searchText = signal('');

  courseTypes = [
    { id:1, name:'Video Lectures', desc:'Recorded videos covering complete syllabus.' },
    { id:2, name:'Test Series', desc:'Full-length mock exams for practice.' },
    { id:3, name:'Worksheets', desc:'Structured practice sheets for students.' },
    { id:4, name:'Test Generator', desc:'Generate unlimited custom tests.' },
    { id:5, name:'Combo Pack', desc:'Combination of videos + tests + worksheets.' }
  ];

  constructor(
    private examService:ExamService,
    private router:Router
  ){}

  ngOnInit(){

    this.examService.getExams().subscribe(data=>{
      this.exams.set(data);
    });

  }

  /* Search Function */

  filteredExams = computed(()=>{
    return this.exams().filter(e =>
      e.name.toLowerCase().includes(this.searchText().toLowerCase())
    );
  });

  searchExam(event:any){
    this.searchText.set(event.target.value);
  }

  selectExam(event:any){

    const examId = Number(event.target.value);
    const exam = this.exams().find(e => e.id === examId);

    this.selectedExam.set(exam);

  }

  explore(typeId:number){

    if(!this.selectedExam()) return;

    this.router.navigate([
      '/buy-courses/courses',
      typeId
    ]);

  }

}