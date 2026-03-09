import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PlatformActivityTrend } from './platform-activity-trend';

describe('PlatformActivityTrend', () => {
  let component: PlatformActivityTrend;
  let fixture: ComponentFixture<PlatformActivityTrend>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PlatformActivityTrend]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PlatformActivityTrend);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
