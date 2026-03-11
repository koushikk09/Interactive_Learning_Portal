import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { CourseService } from '../../services/course-service';
import { Course } from '../../models/models/course';

@Component({
 selector:'app-course-list',
 standalone:true,
 imports:[CommonModule],
 templateUrl:'./course-list.html'
})
export class CourseListComponent implements OnInit{

 courses=signal<Course[]>([]);
 typeId!:number;

 constructor(
  private route:ActivatedRoute,
  private courseService:CourseService
 ){}

 ngOnInit(){

  this.typeId=Number(this.route.snapshot.paramMap.get('typeId'));

  this.courseService.getCoursesByType(this.typeId)
  .subscribe(data=>{
    this.courses.set(data);
  });

 }

 buy(course:Course){
  alert("Redirecting to payment gateway for "+course.title);
 }

}