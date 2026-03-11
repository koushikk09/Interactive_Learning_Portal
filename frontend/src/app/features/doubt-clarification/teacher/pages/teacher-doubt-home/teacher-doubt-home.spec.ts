import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherDoubtHomeComponent } from './teacher-doubt-home';

describe('TeacherDoubtHomeComponent', () => {
  let component: TeacherDoubtHomeComponent;
  let fixture: ComponentFixture<TeacherDoubtHomeComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherDoubtHomeComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherDoubtHomeComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
