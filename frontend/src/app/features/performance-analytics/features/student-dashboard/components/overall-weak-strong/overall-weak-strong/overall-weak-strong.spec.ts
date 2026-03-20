import { ComponentFixture, TestBed } from '@angular/core/testing';

import { OverallWeakStrong } from './overall-weak-strong';

describe('OverallWeakStrong', () => {
  let component: OverallWeakStrong;
  let fixture: ComponentFixture<OverallWeakStrong>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [OverallWeakStrong]
    })
    .compileComponents();

    fixture = TestBed.createComponent(OverallWeakStrong);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
