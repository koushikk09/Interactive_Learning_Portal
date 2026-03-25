/**
 * @author srujana
 * @purpose Component for displaying performance leaderboard
 * This component renders a ranked leaderboard showing top performers and user rankings
 */
import { Component, OnInit, signal } from '@angular/core'
import { CommonModule } from '@angular/common'
import { LeaderboardApiService } from '../../../../services/api/leaderboard-api'
import { LeaderboardEntry } from '../../../../models/ui/leaderboard.model'
@Component({
  selector: 'app-leaderboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './leaderboard.html',
})
export class Leaderboard implements OnInit {

  entries = signal<LeaderboardEntry[]>([])
  loading = signal(true)

  constructor(private api: LeaderboardApiService) {}

  ngOnInit() {

    this.api.getLeaderboard().subscribe({
      next: (res) => {
        this.entries.set(res.entries)
        this.loading.set(false)
      },
      error: () => {
        this.loading.set(false)
      }
    })

  }

}