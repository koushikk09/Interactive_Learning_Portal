import { Component, Input } from '@angular/core';
import { TestModel } from '../../models/test.model';

@Component({
  selector: 'app-test-card',
  imports: [],
  templateUrl: './test-card.html',
  styleUrl: './test-card.css',
})
export class TestCard {
  @Input({required:true})
  test!: TestModel
}
