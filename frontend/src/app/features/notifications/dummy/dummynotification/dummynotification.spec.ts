import { ComponentFixture, TestBed } from '@angular/core/testing';

import { Dummynotification } from './dummynotification';

describe('Dummynotification', () => {
  let component: Dummynotification;
  let fixture: ComponentFixture<Dummynotification>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [Dummynotification]
    })
    .compileComponents();

    fixture = TestBed.createComponent(Dummynotification);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
