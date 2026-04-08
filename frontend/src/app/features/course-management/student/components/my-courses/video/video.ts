import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

import { Video } from '../../../models/models/video';
import { VideoService } from '../../../services/video-service';

@Component({
  standalone: true,
  imports: [CommonModule],
  templateUrl: './video.html'
})
export class VideoPlayerComponent implements OnInit {
  video?: Video;

  constructor(
    private route: ActivatedRoute,
    private service: VideoService
  ) {}

  ngOnInit(): void {
    const chapterId = Number(this.route.snapshot.paramMap.get('chapterId'));
    this.service.getVideosByChapter(chapterId).subscribe((res: Video[]) => {
      this.video = res[0];
    });
  }

  download(url: string): void {
    window.open(url, '_blank');
  }

  openNotes(): void {
    // TODO: open notes dialog / route
  }

  bookmark(): void {
    // TODO: integrate bookmark API
  }
}
