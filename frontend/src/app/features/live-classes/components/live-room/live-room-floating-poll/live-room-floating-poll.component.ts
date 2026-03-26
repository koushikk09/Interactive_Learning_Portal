import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { LucideAngularModule } from 'lucide-angular';
import { LiveRoomBase } from '../live-room.component';

@Component({
  selector: 'app-live-room-floating-poll',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  template: `
    @if (vm.showFloatingPoll) {
      <aside class="absolute right-[18px] top-[18px] z-[2] w-[258px] rounded-[18px] border border-white/10 bg-[#202939]/95 p-4 shadow-[0_24px_50px_rgba(0,0,0,0.22)] max-sm:right-3.5 max-sm:top-3.5 max-sm:w-[min(260px,calc(100%-28px))]">
        <div class="mb-3 flex items-center gap-2.5">
          <div class="grid h-[18px] w-[18px] place-items-center text-[#66a3ff]">
            <lucide-icon [img]="vm.PollIcon" [size]="16" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          </div>
          <h3 class="m-0 text-[15px] font-semibold text-[#f7fbff]">Live Poll</h3>
        </div>

        @if (vm.currentPoll) {
          <p class="mb-3.5 text-[13px] leading-[1.45] text-[#e0e8f5]/85">{{ vm.currentPoll.question }}</p>
          <div class="grid gap-2.5">
            @for (option of vm.currentPoll.options; track option) {
              <button
                type="button"
                class="relative min-h-10 overflow-hidden rounded-[10px] bg-[#4a5568]/70 px-3 text-left text-[#eef4ff] disabled:cursor-default"
                [disabled]="!vm.currentPoll.active || vm.sessionPhase !== 'LIVE' || vm.isTeacher"
                (click)="vm.vote(vm.currentPoll.id, option)">
                <span class="relative z-[1] text-[13px] font-medium">{{ option }}</span>
                <span class="absolute bottom-2 left-3 right-3 h-1 overflow-hidden rounded-full bg-white/15">
                  <span
                    class="block h-full rounded-full bg-[#2f6dfd]"
                    [style.width.%]="vm.totalVotes(vm.currentPoll) ? (vm.optionVotes(vm.currentPoll, option) / vm.totalVotes(vm.currentPoll)) * 100 : 0"></span>
                </span>
              </button>
            }
          </div>
        } @else {
          <div class="grid min-h-[88px] place-items-center text-center text-[13px] text-[#bfc9db]/70">
            <p>No active poll yet.</p>
          </div>
        }
      </aside>
    }
  `,
})
export class LiveRoomFloatingPollComponent {
  @Input({ required: true }) vm!: LiveRoomBase;
}
