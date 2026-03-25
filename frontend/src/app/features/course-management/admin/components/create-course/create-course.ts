import { Component, EventEmitter, Output, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CourseService } from '../../services/create-course';

@Component({
  selector: 'app-create-course',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './create-course.html'
})
export class CreateCourseComponent implements OnInit {

  @Output() close = new EventEmitter<void>();

  step = 1;

  exams: any[] = [];
  filteredExams: any[] = [];
  teachers: any[] = [];
  filteredTeachers: any[] = [];

  searchExam = '';
  searchTeacher = '';
  showExamDropdown = false;

  data: any = {
    title: '',
    description: '',
    thumbnailUrl: '',
    examId: null,
    courseTypeId: '',
    price: '',
    validityDays: '',
    subject: { name: '', description: '', iconUrl: '', displayOrder: 1 },
    topics: [],
    teachers: []
  };

  constructor(private service: CourseService) { }

  ngOnInit() {
    this.service.getExams().subscribe(res => {
      this.exams = res;
      this.filteredExams = res;
    });

    this.service.getTeachers().subscribe(res => {
      this.teachers = res;
      this.filteredTeachers = res;
    });
  }

  // ------------------ SEARCH ------------------
  filterExams() {
    this.filteredExams = this.exams.filter(e =>
      e.name.toLowerCase().includes(this.searchExam.toLowerCase())
    );
  }

  selectExam(e: any) {
    this.data.examId = e.id;
    this.searchExam = e.name;
    this.filteredExams = [];
  }

  filterTeachers() {
    this.filteredTeachers = this.teachers.filter(t =>
      t.fullName.toLowerCase().includes(this.searchTeacher.toLowerCase())
    );
  }

  addTeacher(t: any) {
    if (!this.data.teachers.includes(t)) {
      this.data.teachers.push(t);
    }
  }

  // ------------------ DYNAMIC ------------------
  addTopic() {
    this.data.topics.forEach((t: any) => t.expanded = false);

    this.data.topics.push({
      name: '',
      displayOrder: 1,
      chapters: [],
      expanded: true
    });
  }

  toggleTopic(topic: any) {
    topic.expanded = !topic.expanded;
  }

  addChapter(topic: any) {
    topic.chapters.push({
      name: '',
      displayOrder: 1,
      videoUrl: '',
      studyMaterialUrl: ''
    });
  }

  deleteTopic(topic: any) {
    const index = this.data.topics.indexOf(topic);
    if (index > -1) this.data.topics.splice(index, 1);
  }

  deleteChapter(topic: any, index: number) {
    topic.chapters.splice(index, 1);
  }

  // ------------------ NAVIGATION ------------------
  goBack() { if (this.step > 1) this.step--; else this.close.emit(); }
  next() { this.step++; }
  cancel() { this.close.emit(); }

  // ------------------ FINAL CREATE ------------------
  async createCourse() {

    // ------------------ VALIDATIONS ------------------
    if (!this.data.title?.trim()) return alert('Enter Course Name');
    if (!this.data.description?.trim()) return alert('Enter Description');
    if (!this.data.examId) return alert('Select Exam');
    if (!this.data.courseTypeId) return alert('Select Course Type');
    if (!this.data.teachers?.length) return alert('Select at least one teacher');

    const price = Number(this.data.price);
    const days = Number(this.data.validityDays);

    if (isNaN(price) || price < 0) return alert('Invalid price');
    if (isNaN(days) || days < 1) return alert('Invalid validity days');

    if (this.data.courseTypeId == 1) {
      if (!this.data.subject.name?.trim()) return alert('Enter Subject Name');
      if (!this.data.subject.description?.trim()) this.data.subject.description = 'Default description';
      if (!this.data.subject.iconUrl?.trim()) this.data.subject.iconUrl = 'default-icon.png';
    }

    try {
      let subjectId: number | null = null;

      // ---------- CREATE SUBJECT ----------
      if (this.data.courseTypeId == 1) {
        const subjectPayload = {
          name: this.data.subject.name,
          description: this.data.subject.description,
          iconUrl: this.data.subject.iconUrl,
          examId: this.data.examId
        };
        const subject: any = await this.service.createSubject(this.data.examId, subjectPayload).toPromise();
        subjectId = subject.id;

        // ---------- CREATE TOPICS, CHAPTERS, VIDEOS ----------
        for (let topic of this.data.topics) {
          const t: any = await this.service.createTopic({
            name: topic.name,
            displayOrder: Number(topic.displayOrder),
            subjectId
          }).toPromise();

          for (let ch of topic.chapters) {
            const c: any = await this.service.createChapter({
              name: ch.name,
              displayOrder: Number(ch.displayOrder),
              topicId: t.id
            }).toPromise();

            await this.service.createVideo({
              title: ch.name,
              videoUrl: ch.videoUrl,
              studymaterialUrl: ch.studyMaterialUrl, // correct field name
              displayOrder: Number(ch.displayOrder),
              chapterId: c.id
            }).toPromise();
          }
        }
      }

      // ---------- CREATE COURSE ----------
      const coursePayload = {
        title: this.data.title,
        description: this.data.description,
        thumbnailUrl: this.data.thumbnailUrl,
        price,
        validityDays: days,
        examId: this.data.examId,
        subjectId,
        courseTypeId: Number(this.data.courseTypeId),
        teacherId: this.data.teachers[0].id
      };

      console.log('Course Payload:', coursePayload);

      await this.service.createCourse(coursePayload).toPromise();

      alert('Course Created Successfully ✅');
      this.close.emit();

    } catch (e: any) {
      console.error('FULL ERROR:', e);
      if (e.status === 403) alert('Access Denied (403) - Check Token / Role or payload fields');
      else if (e.status === 401) alert('Unauthorized (401) - Please login again');
      else alert('Error creating course ❌');
    }
  }
}