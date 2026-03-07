import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WeakStrongAnalysis } from './weak-strong-analysis';

describe('WeakStrongAnalysis', () => {
  let component: WeakStrongAnalysis;
  let fixture: ComponentFixture<WeakStrongAnalysis>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeakStrongAnalysis]
    })
    .compileComponents();

    fixture = TestBed.createComponent(WeakStrongAnalysis);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
