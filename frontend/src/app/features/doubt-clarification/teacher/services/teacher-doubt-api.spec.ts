import { TestBed } from '@angular/core/testing';

import { TeacherDoubtApiService } from './teacher-doubt-api';

describe('TeacherDoubtApiService', () => {
  let service: TeacherDoubtApiService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeacherDoubtApiService);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
