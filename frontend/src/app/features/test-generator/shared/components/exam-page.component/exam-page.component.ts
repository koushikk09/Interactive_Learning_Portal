import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-exam-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './exam-page.component.html'
})
export class ExamPageComponent {

  private route = inject(ActivatedRoute);

  examType = this.route.snapshot.paramMap.get('examType');

}