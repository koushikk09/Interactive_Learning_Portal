import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TestFeedbackComponent } from './test-feedback';

describe('TestFeedbackComponent', () => {
  let component: TestFeedbackComponent;
  let fixture: ComponentFixture<TestFeedbackComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestFeedbackComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TestFeedbackComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
