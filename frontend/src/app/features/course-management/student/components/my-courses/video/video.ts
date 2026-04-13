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
  templateUrl: './video.html'
})
export class VideoPlayerComponent implements OnInit {

  videos: Video[] = [];
  selectedVideo?: Video;

  loading = true;
  activeTab: 'bookmarks' | 'notes' | 'resources' = 'resources';

  constructor(
    private route: ActivatedRoute,
    private videoService: VideoService,
    private location: Location
  ) {}

  ngOnInit(): void {
    const chapterIdParam = this.route.snapshot.paramMap.get('chapterId');

    if (!chapterIdParam) {
      console.error('Chapter ID missing');
      this.loading = false;
      return;
    }

    const chapterId = Number(chapterIdParam);

    this.videoService.getVideosByChapter(chapterId).subscribe({
      next: (res: Video[]) => {
        this.videos = (res ?? []).sort(
          (a, b) => a.displayOrder - b.displayOrder
        );
        this.selectedVideo = this.videos[0];
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching videos', err);
        this.loading = false;
      }
    });
  }

  // ✅ SELECT VIDEO
  selectVideo(video: Video): void {
    this.selectedVideo = video;
  }

  // ✅ DOWNLOAD RESOURCE
  download(url?: string): void {
    if (!url) return;
    window.open(url, '_blank');
  }

  // ✅ NOTES (ROUTE LATER)
  openNotes(): void {
    // TODO: route to notes dialog/page
    console.log('Open notes');
  }

  // ✅ BOOKMARK (API LATER)
  bookmark(): void {
    // TODO: integrate bookmark API
    console.log('Bookmarked video', this.selectedVideo?.id);
  }

  // ✅ TAB SWITCH
  setTab(tab: 'bookmarks' | 'notes' | 'resources'): void {
    this.activeTab = tab;
  }

  trackById(index: number, item: Video): number {
    return item.id;
  }

  goBack(): void {
    this.location.back();
  }
}