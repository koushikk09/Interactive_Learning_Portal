import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LiveClassList } from './live-class-list';

describe('LiveClassList', () => {
  let component: LiveClassList;
  let fixture: ComponentFixture<LiveClassList>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [LiveClassList]
    })
    .compileComponents();

    fixture = TestBed.createComponent(LiveClassList);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
