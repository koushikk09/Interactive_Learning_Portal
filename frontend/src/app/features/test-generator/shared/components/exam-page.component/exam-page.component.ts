import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { ActivatedRoute } from '@angular/router';

interface OptionItem {
  label: string;
  text: string;
  state?: 'neutral' | 'correct' | 'wrong' | 'selected';
}

interface QuestionItem {
  title: string;
  prompt: string;
  options: OptionItem[];
}

@Component({
  selector: 'app-exam-page',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './exam-page.component.html',
})
export class ExamPageComponent {
  private readonly route = inject(ActivatedRoute);

  readonly examType = this.route.snapshot.paramMap.get('examType') || 'exam';

  readonly question: QuestionItem = {
    title: 'Which quantities are measured in Joules?',
    prompt: 'Select one or more answers.',
    options: [
      { label: 'A', text: 'Work', state: 'neutral' },
      { label: 'B', text: 'Energy', state: 'selected' },
      { label: 'C', text: 'Power', state: 'wrong' },
      { label: 'D', text: 'Heat', state: 'neutral' },
    ],
  };

  readonly palette = Array.from({ length: 10 }, (_, index) => index + 1);

  getOptionClass(option: OptionItem): string {
    const base =
      'flex items-center gap-4 w-full rounded-2xl border px-4 py-4 text-left transition-colors';

    switch (option.state) {
      case 'correct':
        return `${base} border-emerald-500 bg-emerald-50 text-emerald-700`;
      case 'wrong':
        return `${base} border-rose-500 bg-rose-50 text-rose-700`;
      case 'selected':
        return `${base} border-blue-500 bg-blue-50 text-blue-700`;
      default:
        return `${base} border-slate-200 bg-white text-slate-700 hover:bg-slate-50`;
    }
  }
}
