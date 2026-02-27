import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TestGeneratorPageComponent } from './test-generator-page.component';

describe('TestGeneratorPageComponent', () => {
  let component: TestGeneratorPageComponent;
  let fixture: ComponentFixture<TestGeneratorPageComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [TestGeneratorPageComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(TestGeneratorPageComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
