import { ComponentFixture, TestBed } from '@angular/core/testing';

import { WeakTopics } from './weak-topics';

describe('WeakTopics', () => {
  let component: WeakTopics;
  let fixture: ComponentFixture<WeakTopics>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [WeakTopics]
    })
    .compileComponents();

    fixture = TestBed.createComponent(WeakTopics);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
