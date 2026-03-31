import { CommonModule } from '@angular/common';
import { Component, Input } from '@angular/core';
import {
  LucideAngularModule,
  Mic,
  MicOff,
  MonitorUp,
  Play,
  Square,
  Video,
  VideoOff,
} from 'lucide-angular';
import { LiveRoomBase } from '../live-room.component';

@Component({
  selector: 'app-teacher-live-room-controls',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  template: `
    <div class="absolute bottom-5 left-5 z-[3] rounded-[18px] border border-white/10 bg-[#111927]/90 p-3 shadow-[0_22px_70px_rgba(0,0,0,0.32)] backdrop-blur-xl max-sm:left-3.5 max-sm:right-3.5">
      <div class="flex flex-wrap items-center gap-2.5">
        <button
          type="button"
          class="flex h-[68px] w-[110px] flex-col items-center justify-center gap-1 rounded-[14px] border text-center transition-colors disabled:cursor-not-allowed disabled:opacity-55 max-sm:h-[64px] max-sm:w-[100px]"
          [ngClass]="vm.isBroadcastLive ? 'border-[#ef4444]/35 bg-[#ef4444]/12 text-[#fca5a5]' : 'border-[#1f8f46]/35 bg-[#1f8f46]/12 text-[#25c15a]'"
          [attr.aria-label]="vm.isBroadcastLive ? 'End class' : 'Start class'"
          [attr.title]="vm.isBroadcastLive ? 'End class' : 'Start class'"
          (click)="vm.isBroadcastLive ? vm.openEndClassDialog() : vm.startBroadcast()">
          <lucide-icon [img]="vm.isBroadcastLive ? EndClassIcon : StartClassIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          <span class="text-[11px] font-semibold leading-none">{{ vm.isBroadcastLive ? 'End Class' : 'Start Class' }}</span>
        </button>
        <button
          type="button"
          class="flex h-[68px] w-[88px] flex-col items-center justify-center gap-1 rounded-[14px] border text-center transition-colors disabled:cursor-not-allowed disabled:opacity-55 max-sm:h-[64px] max-sm:w-[82px]"
          [ngClass]="vm.micOn ? 'border-[#1f8f46]/35 bg-[#1f8f46]/12 text-[#25c15a]' : 'border-white/10 bg-[#242c3c] text-[#dbe5f5]'"
          [attr.aria-label]="vm.micOn ? 'Turn microphone off' : 'Turn microphone on'"
          [attr.title]="vm.micOn ? 'Mic on' : 'Mic off'"
          (click)="vm.toggleMic()">
          <lucide-icon [img]="vm.micOn ? MicIcon : MicOffIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          <span class="text-[11px] font-semibold leading-none">{{ vm.micOn ? 'Mic On' : 'Mic Off' }}</span>
        </button>
        <button
          type="button"
          class="flex h-[68px] w-[88px] flex-col items-center justify-center gap-1 rounded-[14px] border text-center transition-colors disabled:cursor-not-allowed disabled:opacity-55 max-sm:h-[64px] max-sm:w-[82px]"
          [ngClass]="vm.cameraOn ? 'border-[#1f8f46]/35 bg-[#1f8f46]/12 text-[#25c15a]' : 'border-white/10 bg-[#242c3c] text-[#dbe5f5]'"
          [disabled]="vm.screenSharing"
          [attr.aria-label]="vm.cameraOn ? 'Turn camera off' : 'Turn camera on'"
          [attr.title]="vm.cameraOn ? 'Camera on' : 'Camera off'"
          (click)="vm.toggleCamera()">
          <lucide-icon [img]="vm.cameraOn ? CameraIcon : CameraOffIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          <span class="text-[11px] font-semibold leading-none">{{ vm.cameraOn ? 'Camera On' : 'Camera Off' }}</span>
        </button>
        <button
          type="button"
          class="flex h-[68px] w-[88px] flex-col items-center justify-center gap-1 rounded-[14px] border text-center transition-colors disabled:cursor-not-allowed disabled:opacity-55 max-sm:h-[64px] max-sm:w-[82px]"
          [ngClass]="vm.screenSharing ? 'border-[#1f8f46]/35 bg-[#1f8f46]/12 text-[#25c15a]' : 'border-white/10 bg-[#242c3c] text-[#dbe5f5]'"
          [disabled]="!vm.isBroadcastLive"
          [attr.aria-label]="vm.screenSharing ? 'Stop screen sharing' : 'Share screen'"
          [attr.title]="vm.screenSharing ? 'Stop share' : 'Share screen'"
          (click)="vm.toggleScreenShare()">
          <lucide-icon [img]="ShareScreenIcon" [size]="18" [strokeWidth]="2" [color]="'currentColor'"></lucide-icon>
          <span class="text-[11px] font-semibold leading-none">{{ vm.screenSharing ? 'Stop Share' : 'Share Screen' }}</span>
        </button>
        <button
          type="button"
          class="flex h-[68px] w-[88px] flex-col items-center justify-center gap-1 rounded-[14px] border text-center transition-colors disabled:cursor-not-allowed disabled:opacity-55 max-sm:h-[64px] max-sm:w-[82px]"
          [ngClass]="vm.recording ? 'border-[#e85d5d]/35 bg-[#e85d5d]/12 text-[#ff7676]' : 'border-white/10 bg-[#242c3c] text-[#dbe5f5]'"
          [disabled]="!vm.isBroadcastLive"
          [attr.aria-label]="vm.recording ? 'Stop recording' : 'Start recording'"
          [attr.title]="vm.recording ? 'Stop recording' : 'Start recording'"
          (click)="vm.recording ? vm.stopRecording() : vm.startRecording()">
          <span class="relative block h-[20px] w-[20px]">
            <span
              class="absolute inset-0 rounded-full border-[2px]"
              [ngClass]="vm.recording ? 'border-[#ff7a7a]' : 'border-[#d7dde9]'"></span>
            <span
              class="absolute left-1/2 top-1/2 h-[11px] w-[11px] -translate-x-1/2 -translate-y-1/2 rounded-full border"
              [ngClass]="vm.recording ? 'border-[#ffd6d6] bg-[#ff7a7a]/30' : 'border-[#f8fbff] bg-[#f8fbff]/92'"></span>
            <span
              class="absolute -right-[1px] bottom-[1px] h-[6px] w-[6px] rotate-[-45deg] border-r-[2px] border-t-[2px]"
              [ngClass]="vm.recording ? 'border-[#ff7a7a]' : 'border-[#c7d0df]'"></span>
          </span>
          <span class="text-[11px] font-semibold leading-none">{{ vm.recording ? 'Stop Rec' : 'Record' }}</span>
        </button>
      </div>
    </div>
  `,
})
export class TeacherLiveRoomControlsComponent {
  protected readonly MicIcon = Mic;
  protected readonly MicOffIcon = MicOff;
  protected readonly CameraIcon = Video;
  protected readonly CameraOffIcon = VideoOff;
  protected readonly ShareScreenIcon = MonitorUp;
  protected readonly StartClassIcon = Play;
  protected readonly EndClassIcon = Square;
  @Input({ required: true }) vm!: LiveRoomBase;
}
