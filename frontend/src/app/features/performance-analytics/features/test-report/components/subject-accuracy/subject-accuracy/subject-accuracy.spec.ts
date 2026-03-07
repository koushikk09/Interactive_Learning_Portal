import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubjectAccuracy } from './subject-accuracy';

describe('SubjectAccuracy', () => {
  let component: SubjectAccuracy;
  let fixture: ComponentFixture<SubjectAccuracy>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubjectAccuracy]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubjectAccuracy);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
