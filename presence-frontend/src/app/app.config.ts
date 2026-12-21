import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter } from '@angular/router';
import { environment } from '../environments/environment';
import { routes } from './app.routes';
import { HttpSessionService } from './core/adapters/http-session-service';
import { MockSessionService } from './core/adapters/mock-session-service';
import { sessionService } from './core/ports/session-service';
import { authorization } from './core/session/authorization-interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes),
    provideHttpClient(withInterceptors([authorization])),
    {
      provide: sessionService,
      useClass: environment.useMocks ? MockSessionService : HttpSessionService,
    },
  ],
};
