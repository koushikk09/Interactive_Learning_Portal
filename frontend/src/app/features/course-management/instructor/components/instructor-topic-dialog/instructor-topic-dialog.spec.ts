import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InstructorTopicDialog } from './instructor-topic-dialog';

describe('InstructorTopicDialog', () => {
  let component: InstructorTopicDialog;
  let fixture: ComponentFixture<InstructorTopicDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InstructorTopicDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InstructorTopicDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
