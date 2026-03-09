import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-verify-success',
  templateUrl: './verify-success.component.html'
})
export class VerifySuccessComponent implements OnInit {

  message = '';

  constructor(private route: ActivatedRoute) {}

  ngOnInit() {

    const status = this.route.snapshot.queryParamMap.get('status');

    if (status === 'WAITING_ADMIN_APPROVAL') {
      this.message = '✅ Email verified. Waiting for admin approval.';
    }
    else if (status === 'REGISTERED') {
      this.message = '✅ Registration completed successfully.';
    }
    else {
      this.message = '❌ Invalid verification link.';
    }

  }
}