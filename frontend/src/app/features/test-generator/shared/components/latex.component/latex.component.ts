import {
  Component,
  Input,
  OnChanges,
  ElementRef
} from '@angular/core';

import renderMathInElement from 'katex/contrib/auto-render';

@Component({
  selector: 'app-latex',
  template: `<div class="latex-content"></div>`
})
export class LatexComponent implements OnChanges {

  @Input() content: string = '';

  constructor(private el: ElementRef) {}

  ngOnChanges() {
    const element = this.el.nativeElement.querySelector('.latex-content');

    // Put raw text
    element.innerHTML = this.content || '';

    // Convert $...$ into symbols
    renderMathInElement(element, {
      delimiters: [
        { left: '$', right: '$', display: false },
        { left: '\\(', right: '\\)', display: false }
      ],
      throwOnError: false
    });
  }
}