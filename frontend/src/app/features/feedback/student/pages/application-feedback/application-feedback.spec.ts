import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ApplicationFeedback } from './application-feedback';

describe('ApplicationFeedback', () => {
  let component: ApplicationFeedback;
  let fixture: ComponentFixture<ApplicationFeedback>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ApplicationFeedback]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ApplicationFeedback);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
