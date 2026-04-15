import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Location } from '@angular/common';
import { ChapterService } from '../../../services/chapter-service';
import { Chapter } from '../../../models/models/chapter';

@Component({
  standalone: true,
  selector: 'app-chapters',
  imports: [CommonModule],
  templateUrl: './chapters.html'
})
export class ChaptersComponent implements OnInit {

  chapters: Chapter[] = [];
  loading = true;

  constructor(
    private chapterService: ChapterService,
    private route: ActivatedRoute,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    const topicIdParam = this.route.snapshot.paramMap.get('topicId');

    if (!topicIdParam) {
      console.error('Topic ID missing in route');
      this.loading = false;
      return;
    }

    const topicId = Number(topicIdParam);

    this.chapterService.getChaptersByTopic(topicId).subscribe({
      next: (res: Chapter[]) => {
        this.chapters = (res ?? []).sort(
          (a, b) => a.displayOrder - b.displayOrder
        );
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching chapters', err);
        this.loading = false;
      }
    });
  }

  //  NAVIGATION
  open(chapter: Chapter): void {
    this.router.navigate(['/student/my-courses/courses/chapters', chapter.id, 'videos']);
  }

  //  PERFORMANCE
  trackById(index: number, item: Chapter): number {
    return item.id;
  }
  goBack(): void {
    this.location.back();
  }
}