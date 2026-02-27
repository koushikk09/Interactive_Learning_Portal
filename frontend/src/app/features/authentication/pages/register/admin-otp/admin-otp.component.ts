import { Component, ViewChildren, QueryList, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-otp',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-otp.component.html',
  styleUrls: ['./admin-otp.component.css']
})
export class AdminOtpComponent {

  otpArray: string[] = ['', '', '', '', '', ''];
  verified = false;

  @ViewChildren('otpInput') inputs!: QueryList<ElementRef>;

  constructor(private router: Router) {}

  onKeyUp(event: any, index: number) {
    const input = event.target;
    const value = input.value.replace(/[^0-9]/g, '');

    input.value = value;
    this.otpArray[index] = value;

    if (value && index < 5) {
      this.inputs.toArray()[index + 1].nativeElement.focus();
    }

    if (event.key === 'Backspace' && index > 0) {
      this.inputs.toArray()[index - 1].nativeElement.focus();
    }
  }

  verifyOtp() {
    const otp = this.otpArray.join('');
    if (otp.length === 6) {
      this.verified = true;
    }
  }

  resendOtp() {
    this.verified = false;
    this.otpArray = ['', '', '', '', '', ''];

    this.inputs.forEach(input => input.nativeElement.value = '');
    this.inputs.first.nativeElement.focus();
  }

  goBack() {
    this.router.navigate(['/register/admin']);
  }
}
