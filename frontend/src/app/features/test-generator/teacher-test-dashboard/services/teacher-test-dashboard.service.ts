import { Injectable, signal } from '@angular/core'
import { TestModel } from '../models/test.model'

@Injectable({
  providedIn: 'root'
})
export class TeacherTestDashboardService {

  tests = signal<TestModel[]>([
    {
      id:1,
      title:'Weekly Mathematics Test',
      subject:'Mathematics',
      date:'Feb 26, 2026',
      time:'10:00 AM',
      duration:45,
      questions:30,
      enrolled:45,
      status:'Upcoming'
    },
    {
      id:2,
      title:'Physics Mid-Term Mock',
      subject:'Physics',
      date:'Feb 27, 2026',
      time:'2:00 PM',
      duration:60,
      questions:40,
      enrolled:38,
      status:'Upcoming'
    },
    {
      id:3,
      title:'Chemistry Unit Test',
      subject:'Chemistry',
      date:'Mar 1, 2026',
      time:'9:00 AM',
      duration:30,
      questions:20,
      enrolled:42,
      status:'Scheduled'
    }
  ])

}