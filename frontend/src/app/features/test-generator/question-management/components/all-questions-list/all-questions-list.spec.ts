import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AllQuestionsList } from './all-questions-list';

describe('AllQuestionsList', () => {
  let component: AllQuestionsList;
  let fixture: ComponentFixture<AllQuestionsList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AllQuestionsList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(AllQuestionsList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
