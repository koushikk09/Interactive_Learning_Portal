import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PerformanceBadge } from './performance-badge';

describe('PerformanceBadge', () => {
  let component: PerformanceBadge;
  let fixture: ComponentFixture<PerformanceBadge>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PerformanceBadge]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PerformanceBadge);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
