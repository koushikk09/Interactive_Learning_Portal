import { CommonModule, Location } from '@angular/common';
import { Component, OnInit, ViewChild, ElementRef } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { VideoService } from '../../../services/video-service';
import { Video } from '../../../models/models/video';

@Component({
  standalone: true,
  selector: 'app-video-player',
  imports: [CommonModule],
  templateUrl: './video.html'
})
export class VideoPlayerComponent implements OnInit {

  @ViewChild('videoPlayer') videoRef!: ElementRef<HTMLVideoElement>;

  lectureTitle = '';
  loadingTitle = true;
  activeTab: 'notes' | 'resourse' = 'resourse';

 
  videoUrl: string = '';
  videos: Video[] = [];

  isPlaying = false;
  duration = 0;
  currentTime = 0;
  volume = 1;

  constructor(
    private route: ActivatedRoute,
    private videoService: VideoService,
    private location: Location
  ) {}

  ngOnInit(): void {
    const chapterIdParam = this.route.snapshot.paramMap.get('chapterId');

    if (!chapterIdParam) {
      this.lectureTitle = 'Video Lecture';
      this.loadingTitle = false;
      return;
    }

    const chapterId = Number(chapterIdParam);

    this.videoService.getVideosByChapter(chapterId).subscribe({
      next: (videos) => {

        if (!videos || videos.length === 0) {
          this.lectureTitle = 'No Videos Available';
          this.loadingTitle = false;
          return;
        }

        this.videos = [...videos].sort(
          (a, b) => a.displayOrder - b.displayOrder
        );

       
        this.loadVideo(this.videos[0]);

        this.loadingTitle = false;
      },
      error: (err) => {
        console.error('Error fetching videos', err);
        this.lectureTitle = 'Video Lecture';
        this.loadingTitle = false;
      }
    });
  }


  loadVideo(video: Video) {
    this.videoUrl = video.videoUrl;
    this.lectureTitle = video.title;

    // reset state
    this.currentTime = 0;
    this.isPlaying = false;

    setTimeout(() => {
      if (this.videoRef) {
        this.videoRef.nativeElement.load();
      }
    });
  }

  
  togglePlay() {
    const video = this.videoRef?.nativeElement;
    if (!video) return;

    if (video.paused) {
      video.play();
      this.isPlaying = true;
    } else {
      video.pause();
      this.isPlaying = false;
    }
  }

  setDuration() {
    if (!this.videoRef) return;
    this.duration = this.videoRef.nativeElement.duration;
  }

 
  updateProgress() {
    if (!this.videoRef) return;
    this.currentTime = this.videoRef.nativeElement.currentTime;
  }


  seekVideo(event: any) {
    if (!this.videoRef) return;
    this.videoRef.nativeElement.currentTime = event.target.value;
  }

  changeVolume(event: any) {
    if (!this.videoRef) return;
    this.volume = event.target.value;
    this.videoRef.nativeElement.volume = this.volume;
  }

  toggleFullscreen() {
    const video = this.videoRef?.nativeElement;
    if (!video) return;

    if (!document.fullscreenElement) {
      video.requestFullscreen();
    } else {
      document.exitFullscreen();
    }
  }

 
  formatTime(time: number): string {
    const min = Math.floor(time / 60);
    const sec = Math.floor(time % 60);
    return `${min}:${sec < 10 ? '0' : ''}${sec}`;
  }

  bookmark(): void {
    console.log('Bookmarked lecture');
  }

  setTab(tab: 'notes' | 'resourse'): void {
    this.activeTab = tab;
  }

  goBack(): void {
    this.location.back();
  }
}