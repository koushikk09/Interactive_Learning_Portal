import { Component, ViewChildren, QueryList, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-instructor-otp',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './instructor-otp.component.html',
  styleUrls: ['./instructor-otp.component.css']
})
export class InstructorOtpComponent {

  otpArray: string[] = ['', '', '', '', '', ''];
  verified = false;
  showToast = false;
  toastSuccess = false;

  @ViewChildren('otpInput') inputs!: QueryList<ElementRef>;

  constructor(private router: Router) {}

  onKeyDown(event: KeyboardEvent, index: number) {
    const inputsArr = this.inputs.toArray();
    const current = inputsArr[index].nativeElement;

    if (event.key === 'Backspace') {
      event.preventDefault();
      current.value = '';
      this.otpArray[index] = '';
      if (index > 0) inputsArr[index - 1].nativeElement.focus();
      return;
    }

    if (/^[0-9]$/.test(event.key)) {
      event.preventDefault();
      current.value = event.key;
      this.otpArray[index] = event.key;
      if (index < 5) inputsArr[index + 1].nativeElement.focus();
      return;
    }

    if (!['Tab','ArrowLeft','ArrowRight'].includes(event.key)) {
      event.preventDefault();
    }
  }

  verifyOtp() {
    const otp = this.otpArray.join('');
    if (otp.length < 6 || this.otpArray.some(d => d === '')) {
      this.triggerToast(false);
      return;
    }
    // Simulate: any 6-digit OTP passes (connect to backend later)
    this.verified = true;
    this.triggerToast(true);
  }

  triggerToast(success: boolean) {
    this.toastSuccess = success;
    this.showToast = true;
    setTimeout(() => { this.showToast = false; }, 3000);
  }

  resendOtp() {
    this.verified = false;
    this.otpArray = ['', '', '', '', '', ''];
    this.inputs.forEach(i => i.nativeElement.value = '');
    this.inputs.first.nativeElement.focus();
  }

  goBack() { this.router.navigate(['/register/instructor']); }
}
