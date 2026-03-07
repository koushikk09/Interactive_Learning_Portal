import { TestBed } from '@angular/core/testing';

import { MathSnippets } from './math-snippets';

describe('MathSnippets', () => {
  let service: MathSnippets;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MathSnippets);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
