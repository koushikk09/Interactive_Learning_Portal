import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CoursePackageCard } from './course-package-card';

describe('CoursePackageCard', () => {
  let component: CoursePackageCard;
  let fixture: ComponentFixture<CoursePackageCard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CoursePackageCard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CoursePackageCard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
