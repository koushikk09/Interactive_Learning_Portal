import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Tempheader } from './tempheader';

describe('Tempheader', () => {
  let component: Tempheader;
  let fixture: ComponentFixture<Tempheader>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Tempheader]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Tempheader);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
