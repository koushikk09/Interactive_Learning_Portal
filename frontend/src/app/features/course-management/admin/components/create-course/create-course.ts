import { Component, EventEmitter, Output, OnInit } from '@angular/core';
import { CourseService } from '../../services/create-course';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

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

  data: any = {
    title: '',
    description: '',
    thumbnailUrl: '',
    examId: null,
    examName: '',
    courseTypeId: '',
    price: '',
    validityDays: '',
    subject: { name: '', displayOrder: '' },
    topics: [],
    teachers: []
  };

  constructor(private service: CourseService) {}

  ngOnInit() {
    this.loadExams();
    this.loadTeachers();
  }

  loadExams() {
    this.service.getExams().subscribe(res => {
      this.exams = res;
      this.filteredExams = res;
    });
  }

  loadTeachers() {
    this.service.getTeachers().subscribe(res => {
      this.teachers = res;
      this.filteredTeachers = res;
    });
  }

  filterExams() {
    this.filteredExams = this.exams.filter(e =>
      e.name.toLowerCase().includes(this.searchExam.toLowerCase())
    );
  }

  selectExam(exam: any) {
    this.data.examId = exam.id;
    this.data.examName = exam.name;
    this.filteredExams = [];
  }

  filterTeachers() {
    this.filteredTeachers = this.teachers.filter(t =>
      t.fullName.toLowerCase().includes(this.searchTeacher.toLowerCase())
    );
  }

  addTeacher(t: any) {
    this.data.teachers.push(t);
  }

  addTopic() {
    this.data.topics.push({
      name: '',
      displayOrder: '',
      chapters: []
    });
  }

  addChapter(topic: any) {
    topic.chapters.push({
      name: '',
      displayOrder: '',
      videoUrl: '',
      studyMaterialUrl: ''
    });
  }

  next() {
    this.step++;
  }

  cancel() {
    this.close.emit();
  }

  async createCourse() {
    try {
      let subjectId = null;

      // SUBJECT
      if (this.data.courseTypeId == 1) {
        const subject: any = await this.service.createSubject(
          this.data.examId,
          this.data.subject
        ).toPromise();

        subjectId = subject.id;

        // TOPICS
        for (let topic of this.data.topics) {
          const t: any = await this.service.createTopic({
            name: topic.name,
            displayOrder: topic.displayOrder,
            subjectId
          }).toPromise();

          // CHAPTERS
          for (let ch of topic.chapters) {
            const c: any = await this.service.createChapter({
              name: ch.name,
              displayOrder: ch.displayOrder,
              topicId: t.id
            }).toPromise();

            // VIDEO
            await this.service.createVideo({
              title: ch.name,
              videoUrl: ch.videoUrl,
              studyMaterialUrl: ch.studyMaterialUrl,
              displayOrder: ch.displayOrder,
              chapterId: c.id
            }).toPromise();
          }
        }
      }

      // COURSE
      await this.service.createCourse({
        title: this.data.title,
        description: this.data.description,
        thumbnailUrl: this.data.thumbnailUrl,
        price: Number(this.data.price),
        validityDays: Number(this.data.validityDays),
        examId: this.data.examId,
        subjectId,
        courseTypeId: Number(this.data.courseTypeId)
      }).toPromise();

      alert('Course Created Successfully ✅');
      this.close.emit();

    } catch (err) {
      console.error(err);
      alert('Error ❌');
    }
  }
}