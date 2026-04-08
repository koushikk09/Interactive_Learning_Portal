import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';

import { ChapterService } from '../../services/instructor-chapter.service';
import { VideoService } from '../../services/instructor-video.service';
import { TopicService } from '../../services/instructor-topic.service';
import { CourseService } from '../../services/instructor-course.service';

import { Chapter } from '../../models/chapter.model';
import { Video } from '../../models/video.model';
import { ChapterDialogComponent } from '../instructor-chapter-dialog/instructor-chapter-dialog';

@Component({
  standalone: true,
  imports: [CommonModule, ChapterDialogComponent],
  templateUrl: './instructor-chapters.html'
})
export class ChaptersComponent implements OnInit {

  topicId!: number;

  // ✅ Breadcrumb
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
    private courseService: CourseService   // ✅ ONLY THIS
  ) {}

  ngOnInit() {
    this.topicId = Number(this.route.snapshot.paramMap.get('topicId'));

    this.load();
    this.loadBreadcrumb();
  }

  load() {
    this.chapterService.getChapters(this.topicId).subscribe(res => {
      this.chapters.set(res);
    });
  }

  // ✅ Breadcrumb using CourseService APIs
  loadBreadcrumb() {
    this.topicService.getTopicById(this.topicId).subscribe(topic => {

      this.topicName.set(topic.name);

      const subjectId = topic.subjectId;

      // ⚠️ Assuming examId stored earlier (same as Topics page)
      const examId = Number(sessionStorage.getItem('examId'));
      if (!examId) return;

      // 🔹 Get Exam Name
      this.courseService.getExamById(examId).subscribe(exam => {
        this.examName.set(exam.name);
      });

      // 🔹 Get Subject Name
      this.courseService.getSubjectsByExam(examId).subscribe(subjects => {
        const subject = subjects.find(s => s.id === subjectId);
        this.subjectName.set(subject?.name || '...');
      });

    });
  }

  openAdd() {
    this.selectedChapter.set(null);
    this.existingVideo = [];
    this.showDialog.set(true);
  }

  openEdit(chapter: Chapter) {
    this.selectedChapter.set({ ...chapter });

    this.videoService.getByChapter(chapter.id).subscribe(videos => {
      this.existingVideo = videos || [];

      setTimeout(() => {
        this.showDialog.set(true);
      });
    });
  }

  save(data: any) {

    const videos = data.videos || [];

    if (this.selectedChapter()) {

      const id = this.selectedChapter()!.id;

      this.chapterService.updateChapter(id, data.chapter).subscribe(() => {

        this.videoService.getByChapter(id).subscribe(oldVideos => {

          oldVideos.forEach(v => {
            this.videoService.deleteVideo(v.id!).subscribe();
          });

          videos.forEach((v: any) => {
            if (v.videoUrl || v.studyMaterialUrl) {
              this.videoService.addVideo({
                title: data.chapter.name,
                videoUrl: v.videoUrl,
                studymaterialUrl: v.studyMaterialUrl,
                chapterId: id
              }).subscribe();
            }
          });

          this.load();
        });

      });

    } else {

      this.chapterService.createChapter(data.chapter).subscribe((res: any) => {

        videos.forEach((v: any) => {
          if (v.videoUrl || v.studyMaterialUrl) {
            this.videoService.addVideo({
              title: data.chapter.name,
              videoUrl: v.videoUrl,
              studymaterialUrl: v.studyMaterialUrl,
              chapterId: res.id
            }).subscribe();
          }
        });

        this.load();
      });
    }

    this.showDialog.set(false);
  }

  delete(id: number) {
    if (!confirm('Delete this chapter?')) return;

    this.chapterService.deleteChapter(id).subscribe(() => this.load());
  }

  goBack() {
    this.router.navigate(['/instructor/courses/topics', this.topicId]);
  }
}