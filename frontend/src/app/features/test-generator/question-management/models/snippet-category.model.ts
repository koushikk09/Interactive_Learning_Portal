import { MathSnippet } from './math-snippet.model';

export interface SnippetCategory {
  category: string;
  snippets: MathSnippet[];
}