import { TestBed } from '@angular/core/testing';

import { CreateCourse } from './create-course';

describe('CreateCourse', () => {
  let service: CreateCourse;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CreateCourse);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
