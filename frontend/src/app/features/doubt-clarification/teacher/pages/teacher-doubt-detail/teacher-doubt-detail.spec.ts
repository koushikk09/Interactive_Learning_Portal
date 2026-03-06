import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TeacherDoubtDetail } from './teacher-doubt-detail';

describe('TeacherDoubtDetail', () => {
  let component: TeacherDoubtDetail;
  let fixture: ComponentFixture<TeacherDoubtDetail>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TeacherDoubtDetail]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TeacherDoubtDetail);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
