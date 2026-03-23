import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminCourseService } from '../../services/admin-course-service';
import { Course } from '../../models/admin-course';
import { CreateCourseComponent } from '../create-course/create-course';

@Component({
  selector: 'app-admin-course-list',
  standalone: true,
  imports: [CommonModule, CreateCourseComponent],
  templateUrl: './admin-course-list.html'
})
export class AdminCourseListComponent implements OnInit {

  courses = signal<Course[]>([]);
  loading = signal(false);
  selectedType = signal<number>(1);

  subjectMap: { [key: number]: string } = {};

  courseTypes = [
    { id: 1, name: 'Video Lectures' },
    { id: 2, name: 'Worksheets' },
    { id: 3, name: 'Test Series' },
    { id: 4, name: 'Combo Plans' }
  ];

  showCreateDropdown = false;
  showCreateDialog = false;

  constructor(private courseService: AdminCourseService) { }

  ngOnInit() {
    this.fetchCourses();
  }

  fetchCourses() {
  const type = this.selectedType();

  this.loading.set(true);
  this.courses.set([]);
  this.subjectMap = {}; 

  this.courseService.getCoursesByType(type)
    .subscribe({
      next: (res: any[]) => {

        const formatted = res.map(c => ({
          ...c,
          isActive: c.isActive == 1 || c.isActive === true
        }));

        this.courses.set(formatted);

        // ✅ IMPORTANT FIX: allow examId = 0
        const examIds = [...new Set(
          formatted
            .map(c => c.examId)
            .filter(id => id !== null && id !== undefined) // keep 0
        )];

        console.log('Exam IDs:', examIds);

        // ✅ Fetch subjects
        examIds.forEach((examId: number) => {

          this.courseService.getSubjectsByExam(examId).subscribe({
            next: (subjects: any[]) => {

              console.log('Subjects for exam', examId, subjects);

              subjects.forEach(s => {
                this.subjectMap[s.id] = s.name;
              });

              console.log('Updated subjectMap:', this.subjectMap);
            },
            error: (err) => {
              console.error('Subject API error:', err);
            }
          });

        });

        this.loading.set(false);
      },
      error: (err) => {
        console.error('API ERROR:', err);
        this.loading.set(false);
      }
    });
}
  onTypeChange(event: any) {
    this.selectedType.set(+event.target.value);
    this.fetchCourses();
  }

  editCourse(course: Course) {
    alert('Edit: ' + course.title);
  }

  toggleCreateDropdown() {
    this.showCreateDropdown = !this.showCreateDropdown;
  }

  selectCreateOption(type: string) {
    this.showCreateDropdown = false;

    if (type === 'combo') {
      alert("Combo course not implemented yet");
    } else {
      this.showCreateDialog = true;
    }
  }

  closeDialog() {
    this.showCreateDialog = false;
    this.fetchCourses();
  }
}