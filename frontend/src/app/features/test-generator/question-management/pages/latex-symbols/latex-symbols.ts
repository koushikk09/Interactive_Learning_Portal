import { Component, signal, ViewChild, ElementRef } from '@angular/core';
import { SnippetCategory } from '../../models/snippet-category.model';
import { MathSnippets } from '../../services/math-snippets';
import katex from 'katex';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';

@Component({
  selector: 'app-latex-symbols',
  templateUrl: './latex-symbols.html',
  styleUrl: './latex-symbols.css'
})
export class LatexSymbols {

  categories = signal<SnippetCategory[]>([]);
  latexContent = signal('');

  @ViewChild('editor') editor!: ElementRef<HTMLTextAreaElement>;

  constructor(
    private snippetService: MathSnippets,
    private sanitizer: DomSanitizer
  ) {}

  ngOnInit() {
    this.loadSnippets();
  }

  loadSnippets() {
    this.snippetService.getAllSnippets().subscribe({
      next: (data) => this.categories.set(data),
      error: (err) => console.error(err)
    });
  }

  renderMath(latex: string): SafeHtml {

    let cleaned = latex
      .replace(/\$\d+/g, 'x')
      .replace(/\s+/g, ' ')
      .trim();

    const html = katex.renderToString(cleaned, {
      throwOnError: false
    });

    return this.sanitizer.bypassSecurityTrustHtml(html);
  }

  insertSnippet(snippet: string) {

    const textarea = this.editor.nativeElement;

    const start = textarea.selectionStart;
    const end = textarea.selectionEnd;

    const current = this.latexContent();

    const cleaned = snippet.replace(/\$\d+/g, '');

    const updated =
      current.substring(0, start) +
      cleaned +
      current.substring(end);

    this.latexContent.set(updated);

    setTimeout(() => {
      textarea.focus();
      textarea.selectionStart = textarea.selectionEnd = start + cleaned.length;
    });
  }

}