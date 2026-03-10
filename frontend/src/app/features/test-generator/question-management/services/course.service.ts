import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/course.model';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/exams';

  constructor(private http: HttpClient) {}

  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(this.baseUrl);
  }
  getAllSubjects() {
  return this.http.get<any[]>('http://localhost:8080/api/subjects');
  
}
   getAllTopics() {
  return this.http.get<any[]>('http://localhost:8080/api/topics');
}
getSubjectsByExam(examId: number) {
  return this.http.get<any[]>(
    `http://localhost:8080/api/exams/${examId}/subjects`
  );
}
getTopicsBySubject(subjectId: number) {
  console.log("Fetching topics for subject ID:", subjectId);
  return this.http.get<any[]>(
    `http://localhost:8080/api/topics/subject/${subjectId}`
  );
}
getChaptersByTopic(topicId: number) {
  return this.http.get<any[]>(
    `http://localhost:8080/api/chapters/topic/${topicId}`
  );
}
}