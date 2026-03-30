import {   Component,   OnInit,  signal,  ElementRef,  ViewChild,  HostListener } from '@angular/core';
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

  courseTypes = [
    { id: 1, name: 'Video Lectures' },
    { id: 2, name: 'Worksheets' },
    { id: 3, name: 'Test Series' },
    { id: 4, name: 'Combo Plans' }
  ];

  showCreateDropdown = false;
  showCreateDialog = false;
  showComboPage = false;
  showEditDialog = false;

  selectedCourse!: Course;

  @ViewChild('dropdownContainer') dropdownContainer!: ElementRef;

  constructor(private courseService: AdminCourseService) {}

  ngOnInit() {
    this.fetchCourses();

    this.courseService.getExams().subscribe((res: any[]) => {
      this.exams = res;
    });

    this.courseService.getTeachers().subscribe((res: any[]) => {
      this.teachers = res;
    });
  }

  // ================= FETCH COURSES =================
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
            error: (err) => console.error('Subject API error:', err)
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

  // ================= FILTER =================
  onTypeChange(event: any) {
    this.selectedType.set(+event.target.value);
    this.fetchCourses();
  }

  // ================= EDIT =================
  editCourse(course: Course) {
    const exam = this.exams.find(e => e.id === course.examId);

    this.courseService.getSubjectsByExam(course.examId)
      .subscribe((subjects: any[]) => {

        const subject = subjects.find(s => s.id === course.subjectId);
        const teacher = this.teachers.find(t => t.id === course.teacherId);

        this.selectedCourse = {
          ...course,
          examName: exam?.name || 'N/A',
          subjectName: subject?.name || 'N/A',
          teacherName: teacher?.fullName || 'N/A'
        };

        this.showEditDialog = true;
      });
  }

  closeEdit() {
    this.showEditDialog = false;
  }

  refreshAfterUpdate() {
    this.fetchCourses();
  }

  // ================= CREATE / COMBO =================
  toggleCreateDropdown() {
    this.showCreateDropdown = !this.showCreateDropdown;
  }

  // ✅ FIXED METHOD
  selectCreateOption(type: string) {
    this.showCreateDropdown = false;

    // 🔥 Reset everything first
    this.showCreateDialog = false;
    this.showComboPage = false;

    if (type === 'combo') {
      this.showComboPage = true;
    } else {
      this.showCreateDialog = true;
    }
  }

  closeDialog() {
    this.showCreateDialog = false;
    this.showComboPage = false;

    setTimeout(() => {
      this.fetchCourses();
    }, 2000);
  }

  closeCombo() {
    this.showComboPage = false;

    setTimeout(() => {
      this.fetchCourses();
    }, 2000);
  }

  // ================= TRACK =================
  trackByCourseId(index: number, course: Course): number {
    return course.id;
  }

  togglePublish(course: Course) {
  const updatedCourse = {
    ...course,
    isActive: !course.isActive
  };

  this.courseService.updateCourse(updatedCourse).subscribe({
    next: () => {
      // ✅ Optimistic UI update (no reload needed)
      this.courses.update(list =>
        list.map(c =>
          c.id === course.id ? { ...c, isActive: !c.isActive } : c
        )
      );
    },
    error: (err) => {
      console.error('Publish toggle failed', err);
    }
  });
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