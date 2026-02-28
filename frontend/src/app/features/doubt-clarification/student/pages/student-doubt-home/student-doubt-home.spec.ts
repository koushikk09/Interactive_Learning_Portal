import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StudentDoubtHome } from './student-doubt-home';

describe('StudentDoubtHome', () => {
  let component: StudentDoubtHome;
  let fixture: ComponentFixture<StudentDoubtHome>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudentDoubtHome]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StudentDoubtHome);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
