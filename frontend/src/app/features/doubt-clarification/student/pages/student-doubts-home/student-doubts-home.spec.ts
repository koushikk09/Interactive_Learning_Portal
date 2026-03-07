import { ComponentFixture, TestBed } from '@angular/core/testing';

import { StudentDoubtsHome } from './student-doubts-home';

describe('StudentDoubtsHome', () => {
  let component: StudentDoubtsHome;
  let fixture: ComponentFixture<StudentDoubtsHome>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [StudentDoubtsHome]
    })
    .compileComponents();

    fixture = TestBed.createComponent(StudentDoubtsHome);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
