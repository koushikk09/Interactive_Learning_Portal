import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DifficultyBreakdown } from './difficulty-breakdown';

describe('DifficultyBreakdown', () => {
  let component: DifficultyBreakdown;
  let fixture: ComponentFixture<DifficultyBreakdown>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DifficultyBreakdown]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DifficultyBreakdown);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
