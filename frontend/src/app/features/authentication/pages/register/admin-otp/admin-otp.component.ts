import { Component, ViewChildren, QueryList, ElementRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-otp',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-otp.component.html',
  styleUrls: ['./admin-otp.component.css']
})
export class AdminOtpComponent implements AfterViewInit {

  otpValues: string[] = ['', '', '', '', '', ''];
  verified = false;
  showToast = false;
  toastSuccess = false;

  @ViewChildren('otpInput') inputs!: QueryList<ElementRef>;

  constructor(private router: Router) {}

  ngAfterViewInit() {
    setTimeout(() => this.getInput(0).focus(), 100);
  }

  getInput(i: number): HTMLInputElement {
    return this.inputs.toArray()[i].nativeElement;
  }

  onInput(event: any, index: number) {
    const val = event.target.value.replace(/[^0-9]/g, '');
    if (!val) {
      event.target.value = '';
      this.otpValues[index] = '';
      return;
    }
    // Take only last digit typed
    const digit = val[val.length - 1];
    event.target.value = digit;
    this.otpValues[index] = digit;
    // Move to next box
    if (index < 5) {
      this.getInput(index + 1).focus();
    }
  }

  onKeyDown(event: KeyboardEvent, index: number) {
    if (event.key === 'Backspace') {
      event.preventDefault();
      if (this.otpValues[index] !== '') {
        this.otpValues[index] = '';
        this.getInput(index).value = '';
      } else if (index > 0) {
        this.otpValues[index - 1] = '';
        this.getInput(index - 1).value = '';
        this.getInput(index - 1).focus();
      }
    }
  }

  verifyOtp() {
    const otp = this.otpValues.join('');
    if (otp.length === 6 && !this.otpValues.includes('')) {
      this.verified = true;
      this.triggerToast(true);
    } else {
      this.triggerToast(false);
    }
  }

  triggerToast(success: boolean) {
    this.toastSuccess = success;
    this.showToast = true;
    setTimeout(() => this.showToast = false, 3000);
  }

  resendOtp() {
    this.verified = false;
    this.otpValues = ['', '', '', '', '', ''];
    this.inputs.forEach(i => i.nativeElement.value = '');
    this.getInput(0).focus();
  }

  goBack() { this.router.navigate(['/register/admin']); }


  onPaste(event: ClipboardEvent) {
  event.preventDefault();
  const digits = event.clipboardData?.getData('text').replace(/\D/g,'').slice(0,6) || '';
  digits.split('').forEach((d, i) => {
    this.otpValues[i] = d;
    this.getInput(i).value = d;
  });
  const next = digits.length < 6 ? digits.length : 5;
  this.getInput(next).focus();
}
}


