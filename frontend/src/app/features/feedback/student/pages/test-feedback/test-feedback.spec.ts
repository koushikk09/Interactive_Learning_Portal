import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TestFeedback } from './test-feedback';

describe('TestFeedback', () => {
  let component: TestFeedback;
  let fixture: ComponentFixture<TestFeedback>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestFeedback]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TestFeedback);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
