import {
  Component,
  Input,
  OnChanges,
  ElementRef
} from '@angular/core';

import renderMathInElement from 'katex/contrib/auto-render';

@Component({
  selector: 'app-latex',
  standalone: true,
  template: `<div class="latex-content"></div>`
})
export class LatexComponent implements OnChanges {

  @Input() content: string = '';

  constructor(private el: ElementRef) {}

  ngOnChanges() {
    const element = this.el.nativeElement.querySelector('.latex-content');
    const renderedContent = this.prepareLatexContent(this.content || '');

    // Put raw text
    element.innerHTML = renderedContent;

    // Convert $...$ into symbols
    renderMathInElement(element, {
      delimiters: [
        { left: '$', right: '$', display: false },
        { left: '\\(', right: '\\)', display: false }
      ],
      throwOnError: false
    });
  }

  private prepareLatexContent(content: string): string {
    if (!content) {
      return '';
    }

    if (content.includes('$') || content.includes('\\(') || content.includes('\\[')) {
      return content;
    }

    return content.replace(
      /(^|[^$\\])((?:\\[a-zA-Z]+(?:\{[^{}]*\}){0,2})|(?:[A-Za-z0-9]+(?:\s*)\^[A-Za-z0-9]+)|(?:[A-Za-z0-9]+(?:\s*)_[A-Za-z0-9]+))/g,
      (_match, prefix: string, fragment: string) => `${prefix}$${fragment.trim()}$`
    );
  }
}
