import { Injectable } from '@angular/core';
import { Resolve, ActivatedRouteSnapshot } from '@angular/router';
import { QuestionService } from '../services/question.service';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class QuestionResolver implements Resolve<any> {

  constructor(private questionService: QuestionService) {}

  resolve(route: ActivatedRouteSnapshot): Observable<any> {

    const id = route.paramMap.get('questionNumber');

    if (!id) {
      return of(null);
    }

    return this.questionService.getQuestionById(Number(id));
  }

}