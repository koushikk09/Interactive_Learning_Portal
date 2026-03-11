// import { Component, OnInit } from '@angular/core';
// import { CommonModule } from '@angular/common';
// import { ActivatedRoute, Router } from '@angular/router';
// import { SubjectService } from '../../services/subject-service';
// import { Subject } from '../../models/models/subject-model';

// @Component({
//   selector: 'app-subjects',
//   standalone: true,
//   imports: [CommonModule],
//   templateUrl: './subject.html'
// })
// export class SubjectsComponent implements OnInit {

//   subjects: Subject[] = [];
//   courseId!: number;

//   constructor(
//     private route: ActivatedRoute,
//     private subjectService: SubjectService,
//     private router: Router
//   ) { }

//   ngOnInit(): void {
//     this.courseId = Number(this.route.snapshot.paramMap.get('courseId'));
//     console.log('Course ID:', this.courseId);
//     this.loadSubjects();
//   }

//   loadSubjects(): void {
//     this.subjectService.getSubjectsByCourse(this.courseId)
//       .subscribe(data => {
//         this.subjects = data;
//       });
//   }

//   openSubject(subjectId: number): void {
//     this.router.navigate(['/subject', subjectId]);
//   }
// }