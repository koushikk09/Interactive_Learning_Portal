import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { Location } from '@angular/common';
import { Video } from '../../../models/models/video';
import { VideoService } from '../../../services/video-service';

@Component({
  standalone: true,
  selector: 'app-video-player',
  imports: [CommonModule],
  templateUrl: './video.html',
  styleUrl: './video.css'
})
export class VideoPlayerComponent implements OnInit {
  lectureTitle = '';
  loadingTitle = true;
  activeTab: 'notes' | 'resourses' = 'notes';

  constructor(
    private route: ActivatedRoute,
    private videoService: VideoService,
    private location: Location
  ) {}

  ngOnInit(): void {
    const chapterIdParam = this.route.snapshot.paramMap.get('chapterId');

    if (!chapterIdParam) {
      console.error('Chapter ID missing');
      this.loadingTitle = false;
      this.lectureTitle = 'Video Lecture';
      return;
    }

    const chapterId = Number(chapterIdParam);

    this.videoService.getVideosByChapter(chapterId).subscribe({
      next: (res: Video[]) => {
        const videos = (res ?? []).sort((a, b) => a.displayOrder - b.displayOrder);
        this.lectureTitle = videos[0]?.title ?? 'Video Lecture';
        this.loadingTitle = false;
      },
      error: (err) => {
        console.error('Error fetching lecture title', err);
        this.lectureTitle = 'Video Lecture';
        this.loadingTitle = false;
      }
    });
  }

  bookmark(): void {
    // Placeholder until bookmark API integration is added.
    console.log('Bookmarked lecture');
  }

  setTab(tab: 'notes' | 'resourses'): void {
    this.activeTab = tab;
  }

  goBack(): void {
    this.location.back();
  }
}
