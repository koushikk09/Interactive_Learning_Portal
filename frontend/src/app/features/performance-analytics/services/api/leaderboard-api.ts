import { Injectable } from '@angular/core'
import { Observable } from 'rxjs'
import { LeaderboardResponse } from '../../models/ui/leaderboard.model'
import { LeaderboardMock } from '../../assets/leaderboard.mock'



@Injectable({
  providedIn: 'root'
})
export class LeaderboardApiService {

  constructor(private mock: LeaderboardMock) {}

  getLeaderboard(): Observable<LeaderboardResponse> {
    return this.mock.getLeaderboard()
  }

}