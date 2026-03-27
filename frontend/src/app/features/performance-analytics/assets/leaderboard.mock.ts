/**
 * @author srujana
 * @purpose Mock service providing leaderboard data for performance analytics feature
 * This service returns mock leaderboard entries with rankings and user information
 */
import { Injectable } from '@angular/core'
import { Observable, of } from 'rxjs'
import { LeaderboardResponse } from '../models/ui/leaderboard.model'

@Injectable({
  providedIn: 'root'
})
export class LeaderboardMock {

  getLeaderboard(courseId?: string): Observable<LeaderboardResponse> {

    const isBitsat = courseId === 'bitsat-2026'

    if (isBitsat) {
      return of({
        totalStudents: 5000,
        entries: [
          { rank: 1, name: 'Priya Desai', score: 380 },
          { rank: 2, name: 'Rohan Sharma', score: 375 },
          { rank: 3, name: 'Aditi Rao', score: 360 },
          { rank: 4, name: 'Karan Kumar', score: 355 },
          { rank: 5, name: 'Sneha Reddy', score: 350 },
          { rank: 37, name: 'You', isCurrentUser: true, score: 280 }
        ]
      })
    }

    // Default (e.g. JEE)
    return of({
      totalStudents: 15000,
      entries: [
        { rank: 1, name: 'Aarav Sharma', score: 290 },
        { rank: 2, name: 'Diya Patel', score: 285 },
        { rank: 3, name: 'Rohan Verma', score: 282 },
        { rank: 4, name: 'Isha Gupta', score: 275 },
        { rank: 5, name: 'Arjun Mehta', score: 270 },
        { rank: 124, name: 'You', isCurrentUser: true, score: 180 }
      ]
    })
  }

}