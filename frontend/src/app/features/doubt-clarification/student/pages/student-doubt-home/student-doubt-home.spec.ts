import { ComponentFixture, TestBed } from '@angular/core/testing';

<<<<<<<< HEAD:frontend/src/app/features/test-generator/pages/exam-page.component/exam-page.component.spec.ts
import { ExamPageComponent } from './exam-page.component';

describe('ExamPageComponent', () => {
  let component: ExamPageComponent;
  let fixture: ComponentFixture<ExamPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ExamPageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ExamPageComponent);
========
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
>>>>>>>> 1e8e6bbe8ae26316c04aad4ada7c52e5537cd20b:frontend/src/app/features/doubt-clarification/student/pages/student-doubt-home/student-doubt-home.spec.ts
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
