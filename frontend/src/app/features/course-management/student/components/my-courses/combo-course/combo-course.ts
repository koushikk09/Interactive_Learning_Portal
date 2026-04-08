import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { CourseStructure } from '../../../models/models/course-structure';
import { CourseService } from '../../../services/course-service';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './combo-course.html'
})
export class ComboCourseComponent implements OnInit {
  data?: CourseStructure;
  selectedSubjectId: number | null = null;

  constructor(
    private service: CourseService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const courseId = Number(this.route.snapshot.paramMap.get('courseId'));
    this.service.getCourseStructure(courseId).subscribe((res: CourseStructure) => {
      this.data = res;
    });
  }

  goToVideos(): void {
    if (this.selectedSubjectId !== null) {
      this.router.navigate(['/student/topics', this.selectedSubjectId]);
    }
  }
}
