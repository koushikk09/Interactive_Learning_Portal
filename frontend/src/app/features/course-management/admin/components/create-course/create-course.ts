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
    examName: '',
    courseTypeId: '',
    price: '',
    validityDays: '',
    subject: { name: '', displayOrder: '' },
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
      displayOrder: '',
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
      displayOrder: '',
      videoUrl: '',
      studyMaterialUrl: ''
    });
  }

  deleteTopic(topic: any) {
    const confirmDelete = confirm('Delete this topic?');
    if (!confirmDelete) return;

    const index = this.data.topics.indexOf(topic);
    if (index > -1) {
      this.data.topics.splice(index, 1);
    }
  }

  deleteChapter(topic: any, index: number) {
    const confirmDelete = confirm('Delete this chapter?');
    if (!confirmDelete) return;

    topic.chapters.splice(index, 1);
  }

  // ------------------ NAVIGATION ------------------


  goBack() {
    if (this.step > 1) {
      this.step--;
    } else {
      // optional: close dialog if already on first step
      this.close.emit();
    }
  }


  next() {

  // STEP 1
  if (this.step === 1) {
    if (!this.data.title?.trim()) return alert('Enter Course Name');
    if (!this.data.description?.trim()) return alert('Enter Description');
    if (!this.data.examId) return alert('Select Exam');
    if (!this.data.courseTypeId) return alert('Select Course Type');
  }

  // STEP 2 (NON VIDEO)
  if (this.step === 2 && this.data.courseTypeId != 1) {

    const price = Number(this.data.price);
    const days = Number(this.data.validityDays);

    if (isNaN(price) || price < 0) {
      return alert('Price must be 0 or greater');
    }

    if (isNaN(days) || days < 1) {
      return alert('Validity must be at least 1 day');
    }
  }

  // STEP 2 (VIDEO)
  if (this.step === 2 && this.data.courseTypeId == 1) {
    if (!this.data.subject.name?.trim()) {
      return alert('Enter Subject Name');
    }
  }

  // STEP 3 (TOPICS + CHAPTERS)
  if (this.step === 3 && this.data.courseTypeId == 1) {

    if (!this.data.topics || this.data.topics.length === 0) {
      return alert('Add at least one topic');
    }

    for (let topic of this.data.topics) {

      if (!topic.name?.trim()) {
        return alert('Topic name required');
      }

      if (!topic.chapters || topic.chapters.length === 0) {
        return alert(`Topic "${topic.name || 'New Topic'}" must have at least one chapter`);
      }

      for (let ch of topic.chapters) {
        if (!ch.name?.trim()) return alert('Chapter name required');
        if (!ch.videoUrl?.trim()) return alert('Video URL required');
      }
    }
  }

  this.step++;
}

  cancel() {
    this.close.emit();
  }

  // ------------------ FINAL CREATE ------------------
  async createCourse() {

  // ✅ FINAL VALIDATION FIRST
  const price = Number(this.data.price);
  const days = Number(this.data.validityDays);

  if (isNaN(price) || price < 0) {
    return alert('Invalid price');
  }

  if (isNaN(days) || days < 1) {
    return alert('Invalid validity days');
  }

  try {

    let subjectId = null;

    if (this.data.courseTypeId == 1) {

      const subject: any = await this.service.createSubject(
        this.data.examId,
        this.data.subject
      ).toPromise();

      subjectId = subject.id;

      for (let topic of this.data.topics) {

        const t: any = await this.service.createTopic({
          name: topic.name,
          displayOrder: topic.displayOrder,
          subjectId
        }).toPromise();

        for (let ch of topic.chapters) {

          const c: any = await this.service.createChapter({
            name: ch.name,
            displayOrder: ch.displayOrder,
            topicId: t.id
          }).toPromise();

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

    await this.service.createCourse({
      title: this.data.title,
      description: this.data.description,
      thumbnailUrl: this.data.thumbnailUrl,
      price,
      validityDays: days,
      examId: this.data.examId,
      subjectId,
      courseTypeId: Number(this.data.courseTypeId)
    }).toPromise();

    alert('Course Created Successfully ✅');
    this.close.emit();

  } catch (e) {
    console.error(e);
    alert('Error creating course ❌');
  }
}
}