import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CourseFeedback } from './course-feedback';

describe('CourseFeedback', () => {
  let component: CourseFeedback;
  let fixture: ComponentFixture<CourseFeedback>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CourseFeedback]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CourseFeedback);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
