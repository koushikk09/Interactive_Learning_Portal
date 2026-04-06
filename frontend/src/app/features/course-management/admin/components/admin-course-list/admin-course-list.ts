import { Component, OnInit, signal, ElementRef, ViewChild, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminCourseService } from '../../services/admin-course-service';
import { Course } from '../../models/admin-course';
import { CreateCourseComponent } from '../create-course/create-course';
import { ComboCourseListComponent } from '../combo-course-list/combo-course-list';
import { EditCourseComponent } from '../edit-course/edit-course';

@Component({
  selector: 'app-admin-course-list',
  standalone: true,
  imports: [
    CommonModule,
    CreateCourseComponent,
    ComboCourseListComponent,
    EditCourseComponent
  ],
  templateUrl: './admin-course-list.html'
})
export class AdminCourseListComponent implements OnInit {

  courses = signal<Course[]>([]);
  loading = signal(false);
  selectedType = signal<number>(1);

  exams: any[] = [];
  teachers: any[] = [];
  subjectMap: { [key: number]: string } = {};

  showCreateDropdown = false;
  showCreateDialog = false;
  showComboPage = false;
  showEditDialog = false;

  selectedCourse!: Course;

  @ViewChild('dropdownContainer') dropdownContainer!: ElementRef;

  courseTypes = [
    { id: 1, name: 'Video Lectures' },
    { id: 2, name: 'Worksheets' },
    { id: 3, name: 'Test Series' },
    { id: 4, name: 'Combo Plans' }
  ];

  constructor(private courseService: AdminCourseService) {}

  ngOnInit() {
    this.fetchCourses();

    // preload data (important for fast UI)
    this.courseService.getExams().subscribe(res => this.exams = res);
    this.courseService.getTeachers().subscribe(res => this.teachers = res);
  }

  // FETCH COURSES
  fetchCourses() {
    const type = this.selectedType();
    this.loading.set(true);
    this.courses.set([]);
    this.subjectMap = {};

    this.courseService.getCoursesByType(type).subscribe({
      next: (res: any[]) => {
        const formatted = res.map(c => ({
          ...c,
          isActive: c.isActive == 1 || c.isActive === true
        }));

        this.courses.set(formatted);

        const examIds = [
          ...new Set(
            formatted
              .map(c => c.examId)
              .filter(id => id !== null && id !== undefined)
          )
        ];

        examIds.forEach((examId: number) => {
          this.courseService.getSubjectsByExam(examId).subscribe({
            next: (subjects: any[]) => {
              subjects.forEach(s => {
                this.subjectMap[s.id] = s.name;
              });
            },
            error: err => console.error('Subject API error:', err)
          });
        });

        this.loading.set(false);
      },
      error: err => {
        console.error('API ERROR:', err);
        this.loading.set(false);
      }
    });
  }

  // FILTER
  onTypeChange(event: any) {
    this.selectedType.set(+event.target.value);
    this.fetchCourses();
  }

  // EDIT
  editCourse(course: Course) {
    this.selectedCourse = {
      ...course,
      examName: 'Loading...',
      subjectName: 'Loading...',
      teacherName: 'Loading...'
    };

    this.showEditDialog = true;

    const exam = this.exams.find(e => e.id === course.examId);

    this.courseService.getSubjectsByExam(course.examId).subscribe({
      next: (subjects: any[]) => {
        const subject = subjects.find(s => s.id === course.subjectId);
        const teacher = this.teachers.find(t => t.id === course.teacherId);

        this.selectedCourse = {
          ...course,
          examName: exam?.name || 'N/A',
          subjectName: subject?.name || 'N/A',
          teacherName: teacher?.fullName || 'N/A'
        };
      },
      error: () => {
        this.selectedCourse = {
          ...course,
          examName: exam?.name || 'N/A',
          subjectName: 'Error',
          teacherName: 'Error'
        };
      }
    });
  }

  closeEdit() {
    this.showEditDialog = false;
  }

  refreshAfterUpdate() {
    this.fetchCourses();
  }

  // CREATE
  toggleCreateDropdown() {
    this.showCreateDropdown = !this.showCreateDropdown;
  }

  selectCreateOption(type: string) {
    this.showCreateDropdown = false;

    if (type === 'combo') {
      this.showComboPage = true;
    } else {
      this.showCreateDialog = true; // instant open
    }
  }

  closeDialog() {
    this.showCreateDialog = false;
    this.showComboPage = false;
    this.fetchCourses(); // no delay
  }

  closeCombo() {
    this.showComboPage = false;
    this.fetchCourses();
  }

  // PUBLISH TOGGLE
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

  // OUTSIDE CLICK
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