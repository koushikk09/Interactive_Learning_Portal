import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StudentSubjectDoubts } from './student-subject-doubts';

describe('StudentSubjectDoubts', () => {
  let component: StudentSubjectDoubts;
  let fixture: ComponentFixture<StudentSubjectDoubts>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudentSubjectDoubts]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StudentSubjectDoubts);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
