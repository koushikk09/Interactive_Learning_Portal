import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SelectExam } from './select-exam';

describe('SelectExam', () => {
  let component: SelectExam;
  let fixture: ComponentFixture<SelectExam>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SelectExam]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SelectExam);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
