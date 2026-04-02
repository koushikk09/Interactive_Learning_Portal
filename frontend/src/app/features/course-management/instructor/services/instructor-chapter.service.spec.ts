import { TestBed } from '@angular/core/testing';

import { InstructorChapterService } from './instructor-chapter.service';

describe('InstructorChapterService', () => {
  let service: InstructorChapterService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(InstructorChapterService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
