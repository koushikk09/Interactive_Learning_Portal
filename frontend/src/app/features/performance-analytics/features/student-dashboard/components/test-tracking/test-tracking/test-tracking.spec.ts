import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TestTracking } from './test-tracking';

describe('TestTracking', () => {
  let component: TestTracking;
  let fixture: ComponentFixture<TestTracking>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestTracking]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TestTracking);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
