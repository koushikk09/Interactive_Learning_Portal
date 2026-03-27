/**
 * @author srujana
 * @purpose API service for leaderboard data management
 * This service handles API calls for leaderboard data, currently using mock service for testing
 */
import { Injectable } from '@angular/core'
import { Observable } from 'rxjs'
import { LeaderboardResponse } from '../../models/ui/leaderboard.model'
import { LeaderboardMock } from '../../assets/leaderboard.mock'



@Injectable({
  providedIn: 'root'
})
export class LeaderboardApiService {

  constructor(private mock: LeaderboardMock) {}

  getLeaderboard(courseId?: string): Observable<LeaderboardResponse> {
    return this.mock.getLeaderboard(courseId)
  }

}