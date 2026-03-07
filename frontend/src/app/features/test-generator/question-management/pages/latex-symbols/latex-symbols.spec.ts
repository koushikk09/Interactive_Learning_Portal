import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LatexSymbols } from './latex-symbols';

describe('LatexSymbols', () => {
  let component: LatexSymbols;
  let fixture: ComponentFixture<LatexSymbols>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LatexSymbols]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LatexSymbols);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
