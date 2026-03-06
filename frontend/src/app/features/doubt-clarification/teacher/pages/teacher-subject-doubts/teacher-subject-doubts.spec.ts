import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherSubjectDoubts } from './teacher-subject-doubts';

describe('TeacherSubjectDoubts', () => {
  let component: TeacherSubjectDoubts;
  let fixture: ComponentFixture<TeacherSubjectDoubts>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherSubjectDoubts]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherSubjectDoubts);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
