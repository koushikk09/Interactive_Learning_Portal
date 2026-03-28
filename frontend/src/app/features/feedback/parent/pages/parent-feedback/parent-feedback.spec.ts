import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ParentFeedbackComponent } from './parent-feedback';

describe('ParentFeedbackComponent', () => {
  let component: ParentFeedbackComponent;
  let fixture: ComponentFixture<ParentFeedbackComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ParentFeedbackComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ParentFeedbackComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
