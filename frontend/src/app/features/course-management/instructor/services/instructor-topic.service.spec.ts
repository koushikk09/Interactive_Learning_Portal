import { TestBed } from '@angular/core/testing';

import { InstructorTopicService } from './instructor-topic.service';

describe('InstructorTopicService', () => {
  let service: InstructorTopicService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(InstructorTopicService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
