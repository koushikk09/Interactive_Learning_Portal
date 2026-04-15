import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Chapter } from '../../models/chapter.model';
import { Video } from '../../models/video.model';
import { ChapterService } from '../../services/instructor-chapter.service';
import { CourseService } from '../../services/instructor-course.service';
import { TopicService } from '../../services/instructor-topic.service';
import { VideoService } from '../../services/instructor-video.service';
import { ChapterDialogComponent } from '../instructor-chapter-dialog/instructor-chapter-dialog';

@Component({
  standalone: true,
  imports: [CommonModule, ChapterDialogComponent],
  templateUrl: './instructor-chapters.html'
})
export class ChaptersComponent implements OnInit {
  subjectId!: number;
  topicId!: number;

  examName = signal<string>('...');
  subjectName = signal<string>('...');
  topicName = signal<string>('...');

  chapters = signal<Chapter[]>([]);
  selectedChapter = signal<Chapter | null>(null);
  showDialog = signal(false);

  existingVideo: Video[] = [];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private chapterService: ChapterService,
    private videoService: VideoService,
    private topicService: TopicService,
    private courseService: CourseService
  ) {}

  ngOnInit(): void {
    this.subjectId = Number(this.route.snapshot.parent?.paramMap.get('subjectId'));
    this.topicId = Number(this.route.snapshot.paramMap.get('topicId'));

    this.load();
    this.loadBreadcrumb();
  }

  load(): void {
    this.chapterService.getChapters(this.topicId).subscribe(res => {
      this.chapters.set(res);
    });
  }

  loadBreadcrumb(): void {
    this.topicService.getTopicById(this.topicId).subscribe(topic => {
      this.topicName.set(topic.name);

      const subjectId = topic.subjectId;
      const examId = Number(sessionStorage.getItem('examId'));

      if (!examId) {
        return;
      }

      this.courseService.getExamById(examId).subscribe(exam => {
        this.examName.set(exam.name);
      });

      this.courseService.getSubjectsByExam(examId).subscribe(subjects => {
        const subject = subjects.find(s => s.id === subjectId);
        this.subjectName.set(subject?.name || '...');
      });
    });
  }

  openAdd(): void {
    this.selectedChapter.set(null);
    this.existingVideo = [];
    this.showDialog.set(true);
  }

  openEdit(chapter: Chapter): void {
    this.selectedChapter.set({ ...chapter });

    this.videoService.getByChapter(chapter.id).subscribe(videos => {
      this.existingVideo = videos || [];

      setTimeout(() => {
        this.showDialog.set(true);
      });
    });
  }

  save(data: any): void {
    const videos = data.videos || [];

    if (this.selectedChapter()) {
      const id = this.selectedChapter()!.id;

      this.chapterService.updateChapter(id, data.chapter).subscribe(() => {
        this.videoService.getByChapter(id).subscribe(oldVideos => {
          oldVideos.forEach(v => {
            this.videoService.deleteVideo(v.id!).subscribe();
          });

          videos.forEach((video: any) => {
            if (video.videoUrl || video.studyMaterialUrl) {
              this.videoService.addVideo({
                title: data.chapter.name,
                videoUrl: video.videoUrl,
                studymaterialUrl: video.studyMaterialUrl,
                chapterId: id
              }).subscribe();
            }
          });

          this.load();
        });
      });
    } else {
      this.chapterService.createChapter(data.chapter).subscribe((res: any) => {
        videos.forEach((video: any) => {
          if (video.videoUrl || video.studyMaterialUrl) {
            this.videoService.addVideo({
              title: data.chapter.name,
              videoUrl: video.videoUrl,
              studymaterialUrl: video.studyMaterialUrl,
              chapterId: res.id
            }).subscribe();
          }
        });

        this.load();
      });
    }

    this.showDialog.set(false);
  }

  delete(id: number): void {
    if (!confirm('Delete this chapter?')) {
      return;
    }

    this.chapterService.deleteChapter(id).subscribe(() => this.load());
  }

  goBack(): void {
    this.router.navigate(['/instructor/courses/topics', this.subjectId]);
  }
}
