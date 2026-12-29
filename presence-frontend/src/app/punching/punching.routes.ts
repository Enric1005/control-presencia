import { Routes } from '@angular/router';
import { environment } from '../../environments/environment';
import { HttpPunchingService } from './adapters/http-punching-service';
import { MockPunchingService } from './adapters/mock-punching-service';
import { punchingService } from './ports/punching-service';
import { FollowPunching } from './use-cases/follow-punching';
import { PunchingPage } from './ui/punching-page';

export const punchingRoutes: Routes = [
  {
    path: '',
    component: PunchingPage,
    providers: [
      FollowPunching,
      {
        provide: punchingService,
        useClass: environment.useMocks ? MockPunchingService : HttpPunchingService,
      },
    ],
  },
];
