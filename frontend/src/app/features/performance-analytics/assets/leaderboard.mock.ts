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

  getLeaderboard(): Observable<LeaderboardResponse> {

    const data: LeaderboardResponse = {
      entries: [
        { rank: 1, name: 'Aarav Sharma' },
        { rank: 2, name: 'Diya Patel' },
        { rank: 3, name: 'Rohan Verma' },
        { rank: 4, name: 'Sneha Reddy' },
        { rank: 5, name: 'Arjun Mehta' },
        { rank: 6, name: 'Kiran Kumar' },
        { rank: 7, name: 'Meera Nair' },
        { rank: 8, name: 'Rahul Das' },
        { rank: 9, name: 'Ananya Singh' },
        { rank: 10, name: 'Vikram Rao' },

        // current logged in user
        { rank: 37, name: 'You', isCurrentUser: true }
      ]
    }

    return of(data)
  }

}