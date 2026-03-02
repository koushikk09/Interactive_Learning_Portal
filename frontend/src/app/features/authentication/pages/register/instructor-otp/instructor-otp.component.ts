import { Component, ViewChildren, QueryList, ElementRef, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-instructor-otp',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './instructor-otp.component.html',
  styleUrls: ['./instructor-otp.component.css']
})
export class InstructorOtpComponent implements AfterViewInit {

  otpValues: string[] = ['', '', '', '', '', ''];
  verified = false;
  showToast = false;
  toastSuccess = false;

  @ViewChildren('otpInput') inputs!: QueryList<ElementRef>;

  constructor(private router: Router) {}

  ngAfterViewInit() {
    // Auto focus first box on load
    setTimeout(() => {
      this.getInput(0).focus();
    }, 100);
  }

  getInput(index: number): HTMLInputElement {
    return this.inputs.toArray()[index].nativeElement;
  }

  onKeyDown(event: KeyboardEvent, index: number) {
    const key = event.key;

    // Allow tab, arrows
    if (['Tab', 'ArrowLeft', 'ArrowRight'].includes(key)) return;

    // Handle backspace
    if (key === 'Backspace') {
      event.preventDefault();
      if (this.otpValues[index] !== '') {
        // Clear current box
        this.otpValues[index] = '';
        this.getInput(index).value = '';
      } else if (index > 0) {
        // Move to previous and clear it
        this.otpValues[index - 1] = '';
        this.getInput(index - 1).value = '';
        this.getInput(index - 1).focus();
      }
      return;
    }

    // Handle left arrow
    if (key === 'ArrowLeft') {
      if (index > 0) this.getInput(index - 1).focus();
      return;
    }

    // Handle right arrow
    if (key === 'ArrowRight') {
      if (index < 5) this.getInput(index + 1).focus();
      return;
    }

    // Only allow digits
    if (!/^[0-9]$/.test(key)) {
      event.preventDefault();
      return;
    }

    // Set value
    event.preventDefault();
    this.otpValues[index] = key;
    this.getInput(index).value = key;

    // Move to next
    if (index < 5) {
      this.getInput(index + 1).focus();
    }
  }

  onPaste(event: ClipboardEvent) {
    event.preventDefault();
    const paste = event.clipboardData?.getData('text') || '';
    const digits = paste.replace(/\D/g, '').slice(0, 6);
    digits.split('').forEach((d, i) => {
      if (i < 6) {
        this.otpValues[i] = d;
        this.getInput(i).value = d;
      }
    });
    // Focus the next empty or last box
    const nextEmpty = this.otpValues.findIndex(v => v === '');
    if (nextEmpty !== -1) {
      this.getInput(nextEmpty).focus();
    } else {
      this.getInput(5).focus();
    }
  }

  verifyOtp() {
    const otp = this.otpValues.join('');
    if (otp.length < 6 || this.otpValues.some(d => d === '')) {
      this.triggerToast(false);
      return;
    }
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
    this.otpValues = ['', '', '', '', '', ''];
    this.inputs.forEach(i => {
      i.nativeElement.value = '';
    });
    this.getInput(0).focus();
  }

  goBack() { this.router.navigate(['/register/instructor']); }
}
