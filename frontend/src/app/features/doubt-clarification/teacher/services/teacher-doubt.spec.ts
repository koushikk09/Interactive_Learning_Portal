import { TestBed } from '@angular/core/testing';

import { TeacherDoubt } from './teacher-doubt';

describe('TeacherDoubt', () => {
  let service: TeacherDoubt;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(TeacherDoubt);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
