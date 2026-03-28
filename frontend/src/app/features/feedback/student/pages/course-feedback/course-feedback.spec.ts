import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CourseFeedbackComponent } from './course-feedback';

describe('CourseFeedbackComponent', () => {
  let component: CourseFeedbackComponent;
  let fixture: ComponentFixture<CourseFeedbackComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CourseFeedbackComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CourseFeedbackComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
