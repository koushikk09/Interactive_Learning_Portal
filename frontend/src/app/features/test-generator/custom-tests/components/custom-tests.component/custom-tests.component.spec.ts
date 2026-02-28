import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CustomTestsComponent } from './custom-tests.component';

describe('CustomTestsComponent', () => {
  let component: CustomTestsComponent;
  let fixture: ComponentFixture<CustomTestsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CustomTestsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(CustomTestsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
