import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UploadBulkQuestionsComponent } from './upload-bulk-questions.component';

describe('UploadBulkQuestionsComponent', () => {
  let component: UploadBulkQuestionsComponent;
  let fixture: ComponentFixture<UploadBulkQuestionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UploadBulkQuestionsComponent]
    })
    .compileComponents();

    fixture = TestBed.createComponent(UploadBulkQuestionsComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
