import { Component } from '@angular/core';
import { Doubt } from '../../models/doubt';
import { Observable } from 'rxjs';
import { ResponseModel } from '../../models/response';
import { ActivatedRoute } from '@angular/router';
import { TeacherDoubt as TeacherDoubtService } from '../../services/teacher-doubt';
import { AsyncPipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-teacher-doubt-detail',
  imports: [CommonModule,AsyncPipe,FormsModule],
  templateUrl: './teacher-doubt-detail.html',
  styleUrl: './teacher-doubt-detail.css',
})
export class TeacherDoubtDetail {

  //  doubtId: number;
  doubt$!: Observable<Doubt>;
  responses$!: Observable<ResponseModel[]>;

  responseText = '';
  // teacherId = 1; // TEMP until auth added

  // constructor(
  //   private route: ActivatedRoute,
  //   private doubtService: TeacherDoubtService
  // ) {
  //   this.doubtId = Number(this.route.snapshot.paramMap.get('id'));
  //   this.doubt$ = this.doubtService.getDoubtById(this.doubtId);
  //   this.responses$ = this.doubtService.getResponsesByDoubt(this.doubtId);
  // }
teacherId!: number;
doubtId!: number;

constructor(
  private route: ActivatedRoute,
  private doubtService: TeacherDoubtService
) {

  this.teacherId =
    Number(this.route.snapshot.paramMap.get('teacherId'));

  this.doubtId =
    Number(this.route.snapshot.paramMap.get('doubtId'));

  this.doubt$ =
    this.doubtService.getDoubtById(this.doubtId);

  this.responses$ =
    this.doubtService.getResponsesByDoubt(this.doubtId);
}
  submitResponse() {
    if (!this.responseText.trim()) return;

    this.doubtService
      .createResponse(this.doubtId, this.teacherId, this.responseText)
      .subscribe(() => {
        this.responseText = '';
        this.responses$ =
          this.doubtService.getResponsesByDoubt(this.doubtId);
      });
  }
}
