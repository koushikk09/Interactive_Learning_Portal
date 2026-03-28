import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApplicationFeedbackComponent } from './application-feedback';

describe('ApplicationFeedbackComponent', () => {
  let component: ApplicationFeedbackComponent;
  let fixture: ComponentFixture<ApplicationFeedbackComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApplicationFeedbackComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ApplicationFeedbackComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
