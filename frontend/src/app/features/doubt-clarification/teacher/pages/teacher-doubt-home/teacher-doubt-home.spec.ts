import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherDoubtHome } from './teacher-doubt-home';

describe('TeacherDoubtHome', () => {
  let component: TeacherDoubtHome;
  let fixture: ComponentFixture<TeacherDoubtHome>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherDoubtHome]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherDoubtHome);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
