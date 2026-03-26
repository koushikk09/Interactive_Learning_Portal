import { TestBed } from '@angular/core/testing';

import { ComboCourse } from './combo-course';

describe('ComboCourse', () => {
  let service: ComboCourse;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(ComboCourse);
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });
});
