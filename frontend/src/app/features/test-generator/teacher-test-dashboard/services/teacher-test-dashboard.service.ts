import { Injectable, inject, signal } from '@angular/core'
import { TestModel } from '../models/test.model'
import { InstructorSubjectTestsService } from '../../scheduled-tests/services/instructor-subject-tests.service'
import { InstructorSubjectTestView } from '../../scheduled-tests/models/instructor-subject-test.models'
import { Observable } from 'rxjs'
import { map } from 'rxjs/operators'

@Injectable({
  providedIn: 'root'
})
export class TeacherTestDashboardService {

  private readonly instructorTestsService = inject(InstructorSubjectTestsService)

  tests = signal<TestModel[]>([])
  loading = signal(false)
  error = signal<string | null>(null)

  loadTests(): Observable<void> {
    this.loading.set(true)
    this.error.set(null)

    return this.instructorTestsService.listTests().pipe(
      map(tests => {
        const mappedTests: TestModel[] = tests.map(test => this.mapToTestModel(test))
        this.tests.set(mappedTests)
        this.loading.set(false)
      })
    )
  }

  private mapToTestModel(test: InstructorSubjectTestView): TestModel {
    const startTime = test.startTime ? new Date(test.startTime) : null
    const endTime = test.endTime ? new Date(test.endTime) : null

    // Determine status based on dates
    const now = new Date()
    let status: 'Upcoming' | 'Scheduled' = 'Scheduled'
    if (startTime && startTime > now) {
      status = 'Upcoming'
    }

    // Format date and time
    const date = startTime ? this.formatDate(startTime) : ''
    const time = startTime ? this.formatTime(startTime) : ''

    return {
      id: test.testId,
      title: test.testName,
      subject: test.subjectName || 'Unknown',
      date: date,
      time: time,
      duration: test.durationMinutes || 0,
      questions: test.totalQuestions || 0,
      enrolled: 0, // This would need to come from enrollment data if available
      status: status
    }
  }

  private formatDate(date: Date): string {
    return date.toLocaleDateString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric'
    })
  }

  private formatTime(date: Date): string {
    return date.toLocaleTimeString('en-US', {
      hour: 'numeric',
      minute: '2-digit',
      hour12: true
    })
  }

}