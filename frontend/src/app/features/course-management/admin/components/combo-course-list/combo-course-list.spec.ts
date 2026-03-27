import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ComboCourseList } from './combo-course-list';

describe('ComboCourseList', () => {
  let component: ComboCourseList;
  let fixture: ComponentFixture<ComboCourseList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ComboCourseList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ComboCourseList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
