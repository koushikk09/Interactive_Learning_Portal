import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { Location } from '@angular/common';
import { CourseService } from '../../../services/course-service';
import { Course } from '../../../models/models/course';

@Component({
  standalone: true,
  selector: 'app-combo-course',
  imports: [CommonModule, FormsModule],
  templateUrl: './combo-course.html'
})
export class ComboCourseComponent implements OnInit {

  courses: Course[] = [];

  subjects: { id: number; name: string }[] = [];

  selectedSubjectId: number | null = null;

  // button states
  hasVideos = false;
  hasTests = false;
  hasWorksheets = false;

  constructor(
    private service: CourseService,
    private route: ActivatedRoute,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    const comboIdParam = this.route.snapshot.paramMap.get('courseId');

    if (!comboIdParam) {
      console.error('Combo ID missing');
      return;
    }

    const comboId = Number(comboIdParam);

    this.service.getComboCourses(comboId).subscribe({
      next: (res: Course[]) => {
        this.courses = res ?? [];
        this.extractSubjects();
      },
      error: (err) => console.error('Error fetching combo courses', err)
    });
  }

  //  Extract unique subjects
  private extractSubjects(): void {
    const map = new Map<number, string>();

    this.courses.forEach(course => {
      const subject = course.subject;
      if (subject && !map.has(subject.id)) {
        map.set(subject.id, subject.name);
      }
    });

    this.subjects = Array.from(map.entries()).map(([id, name]) => ({ id, name }));
  }

  //  On subject select → enable buttons
  onSubjectChange(): void {
    if (!this.selectedSubjectId) return;

    const subjectCourses = this.courses.filter(
      c => c.subject?.id === this.selectedSubjectId
    );

    const types = new Set(
      subjectCourses.map(c => c.courseType?.id)
    );

    this.hasVideos = types.has(1);
    this.hasTests = types.has(2);
    this.hasWorksheets = types.has(3);
  }

  //  Navigation
  goToVideos(): void {
    if (!this.selectedSubjectId || !this.hasVideos) return;

    this.router.navigate(['/courses', this.selectedSubjectId, 'topics']);
  }

  goToTests(): void {
    if (!this.hasTests) return;

    // TODO: add test dashboard route
    console.log('Navigate to Test Dashboard');
  }

  goToWorksheets(): void {
    if (!this.hasWorksheets) return;

    // TODO: add worksheet route
    console.log('Navigate to Worksheets');
  }

  goBack(): void {
    this.location.back();
  }
}