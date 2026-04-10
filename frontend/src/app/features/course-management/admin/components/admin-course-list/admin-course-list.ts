import { Component, OnInit, signal, ElementRef, ViewChild, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AdminCourseService } from '../../services/admin-course-service';
import { Course } from '../../models/admin-course';
import { EditCourseComponent } from '../edit-course/edit-course';

@Component({
  selector: 'app-admin-course-list',
  standalone: true,
  imports: [CommonModule, EditCourseComponent],
  templateUrl: './admin-course-list.html'
})
export class AdminCourseListComponent implements OnInit {

  courses = signal<Course[]>([]);
  loading = signal(false);
  selectedType = signal<number>(1);

  exams: any[] = [];

  // ✅ Maps for fast lookup
  subjectMap: { [key: number]: string } = {};
  teacherMap: { [key: number]: string } = {};

  // ✅ Cache to avoid repeated API calls
  loadedExamIds = new Set<number>();
  loadedSubjectIds = new Set<number>();

  showCreateDropdown = false;
  showEditDialog = false;

  selectedCourse!: Course;

  @ViewChild('dropdownContainer') dropdownContainer!: ElementRef;

  courseTypes = [
    { id: 1, name: 'Video Lectures' },
    { id: 2, name: 'Worksheets' },
    { id: 3, name: 'Test Series' },
    { id: 4, name: 'Combo Plans' }
  ];

  constructor(
    private courseService: AdminCourseService,
    private router: Router
  ) {}

  ngOnInit() {
    this.fetchCourses();

    // ✅ Load exams once
    this.courseService.getExams()
      .subscribe(res => this.exams = res);
  }

  // ================= FETCH COURSES =================
  fetchCourses() {
    const type = this.selectedType();
    this.loading.set(true);

    this.courseService.getCoursesByType(type).subscribe({
      next: (res: any[]) => {

        const formatted = res.map(c => ({
          ...c,
          isActive: c.isActive == 1 || c.isActive === true
        }));

        this.courses.set(formatted);

        // ✅ Load subjects + teachers properly
        formatted.forEach(course => {

          // ---- SUBJECTS ----
          if (course.examId && !this.loadedExamIds.has(course.examId)) {

            this.loadedExamIds.add(course.examId);

            this.courseService.getSubjectsByExam(course.examId).subscribe(subjects => {

              subjects.forEach(s => {
                this.subjectMap[s.id] = s.name;

                // ---- TEACHERS ----
                if (!this.loadedSubjectIds.has(s.id)) {

                  this.loadedSubjectIds.add(s.id);

                  this.courseService.getTeachersBySubject(s.id).subscribe(teachers => {
                    teachers.forEach(t => {
                      this.teacherMap[t.id] = t.fullName;
                    });
                  });

                }
              });

            });
          }

        });

        this.loading.set(false);
      },
      error: err => {
        console.error('API ERROR:', err);
        this.loading.set(false);
      }
    });
  }

  // ================= FILTER =================
  onTypeChange(event: any) {
    this.selectedType.set(+event.target.value);

    // reset cache when type changes
    this.loadedExamIds.clear();
    this.loadedSubjectIds.clear();

    this.fetchCourses();
  }

  // ================= EDIT =================
  editCourse(course: Course) {

  const exam = this.exams.find(e => e.id === course.examId);

  this.selectedCourse = {
    ...course,
    examName: exam?.name || 'N/A',
    subjectName: course.subjectId
      ? this.subjectMap[course.subjectId] || 'N/A'
      : 'N/A',
    teacherName: course.teacherId
      ? this.teacherMap[course.teacherId] || 'N/A'
      : 'N/A'
  };

  this.showEditDialog = true;
}

  closeEdit() {
    this.showEditDialog = false;
  }

  refreshAfterUpdate() {
    this.fetchCourses();
  }

  // ================= CREATE =================
  toggleCreateDropdown() {
    this.showCreateDropdown = !this.showCreateDropdown;
  }

  selectCreateOption(type: string) {
    this.showCreateDropdown = false;
    const target = type === 'combo' ? 'combo' : 'create';
    this.router.navigate(['/admin/courses', target]);
  }

  // ================= PUBLISH =================
  togglePublish(course: Course) {
    const updated = { ...course, isActive: !course.isActive };

    this.courseService.updateCourse(updated).subscribe({
      next: () => {
        this.courses.update(list =>
          list.map(c =>
            c.id === course.id ? { ...c, isActive: !c.isActive } : c
          )
        );
      },
      error: err => console.error('Publish toggle failed', err)
    });
  }

  trackByCourseId(index: number, course: Course) {
    return course.id;
  }

  // ================= OUTSIDE CLICK =================
  @HostListener('document:click', ['$event'])
  handleOutsideClick(event: MouseEvent) {
    if (
      this.dropdownContainer &&
      !this.dropdownContainer.nativeElement.contains(event.target)
    ) {
      this.showCreateDropdown = false;
    }
  }
}