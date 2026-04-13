import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Topic } from '../../../models/models/topic';
import { TopicService } from '../../../services/topic-service';
import { Location } from '@angular/common';

@Component({
  standalone: true,
  selector: 'app-topics',
  imports: [CommonModule],
  templateUrl: './topics.html'
})
export class TopicsComponent implements OnInit {

  topics: Topic[] = [];
  loading = true;

  constructor(
    private route: ActivatedRoute,
    private topicService: TopicService,
    private router: Router,
    private location: Location
  ) {}

  ngOnInit(): void {
    const subjectIdParam = this.route.snapshot.paramMap.get('subjectId');

    if (!subjectIdParam) {
      console.error('Subject ID missing in route');
      this.loading = false;
      return;
    }

    const subjectId = Number(subjectIdParam);

    this.topicService.getTopicsBySubject(subjectId).subscribe({
      next: (res: Topic[]) => {
        this.topics = res ?? [];
        this.loading = false;
      },
      error: (err) => {
        console.error('Error fetching topics', err);
        this.loading = false;
      }
    });
  }

  // NAVIGATION
  open(topic: Topic): void {
this.router.navigate(['/student/my-courses/courses/topics', topic.id, 'chapters']);  }

  //  PERFORMANCE
  trackById(index: number, item: Topic): number {
    return item.id;
  }
  goBack(): void {
    this.location.back();
    // Alternative using router:
    // this.router.navigate(['/student/my-courses/courses']); 
    // or for relative navigation:
    // this.router.navigate( --- IGNORE ---
    //   ['..'], --- IGNORE ---
    //   { relativeTo: this.route } --- IGNORE ---
}
}