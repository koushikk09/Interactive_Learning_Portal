import { Component, OnInit } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ExamsService } from '../../../services/exams.service';
import { JsonPipe } from '@angular/common';

@Component({
  selector: 'app-scheduled-tests',
  standalone: true,
  imports: [RouterLink, JsonPipe],
  templateUrl: './scheduled-tests.component.html',
  
})
export class ScheduledTestsComponent implements OnInit {
    exams: any[] = [];

    constructor(private examsService: ExamsService) { }

    ngOnInit(): void {
      this.loadExams();
    }
    loadExams() {
       this.examsService.getStudentExams().subscribe(exams => {
        this.exams = exams;
        console.log(this.exams);
       });
    }
}
