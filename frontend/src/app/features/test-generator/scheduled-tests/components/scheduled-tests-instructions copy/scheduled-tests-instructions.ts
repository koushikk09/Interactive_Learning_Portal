import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';

@Component({
  selector: 'app-scheduled-tests-instructions',
  imports: [ReactiveFormsModule],
  templateUrl: './scheduled-tests-instructions.html',
  styleUrl: './scheduled-tests-instructions.css',
})
export class ScheduledTestsInstructions {
   form: FormGroup;

  constructor(
    private fb: FormBuilder,
    private router: Router
  ) {
    this.form = this.fb.group({
      accepted: [false, Validators.requiredTrue]
    });
  }

  startExam() {
  if (this.form.valid) {
    const examType = 'eamcet'; // This can be dynamic based on your requirements
    this.router.navigate([
      '/student/test-generator/exam',
      examType
    ]);
  }
}

  goBack() {
    this.router.navigate(['/test-generator/scheduled-tests']);
  }
}
