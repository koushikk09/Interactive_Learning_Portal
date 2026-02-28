import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ScheduledTestsComponent } from './scheduled-tests.component';

describe('ScheduledTestsComponent', () => {
  let component: ScheduledTestsComponent;
  let fixture: ComponentFixture<ScheduledTestsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ScheduledTestsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ScheduledTestsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
