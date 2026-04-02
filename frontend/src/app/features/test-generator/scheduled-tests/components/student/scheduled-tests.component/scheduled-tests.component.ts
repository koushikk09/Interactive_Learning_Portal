import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ExamsService } from '../../../services/exams.service';
import { StudentSmeTestSummary, formatDateTime, friendlyStatus } from '../../../models/sme-test.models';

@Component({
  selector: 'app-scheduled-tests',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './scheduled-tests.component.html',
})
export class ScheduledTestsComponent implements OnInit {
  exams: StudentSmeTestSummary[] = [];

  constructor(private readonly examsService: ExamsService) {}

  ngOnInit(): void {
    this.loadExams();
  }

  loadExams(): void {
    this.examsService.getStudentExams().subscribe(exams => {
      this.exams = exams;
    });
  }

  formatDateTime = formatDateTime;
  friendlyStatus = friendlyStatus;

  getJoinLink(test: StudentSmeTestSummary): Array<string | number> {
    return ['/exam/scheduled-tests/instructions', test.testId];
  }
}
