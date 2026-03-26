import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { LucideAngularModule } from 'lucide-angular';
import { LiveRoomBase } from '../live-room.component';

@Component({
  selector: 'app-live-room-side-panel',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  template: `
    <aside class="flex min-h-[calc(100vh-135px)] flex-col bg-[#131b2b]/95 lg:min-h-[calc(100vh-135px)]">
      <div class="flex min-h-[54px] items-center justify-between gap-3 border-b border-white/10 px-[18px]">
        <h3 class="m-0 text-[15px] font-bold text-[#f7fbff]">{{ vm.activePanelTitle }}</h3>
        <button
          type="button"
          class="grid h-7 w-7 place-items-center rounded-full bg-transparent text-[#dfe7f4]/70"
          (click)="vm.resetPanel()"
          aria-label="Close panel">
          <lucide-icon [img]="vm.CloseIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
        </button>
      </div>

      @if (vm.activePanel === 'poll') {
        <div class="flex min-h-0 flex-1 flex-col">
          <div class="min-h-0 flex-1 overflow-auto px-4 pb-4 pt-4">
            @if (vm.isTeacher) {
              <section class="rounded-[18px] border border-white/10 bg-white/5 p-4">
                <div class="mb-3 flex items-center justify-between gap-3">
                  <div>
                    <h4 class="m-0 text-sm font-bold text-[#f7fbff]">Create Live Poll</h4>
                    <p class="mt-1 text-[12px] text-[#bfc9db]/70">Push a question to all students in the room.</p>
                  </div>
                  <button
                    type="button"
                    class="rounded-full bg-[#2563eb]/15 px-3 py-1 text-[11px] font-semibold text-[#9fc0ff]"
                    [disabled]="!vm.isBroadcastLive"
                    (click)="vm.createPoll()">
                    Publish
                  </button>
                </div>

                <div class="grid gap-3">
                  <input
                    [(ngModel)]="vm.question"
                    name="question"
                    placeholder="Ask something important..."
                    class="w-full rounded-xl border border-white/10 bg-[#0f1727]/70 px-3.5 py-3 text-sm text-[#f8fbff] outline-none placeholder:text-[#c6d0e2]/45"
                  />
                  <input
                    [(ngModel)]="vm.optionOne"
                    name="optionOne"
                    placeholder="Option one"
                    class="w-full rounded-xl border border-white/10 bg-[#0f1727]/70 px-3.5 py-3 text-sm text-[#f8fbff] outline-none placeholder:text-[#c6d0e2]/45"
                  />
                  <input
                    [(ngModel)]="vm.optionTwo"
                    name="optionTwo"
                    placeholder="Option two"
                    class="w-full rounded-xl border border-white/10 bg-[#0f1727]/70 px-3.5 py-3 text-sm text-[#f8fbff] outline-none placeholder:text-[#c6d0e2]/45"
                  />
                  <input
                    [(ngModel)]="vm.optionThree"
                    name="optionThree"
                    placeholder="Option three (optional)"
                    class="w-full rounded-xl border border-white/10 bg-[#0f1727]/70 px-3.5 py-3 text-sm text-[#f8fbff] outline-none placeholder:text-[#c6d0e2]/45"
                  />
                </div>
              </section>
            }

            <section class="mt-4 rounded-[18px] border border-white/10 bg-white/5 p-4">
              <div class="mb-3 flex items-center justify-between gap-3">
                <div>
                  <h4 class="m-0 text-sm font-bold text-[#f7fbff]">{{ vm.isTeacher ? 'Current Poll' : 'Live Poll' }}</h4>
                  <p class="mt-1 text-[12px] text-[#bfc9db]/70">
                    {{ vm.isTeacher ? 'Students see updates immediately in their room.' : 'New teacher polls appear here automatically.' }}
                  </p>
                </div>
                @if (vm.currentPoll?.active) {
                  @if (vm.isTeacher) {
                    <button
                      type="button"
                      class="rounded-full bg-[#ef4444]/15 px-3 py-1 text-[11px] font-semibold text-[#fda4af]"
                      (click)="vm.currentPoll && vm.closePoll(vm.currentPoll.id)">
                      Close Poll
                    </button>
                  } @else {
                    <span class="rounded-full bg-[#16a34a]/15 px-3 py-1 text-[11px] font-semibold text-[#86efac]">
                      Live
                    </span>
                  }
                } @else if (vm.currentPoll) {
                  <span class="rounded-full bg-white/10 px-3 py-1 text-[11px] font-semibold text-[#cbd5e1]">
                    Closed
                  </span>
                }
              </div>

              @if (vm.currentPoll) {
                <p class="mb-3 text-[13px] leading-[1.5] text-[#e8effa]/90">{{ vm.currentPoll.question }}</p>
                <div class="grid gap-2.5">
                  @for (option of vm.currentPoll.options; track option) {
                    @if (vm.isTeacher) {
                      <div class="rounded-xl border border-white/10 bg-[#0f1727]/70 px-3 py-3">
                        <div class="mb-2 flex items-center justify-between gap-2">
                          <span class="text-[13px] font-semibold text-[#eef4ff]">{{ option }}</span>
                          <span class="text-[12px] text-[#9fb0cb]">{{ vm.optionVotes(vm.currentPoll, option) }} votes</span>
                        </div>
                        <div class="h-2 overflow-hidden rounded-full bg-white/10">
                          <div
                            class="h-full rounded-full bg-[#2f6dfd]"
                            [style.width.%]="vm.totalVotes(vm.currentPoll) ? (vm.optionVotes(vm.currentPoll, option) / vm.totalVotes(vm.currentPoll)) * 100 : 0"></div>
                        </div>
                      </div>
                    } @else {
                      <button
                        type="button"
                        class="relative min-h-12 overflow-hidden rounded-xl border border-white/10 bg-[#0f1727]/70 px-3 py-3 text-left text-[#eef4ff] disabled:cursor-default disabled:opacity-75"
                        [disabled]="!vm.currentPoll.active || vm.sessionPhase !== 'LIVE'"
                        (click)="vm.vote(vm.currentPoll.id, option)">
                        <div class="relative z-[1] flex items-center justify-between gap-2 pr-10">
                          <span class="text-[13px] font-semibold">{{ option }}</span>
                          <span class="text-[12px] text-[#9fb0cb]">{{ vm.optionVotes(vm.currentPoll, option) }} votes</span>
                        </div>
                        <span class="absolute bottom-2 left-3 right-3 h-1.5 overflow-hidden rounded-full bg-white/10">
                          <span
                            class="block h-full rounded-full bg-[#2f6dfd]"
                            [style.width.%]="vm.totalVotes(vm.currentPoll) ? (vm.optionVotes(vm.currentPoll, option) / vm.totalVotes(vm.currentPoll)) * 100 : 0"></span>
                        </span>
                      </button>
                    }
                  }
                </div>
                @if (!vm.isTeacher) {
                  <p class="mt-3 text-[12px] text-[#bfc9db]/70">
                    {{ vm.currentPoll.active && vm.sessionPhase === 'LIVE' ? 'Tap an option to vote. Results update for everyone instantly.' : 'Voting is unavailable because this poll is closed or the class is not live.' }}
                  </p>
                }
              } @else {
                <div class="grid min-h-[120px] place-items-center text-center text-[13px] text-[#bfc9db]/70">
                  <p>No poll created yet.</p>
                </div>
              }

              @if (vm.pollError) {
                <p class="mt-3 text-[12px] font-medium text-[#fca5a5]">{{ vm.pollError }}</p>
              }
            </section>
          </div>
        </div>
      }

      @if (vm.activePanel === 'chat') {
        <div class="flex min-h-0 flex-1 flex-col">
          <div class="flex min-h-0 flex-1 flex-col gap-2.5 overflow-auto px-4 pb-2.5 pt-4">
            @for (msg of vm.chatMessages; track msg.id; let i = $index) {
              <article
                class="flex items-start gap-2.5"
                [ngClass]="vm.isChatContinuation(i) ? 'pl-[38px]' : ''">
                @if (!vm.isChatContinuation(i)) {
                  <div class="grid h-7 w-7 flex-none place-items-center rounded-full bg-[#475569]/55 text-xs font-bold text-[#eef4ff]">
                    {{ vm.participantInitial(msg.userName) }}
                  </div>
                }
                <div class="min-w-0">
                  @if (!vm.isChatContinuation(i)) {
                    <div class="mb-1 flex items-center gap-2">
                      <strong class="text-[13px] font-semibold text-[#eff4ff]">{{ msg.userName }}</strong>
                      <span class="text-[11px] text-[#bfc9db]/45">{{ vm.formatChatTime(msg.at) }}</span>
                    </div>
                  }
                  <p class="m-0 text-[13px] leading-[1.45] text-[#e8effa]/85">{{ msg.text }}</p>
                </div>
              </article>
            } @empty {
              <div class="grid min-h-[120px] place-items-center text-center text-[13px] text-[#bfc9db]/70">
                <p>No messages yet.</p>
              </div>
            }
          </div>

          <form class="grid grid-cols-[minmax(0,1fr)_auto] gap-2 border-t border-white/10 p-4" (submit)="$event.preventDefault(); vm.sendChat()">
            <input
              [(ngModel)]="vm.chatInput"
              name="chatInput"
              placeholder="Type a message..."
              class="w-full rounded-xl border border-white/10 bg-white/5 px-3.5 py-3 text-sm text-[#f8fbff] outline-none placeholder:text-[#c6d0e2]/45"
            />
            <button
              type="submit"
              class="grid h-[38px] w-[42px] place-items-center rounded-xl bg-[#2563eb] text-white disabled:cursor-not-allowed disabled:opacity-60"
              [disabled]="!vm.chatInput.trim()">
              <lucide-icon [img]="vm.SendIcon" [size]="16" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
            </button>
          </form>
        </div>
      }

      @if (vm.activePanel === 'participants') {
        <div class="flex min-h-0 flex-1 flex-col overflow-hidden">
          <div class="grid min-h-0 flex-1 content-start gap-0.5 overflow-auto px-3 py-2.5">
          @for (item of vm.participants; track item.socketId || item.userID) {
            <article class="flex items-center gap-3 rounded-[12px] px-3 py-2.5 transition-colors hover:bg-white/[0.03]">
              <div
                class="grid h-10 w-10 flex-none place-items-center rounded-full text-[12px] font-semibold tracking-[0.01em] text-[#eef4ff]"
                [ngClass]="item.host ? 'bg-[#2f6dfd]' : 'bg-[#2a3448]'">
                {{ vm.participantInitial(item.userName) }}
              </div>
              <div class="flex min-w-0 flex-1 items-center gap-2">
                <div class="min-w-0 flex-1">
                  <div class="truncate text-[14px] font-medium leading-5 tracking-[0.01em] text-[#e6edf8]">{{ item.userName }}</div>
                </div>
                @if (item.host) {
                  <span class="inline-flex h-5 items-center rounded-full bg-[#2563eb] px-2.5 text-[10px] font-semibold tracking-[0.01em] text-white">
                    Host
                  </span>
                } @else {
                  <span class="inline-flex h-5 items-center rounded-full bg-[#273244] px-2.5 text-[10px] font-medium tracking-[0.01em] text-[#9da9bc]">
                    Student
                  </span>
                }
                @if (item.raisedHand) {
                  <span class="inline-flex h-5 items-center gap-1 rounded-full bg-[#f59e0b]/15 px-2.5 text-[10px] font-semibold tracking-[0.01em] text-[#fbbf24]">
                    <lucide-icon [img]="vm.HandIcon" [size]="10" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
                    Hand Raised
                  </span>
                }
              </div>
            </article>
          } @empty {
            <div class="grid min-h-[120px] place-items-center text-center text-[13px] text-[#bfc9db]/70">
              <p>No participants connected yet.</p>
            </div>
          }
          </div>
        </div>
      }
    </aside>
  `,
})
export class LiveRoomSidePanelComponent {
  @Input({ required: true }) vm!: LiveRoomBase;
}
