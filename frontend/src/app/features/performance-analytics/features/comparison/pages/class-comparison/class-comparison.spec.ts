import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ClassComparison } from './class-comparison';

describe('ClassComparison', () => {
  let component: ClassComparison;
  let fixture: ComponentFixture<ClassComparison>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ClassComparison]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ClassComparison);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
