import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomTestsAttempt } from './custom-tests-attempt';

describe('CustomTestsAttempt', () => {
  let component: CustomTestsAttempt;
  let fixture: ComponentFixture<CustomTestsAttempt>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CustomTestsAttempt]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CustomTestsAttempt);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
