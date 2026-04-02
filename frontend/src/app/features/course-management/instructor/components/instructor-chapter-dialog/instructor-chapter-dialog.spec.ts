import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InstructorChapterDialog } from './instructor-chapter-dialog';

describe('InstructorChapterDialog', () => {
  let component: InstructorChapterDialog;
  let fixture: ComponentFixture<InstructorChapterDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InstructorChapterDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InstructorChapterDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
