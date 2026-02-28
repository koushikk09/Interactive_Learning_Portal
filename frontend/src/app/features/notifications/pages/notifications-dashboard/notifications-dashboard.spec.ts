import { ComponentFixture, TestBed } from '@angular/core/testing';

import { NotificationsDashboard } from './notifications-dashboard';

describe('NotificationsDashboard', () => {
  let component: NotificationsDashboard;
  let fixture: ComponentFixture<NotificationsDashboard>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [NotificationsDashboard]
    })
    .compileComponents();

    fixture = TestBed.createComponent(NotificationsDashboard);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
