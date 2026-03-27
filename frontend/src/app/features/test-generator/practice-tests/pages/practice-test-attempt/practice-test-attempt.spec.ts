import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PracticeTestAttempt } from './practice-test-attempt';

describe('PracticeTestAttempt', () => {
  let component: PracticeTestAttempt;
  let fixture: ComponentFixture<PracticeTestAttempt>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PracticeTestAttempt]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PracticeTestAttempt);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
