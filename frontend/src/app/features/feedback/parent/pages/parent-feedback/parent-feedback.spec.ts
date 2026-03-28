import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ParentFeedback } from './parent-feedback';

describe('ParentFeedback', () => {
  let component: ParentFeedback;
  let fixture: ComponentFixture<ParentFeedback>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ParentFeedback]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ParentFeedback);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
