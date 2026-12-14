import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import { provideRouter, TitleStrategy, withComponentInputBinding, withInMemoryScrolling } from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { providePrimeNG } from 'primeng/config';

import { routes } from './app.routes';
import { authInterceptor } from './core/interceptor/auth.interceptor';
import { TituloStrategy } from './core/theme/titulo.strategy';
import { UaiPreset } from './core/theme/uai-preset';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(routes, withComponentInputBinding(), withInMemoryScrolling({ scrollPositionRestoration: 'top' })),
    provideHttpClient(withInterceptors([authInterceptor])),
    providePrimeNG({
      theme: {
        preset: UaiPreset,
        options: {
          darkModeSelector: false,
          cssLayer: { name: 'primeng', order: 'theme, base, primeng, components, utilities' },
        },
      },
      translation: {
        accept: 'Sí',
        reject: 'No',
        emptyMessage: 'Sin resultados',
        emptyFilterMessage: 'Sin resultados',
      },
    }),
    { provide: TitleStrategy, useClass: TituloStrategy },
    MessageService,
    ConfirmationService,
  ],
};
