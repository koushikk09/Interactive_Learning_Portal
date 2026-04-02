import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InstructorChapters } from './instructor-chapters';

describe('InstructorChapters', () => {
  let component: InstructorChapters;
  let fixture: ComponentFixture<InstructorChapters>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InstructorChapters]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InstructorChapters);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
