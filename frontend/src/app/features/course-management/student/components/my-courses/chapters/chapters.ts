import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { ChapterService } from '../../../services/chapter-service';
import { Chapter } from '../../../models/models/chapter';
import { CommonModule } from '@angular/common';

@Component({
  standalone: true,
  imports: [CommonModule],
  templateUrl: './chapters.html'
})
export class ChaptersComponent implements OnInit {
  chapters: Chapter[] = [];

  constructor(
    private route: ActivatedRoute,
    private service: ChapterService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const topicId = Number(this.route.snapshot.paramMap.get('topicId'));
    this.service.getChaptersByTopic(topicId).subscribe((res: Chapter[]) => {
      this.chapters = res;
    });
  }

  open(c: Chapter): void {
    this.router.navigate(['/student/video', c.id]);
  }
}
