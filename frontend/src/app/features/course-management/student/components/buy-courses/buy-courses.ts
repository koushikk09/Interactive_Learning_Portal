import { Component } from '@angular/core';
import { RouterOutlet, Routes } from '@angular/router';
import { SelectExamComponent } from '../select-exam/select-exam';
import { CourseListComponent } from '../course-list/course-list';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-buy-courses',
  standalone: true,
  imports: [CommonModule,RouterOutlet],
  templateUrl: './buy-courses.html'
})
export class BuyCoursesComponent {}
export const BUY_COURSES_ROUTES: Routes = [
  {
    path: '',
    component: BuyCoursesComponent,
    children: [
      { path: '', component: SelectExamComponent },
      { path: 'course-list/:exam/:type', component: CourseListComponent }
    ]
  }
];