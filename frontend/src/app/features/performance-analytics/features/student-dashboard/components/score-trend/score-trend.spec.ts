import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ScoreTrend } from './score-trend';

describe('ScoreTrend', () => {
  let component: ScoreTrend;
  let fixture: ComponentFixture<ScoreTrend>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ScoreTrend]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ScoreTrend);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
