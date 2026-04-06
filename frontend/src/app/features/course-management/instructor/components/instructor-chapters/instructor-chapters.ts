import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { ChapterService } from '../../services/instructor-chapter.service';
import { VideoService } from '../../services/instructor-video.service';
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

  chapters = signal<Chapter[]>([]);
  selectedChapter = signal<Chapter | null>(null);

  showDialog = signal(false);

  // store video per selected chapter
  existingVideo: Video | null = null;

  constructor(
    private route: ActivatedRoute,
    private chapterService: ChapterService,
    private videoService: VideoService
  ) {}

  ngOnInit() {
    this.topicId = Number(this.route.snapshot.paramMap.get('topicId'));
    this.load();
  }

  // 🔹 Load chapters
  load() {
    this.chapterService.getChapters(this.topicId).subscribe(res => {
      this.chapters.set(res);
    });
  }

  // 🔹 Open Add
  openAdd() {
    this.selectedChapter.set(null);
    this.existingVideo = null;
    this.showDialog.set(true);
  }

  // 🔹 Open Edit
  openEdit(chapter: Chapter) {
    this.selectedChapter.set({ ...chapter });

    // fetch existing video
    this.videoService.getByChapter(chapter.id).subscribe(videos => {
      this.existingVideo = videos.length ? videos[0] : null;
      this.showDialog.set(true);
    });
  }

  // 🔹 Save (Add / Edit)
  save(data: any) {

    // 👉 EDIT
    if (this.selectedChapter()) {

      const id = this.selectedChapter()!.id;

      this.chapterService.updateChapter(id, data.chapter).subscribe(() => {

        // delete old video if exists
        this.videoService.getByChapter(id).subscribe(videos => {
          videos.forEach(v => {
            this.videoService.deleteVideo(v.id!).subscribe();
          });

          // add new video if provided
          if (data.video.videoUrl || data.video.studymaterialUrl) {
            this.videoService.addVideo({
              ...data.video,
              chapterId: id
            }).subscribe();
          }

          this.load();
        });

      });

    } 
    // 👉 ADD
    else {

      this.chapterService.createChapter(data.chapter).subscribe((res: any) => {

        if (data.video.videoUrl || data.video.studymaterialUrl) {
          this.videoService.addVideo({
            ...data.video,
            chapterId: res.id
          }).subscribe();
        }

        this.load();
      });
    }

    this.showDialog.set(false);
  }

  // 🔹 Delete
  delete(id: number) {
    if (!confirm('Delete this chapter?')) return;

    this.chapterService.deleteChapter(id).subscribe(() => {
      this.load();
    });
  }
}