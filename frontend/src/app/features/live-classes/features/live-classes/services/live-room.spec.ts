import { TestBed } from '@angular/core/testing';

import { LiveRoom } from './live-room';

describe('LiveRoom', () => {
  let service: LiveRoom;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(LiveRoom);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
