import {
  Component,
  OnInit,
  signal,
  ElementRef,
  ViewChild,
  HostListener
} from '@angular/core';

import { CommonModule } from '@angular/common';
import { AdminCourseService } from '../../services/admin-course-service';
import { Course } from '../../models/admin-course';
import { CreateCourseComponent } from '../create-course/create-course';
import { ComboCourseListComponent } from '../combo-course-list/combo-course-list';

@Component({
  selector: 'app-admin-course-list',
  standalone: true,
  imports: [CommonModule, CreateCourseComponent, ComboCourseListComponent],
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
  showComboPage = false;

  // ✅ ADD THIS (for outside click)
  @ViewChild('dropdownContainer') dropdownContainer!: ElementRef;

  constructor(private courseService: AdminCourseService) { }

  ngOnInit() {
    this.fetchCourses();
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

        // ✅ Collect unique exam IDs (including 0)
        const examIds = [...new Set(
          formatted
            .map(c => c.examId)
            .filter(id => id !== null && id !== undefined)
        )];

        console.log('Exam IDs:', examIds);

        // ✅ Fetch subjects per exam
        examIds.forEach((examId: number) => {
          this.courseService.getSubjectsByExam(examId).subscribe({
            next: (subjects: any[]) => {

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

  // ================= FILTER =================
  onTypeChange(event: any) {
    this.selectedType.set(+event.target.value);
    this.fetchCourses();
  }

  // ================= ACTION =================
  editCourse(course: Course) {
    alert('Edit: ' + course.title);
  }

  // ================= DROPDOWN =================
  toggleCreateDropdown() {
    this.showCreateDropdown = !this.showCreateDropdown;
  }

  selectCreateOption(type: string) {
    this.showCreateDropdown = false;

    if (type === 'combo') {
      this.showComboPage = true;   // ✅ open combo page
    } else {
      this.showCreateDialog = true;
    }
  }

  closeDialog() {
    this.showCreateDialog = false;
    this.fetchCourses();
  }

  closeCombo() {
    this.showComboPage = false;
  }

  trackByCourseId(index: number, course: Course): number {
    return course.id;
  }

  // ✅ MAIN FIX: CLOSE DROPDOWN ON OUTSIDE CLICK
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