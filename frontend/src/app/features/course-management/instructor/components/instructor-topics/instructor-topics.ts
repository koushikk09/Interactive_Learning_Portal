import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { TopicService } from '../../services/instructor-topic.service';
import { Topic } from '../../models/topic.model';
import { TopicDialogComponent } from '../instructor-topic-dialog/instructor-topic-dialog';
import { CommonModule } from '@angular/common';
import { CourseService } from '../../services/instructor-course.service';

@Component({
  standalone: true,
  imports: [CommonModule, TopicDialogComponent],
  templateUrl: './instructor-topics.html'
})
export class TopicsComponent implements OnInit {

  topics = signal<Topic[]>([]);
  subjectId!: number;

  showDialog = signal(false);
  selectedTopic = signal<Topic | null>(null);

  // ✅ Breadcrumb
  examName = signal<string>('...');
  subjectName = signal<string>('...');

  constructor(
    private service: TopicService,
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CourseService
  ) {}

  ngOnInit() {
    this.subjectId = Number(this.route.snapshot.paramMap.get('subjectId'));
    this.load();
    this.loadBreadcrumb(); // ✅ added
  }

  load() {
    this.service.getTopics(this.subjectId).subscribe(res => this.topics.set(res));
  }

  // ✅ Breadcrumb logic
  loadBreadcrumb() {

    const examId = Number(sessionStorage.getItem('examId')); // ⚠️ fallback

    if (!examId) return;

    // 🔹 Exam name
    this.courseService.getExamById(examId).subscribe(exam => {
      this.examName.set(exam.name);
    });

    // 🔹 Subject name
    this.courseService.getSubjectsByExam(examId).subscribe(subjects => {
      const subject = subjects.find(s => s.id === this.subjectId);
      this.subjectName.set(subject?.name || '...');
    });
  }

  openAdd() {
    this.selectedTopic.set(null);
    this.showDialog.set(true);
  }

  openEdit(t: Topic) {
    this.selectedTopic.set({ ...t });
    this.showDialog.set(true);
  }

  save(topic: Topic) {
    if (this.selectedTopic()) {
      this.service.updateTopic(this.selectedTopic()!.id, topic).subscribe(() => this.load());
    } else {
      this.service.createTopic(topic).subscribe(() => this.load());
    }
    this.showDialog.set(false);
  }

  delete(id: number) {
    if (!confirm('Delete topic?')) return;
    this.service.deleteTopic(id).subscribe(() => this.load());
  }

  open(t: Topic) {
    this.router.navigate(['/instructor/courses/chapters', t.id]);
  }

  // 🔙 Back to Courses
  goBack() {
    this.router.navigate(['/instructor/courses']);
  }
}