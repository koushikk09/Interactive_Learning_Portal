import { ComponentFixture, TestBed } from '@angular/core/testing';

import { PracticeTestsComponent } from './practice-tests.component';

describe('PracticeTestsComponent', () => {
  let component: PracticeTestsComponent;
  let fixture: ComponentFixture<PracticeTestsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PracticeTestsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(PracticeTestsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
