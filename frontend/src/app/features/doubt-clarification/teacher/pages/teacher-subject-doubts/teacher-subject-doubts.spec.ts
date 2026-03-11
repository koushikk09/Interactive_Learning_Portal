import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherSubjectDoubtsComponent } from './teacher-subject-doubts';

describe('TeacherSubjectDoubtsComponent', () => {
  let component: TeacherSubjectDoubtsComponent;
  let fixture: ComponentFixture<TeacherSubjectDoubtsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherSubjectDoubtsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherSubjectDoubtsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
