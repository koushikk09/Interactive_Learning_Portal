import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Topic } from '../../models/topic.model';
import { CourseService } from '../../services/instructor-course.service';
import { TopicService } from '../../services/instructor-topic.service';
import { TopicDialogComponent } from '../instructor-topic-dialog/instructor-topic-dialog';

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

  examName = signal<string>('...');
  subjectName = signal<string>('...');

  constructor(
    private service: TopicService,
    private route: ActivatedRoute,
    private router: Router,
    private courseService: CourseService
  ) {}

  ngOnInit(): void {
    this.subjectId = Number(this.route.snapshot.paramMap.get('subjectId'));
    this.load();
    this.loadBreadcrumb();
  }

  load(): void {
    this.service.getTopics(this.subjectId).subscribe(res => this.topics.set(res));
  }

  loadBreadcrumb(): void {
    const examId = Number(sessionStorage.getItem('examId'));

    if (!examId) {
      return;
    }

    this.courseService.getExamById(examId).subscribe(exam => {
      this.examName.set(exam.name);
    });

    this.courseService.getSubjectsByExam(examId).subscribe(subjects => {
      const subject = subjects.find(s => s.id === this.subjectId);
      this.subjectName.set(subject?.name || '...');
    });
  }

  openAdd(): void {
    this.selectedTopic.set(null);
    this.showDialog.set(true);
  }

  openEdit(topic: Topic): void {
    this.selectedTopic.set({ ...topic });
    this.showDialog.set(true);
  }

  save(topic: Topic): void {
    if (this.selectedTopic()) {
      this.service.updateTopic(this.selectedTopic()!.id, topic).subscribe(() => this.load());
    } else {
      this.service.createTopic(topic).subscribe(() => this.load());
    }

    this.showDialog.set(false);
  }

  delete(id: number): void {
    if (!confirm('Delete topic?')) {
      return;
    }

    this.service.deleteTopic(id).subscribe(() => this.load());
  }

  open(topic: Topic): void {
    this.router.navigate(['chapters', topic.id], {
      relativeTo: this.route
    });
  }

  goBack(): void {
    this.router.navigate(['/instructor/courses']);
  }
}
