import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ClassPerformance } from './class-performance';

describe('ClassPerformance', () => {
  let component: ClassPerformance;
  let fixture: ComponentFixture<ClassPerformance>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ClassPerformance]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ClassPerformance);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
