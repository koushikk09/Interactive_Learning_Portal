import { TestBed } from '@angular/core/testing';

import { MathSymbols } from './math.symbols';

describe('MathSymbols', () => {
  let service: MathSymbols;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MathSymbols);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
