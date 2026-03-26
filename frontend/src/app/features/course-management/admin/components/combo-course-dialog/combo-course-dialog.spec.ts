import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ComboCourseDialog } from './combo-course-dialog';

describe('ComboCourseDialog', () => {
  let component: ComboCourseDialog;
  let fixture: ComponentFixture<ComboCourseDialog>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ComboCourseDialog]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ComboCourseDialog);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
