import { ComponentFixture, TestBed } from '@angular/core/testing';

import { InstructorTopics } from './instructor-topics';

describe('InstructorTopics', () => {
  let component: InstructorTopics;
  let fixture: ComponentFixture<InstructorTopics>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [InstructorTopics]
    })
    .compileComponents();

    fixture = TestBed.createComponent(InstructorTopics);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
