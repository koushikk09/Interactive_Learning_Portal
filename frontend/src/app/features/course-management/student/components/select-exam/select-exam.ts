// import { Component,OnInit } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { Router } from '@angular/router';
// import { ExamService } from '../../services/exam-service';
// import { Exam } from '../../models/models/exam';

// @Component({
//   selector:'app-select-exam',
//   standalone:true,
//   imports:[CommonModule],
//   templateUrl:'./select-exam.html'
// })
// export class SelectExamComponent implements OnInit{

//   exams:Exam[]=[];

//   constructor(
//     private examService:ExamService,
//     private router:Router
//   ){}

//   ngOnInit(){
//     this.examService.getExams().subscribe(data=>{
//       this.exams=data;
//     });
//   }

//   selectExam(exam:Exam){
//     this.router.navigate(['/buy-courses/types',exam.id]);
//   }

// }