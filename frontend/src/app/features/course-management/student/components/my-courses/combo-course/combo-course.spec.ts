import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ComboCourse } from './combo-course';

describe('ComboCourse', () => {
  let component: ComboCourse;
  let fixture: ComponentFixture<ComboCourse>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ComboCourse]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ComboCourse);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
