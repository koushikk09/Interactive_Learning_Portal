import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubjectDoubtsComponent } from './subject-doubts';

describe('SubjectDoubtsComponent', () => {
  let component: SubjectDoubtsComponent;
  let fixture: ComponentFixture<SubjectDoubtsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubjectDoubtsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubjectDoubtsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
