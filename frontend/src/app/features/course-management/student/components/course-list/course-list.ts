import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CoursePackageService } from '../../services/course-package-service';
import { CoursePackage } from '../../models/models/course-package';

@Component({
  selector: 'app-course-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './course-list.html'
})
export class CourseListComponent implements OnInit {

  exam!: string;
  type!: string;
  courses: CoursePackage[] = [];
  currentStep: number = 3;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CoursePackageService
  ) {}

  ngOnInit() {

    this.exam = this.route.snapshot.paramMap.get('exam')!.toLowerCase();
    this.type = this.route.snapshot.paramMap.get('type')!;

    this.loadCourses();
  }

  loadCourses() {
    this.courseService
      .getCoursesByExamAndType(this.exam, this.type)
      .subscribe(data => {
        this.courses = data;
      });
  }

  goBack() {
    this.router.navigate(['/buy-courses']);
  }

  buyCourse(course: CoursePackage) {
    alert(`Redirecting to payment gateway for ${course.name}...`);
  }
}