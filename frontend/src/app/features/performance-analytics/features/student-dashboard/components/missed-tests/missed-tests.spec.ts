import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MissedTests } from './missed-tests';

describe('MissedTests', () => {
  let component: MissedTests;
  let fixture: ComponentFixture<MissedTests>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MissedTests]
    })
    .compileComponents();

    fixture = TestBed.createComponent(MissedTests);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
