import { ComponentFixture, TestBed } from '@angular/core/testing';

import { SubscriptionDistribution } from './subscription-distribution';

describe('SubscriptionDistribution', () => {
  let component: SubscriptionDistribution;
  let fixture: ComponentFixture<SubscriptionDistribution>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [SubscriptionDistribution]
    })
    .compileComponents();

    fixture = TestBed.createComponent(SubscriptionDistribution);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
