import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-email-verified',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './email-verified.component.html',
  styleUrls: ['./email-verified.component.css']
})
export class EmailVerifiedComponent implements OnInit {

  animated = false;
  email = '';

  constructor(private router: Router, private route: ActivatedRoute) {}

  ngOnInit() {
    // Get email from query param e.g. /verify-email?email=user@gmail.com
    this.route.queryParams.subscribe(params => {
      this.email = params['email'] || 'your email';
    });

    // Trigger card animation
    setTimeout(() => { this.animated = true; }, 100);
  }

  goToLogin() { this.router.navigate(['/login']); }
  goToHome()  { this.router.navigate(['/home']); }
}








