import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import { LucideAngularModule } from 'lucide-angular';
import { LiveRoomBase } from '../live-room.component';

@Component({
  selector: 'app-live-room-footer',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  template: `
    <footer class="relative border-t border-white/10 bg-[#202939]/90">
      @if (!vm.isTeacher && vm.showReactionPicker) {
        <div class="absolute bottom-[calc(100%+18px)] left-1/2 z-[6] -translate-x-1/2 rounded-[16px] border border-white/10 bg-[#202939] px-4 py-3 shadow-[0_20px_45px_rgba(0,0,0,0.32)]">
          <div class="flex items-center gap-4">
            @for (reaction of vm.quickReactions; track reaction) {
              <button
                type="button"
                class="grid h-8 w-8 place-items-center rounded-full text-[22px] leading-none transition-transform hover:-translate-y-0.5 disabled:cursor-not-allowed disabled:opacity-45"
                [disabled]="!vm.canUseStudentReactions"
                (click)="vm.sendReaction(reaction)"
                [attr.aria-label]="'Send reaction ' + reaction">
                <span>{{ reaction }}</span>
              </button>
            }
          </div>
        </div>
      }

      <div class="flex min-h-[68px] items-center justify-center gap-3 px-5 max-sm:min-h-16 max-sm:px-3">
        <button
          type="button"
          class="grid h-11 w-11 place-items-center rounded-full text-[#f4f8ff] max-sm:h-[42px] max-sm:w-[42px]"
          [ngClass]="vm.activePanel === 'poll' ? 'border border-[#2f6dfd]/30 bg-[#2f6dfd]/20 text-[#9fc0ff]' : 'bg-white/10'"
          (click)="vm.togglePollPanel()"
          aria-label="Polls">
          <lucide-icon [img]="vm.PollIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
        </button>
        @if (!vm.isTeacher) {
          <button
            type="button"
            class="grid h-11 w-11 place-items-center rounded-full text-[#f4f8ff] max-sm:h-[42px] max-sm:w-[42px]"
            [ngClass]="vm.hasRaisedHand ? 'border border-[#f59e0b]/40 bg-[#f59e0b]/20 text-[#fbbf24]' : 'bg-white/10'"
            (click)="vm.toggleRaisedHand()"
            [attr.aria-label]="vm.hasRaisedHand ? 'Lower hand' : 'Raise hand'">
            <lucide-icon [img]="vm.HandIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          </button>
          <button
            type="button"
            class="grid h-11 w-11 place-items-center rounded-full text-[#f4f8ff] max-sm:h-[42px] max-sm:w-[42px]"
            [ngClass]="vm.showReactionPicker ? 'border border-[#2f6dfd]/30 bg-[#2f6dfd]/20 text-[#9fc0ff]' : 'bg-white/10'"
            (click)="vm.toggleReactionPicker()"
            aria-label="Reactions">
            <lucide-icon [img]="vm.ReactionPickerIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          </button>
        }
        <button
          type="button"
          class="grid h-11 w-11 place-items-center rounded-full text-[#f4f8ff] max-sm:h-[42px] max-sm:w-[42px]"
          [ngClass]="vm.activePanel === 'chat' ? 'border border-[#2f6dfd]/30 bg-[#2f6dfd]/20 text-[#9fc0ff]' : 'bg-white/10'"
          (click)="vm.toggleChatPanel()"
          aria-label="Chat">
          <lucide-icon [img]="vm.isTeacher ? vm.MessageIcon : vm.FooterChatIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
        </button>
        <button
          type="button"
          class="grid h-11 w-11 place-items-center rounded-full text-[#f4f8ff] max-sm:h-[42px] max-sm:w-[42px]"
          [ngClass]="vm.activePanel === 'participants' ? 'border border-[#2f6dfd]/30 bg-[#2f6dfd]/20 text-[#9fc0ff]' : 'bg-white/10'"
          (click)="vm.toggleParticipantsPanel()"
          aria-label="Participants">
          <lucide-icon [img]="vm.isTeacher ? vm.PeopleIcon : vm.FooterParticipantsIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
        </button>
        <button
          type="button"
          class="grid h-11 w-11 place-items-center rounded-full bg-[#ef0f26] text-white max-sm:h-[42px] max-sm:w-[42px]"
          (click)="vm.handleFooterLeaveAction()"
          [attr.aria-label]="vm.footerLeaveLabel"
          [attr.title]="vm.footerLeaveLabel">
          <lucide-icon [img]="vm.LeaveIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
        </button>
      </div>
    </footer>
  `,
})
export class LiveRoomFooterComponent {
  @Input({ required: true }) vm!: LiveRoomBase;
}
