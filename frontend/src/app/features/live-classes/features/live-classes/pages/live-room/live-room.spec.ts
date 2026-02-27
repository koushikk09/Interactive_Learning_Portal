import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LiveRoom } from './live-room';

describe('LiveRoom', () => {
  let component: LiveRoom;
  let fixture: ComponentFixture<LiveRoom>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LiveRoom]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LiveRoom);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
