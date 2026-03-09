import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ChapterAnalysis } from './chapter-analysis';

describe('ChapterAnalysis', () => {
  let component: ChapterAnalysis;
  let fixture: ComponentFixture<ChapterAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ChapterAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ChapterAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
