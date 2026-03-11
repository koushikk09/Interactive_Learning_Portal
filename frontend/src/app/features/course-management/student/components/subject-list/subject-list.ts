import { Component,OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute,Router } from '@angular/router';
import { SubjectService } from '../../services/subject-service';
import { Subject } from '../../models/models/subject';

@Component({
 selector:'app-subject-list',
 standalone:true,
 imports:[CommonModule],
 templateUrl:'./subject-list.html'
})
export class SubjectListComponent implements OnInit{

 subjects:Subject[]=[];
 courseId!:number;

 constructor(
  private route:ActivatedRoute,
  private subjectService:SubjectService,
  private router:Router
 ){}

 ngOnInit(){

  this.courseId=Number(this.route.snapshot.paramMap.get('courseId'));

  this.subjectService.getSubjects(this.courseId)
  .subscribe(data=>{
    this.subjects=data;
  });

 }

 openSubject(subject:Subject){
  this.router.navigate(['/topics',subject.id]);
 }

}