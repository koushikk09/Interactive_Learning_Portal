import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Topic } from '../../../models/models/topic';
import { TopicService } from '../../../services/topic-service';

@Component({
  standalone: true,
  imports: [CommonModule],
  templateUrl: './topics.html'
})
export class TopicsComponent implements OnInit {
  topics: Topic[] = [];

  constructor(
    private route: ActivatedRoute,
    private service: TopicService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const subjectId = Number(this.route.snapshot.paramMap.get('subjectId'));
    this.service.getTopicsBySubject(subjectId).subscribe((res: Topic[]) => {
      this.topics = res;
    });
  }

  open(topic: Topic): void {
    this.router.navigate(['/student/chapters', topic.id]);
  }
}
