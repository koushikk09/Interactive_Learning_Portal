import { TestBed } from '@angular/core/testing';

import { InstructorVideoService } from './instructor-video.service';

describe('InstructorVideoService', () => {
  let service: InstructorVideoService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(InstructorVideoService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
