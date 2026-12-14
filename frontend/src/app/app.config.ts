import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { ApplicationConfig, provideBrowserGlobalErrorListeners } from '@angular/core';
import {
  provideRouter,
  TitleStrategy,
  withComponentInputBinding,
  withInMemoryScrolling,
  withNavigationErrorHandler,
  withPreloading,
} from '@angular/router';
import { ConfirmationService, MessageService } from 'primeng/api';
import { providePrimeNG } from 'primeng/config';

import { routes } from './app.routes';
import { PrecargaPorRol, recargarSiCambioLaVersion } from './core/guards/precarga';
import { authInterceptor } from './core/interceptor/auth.interceptor';
import { TituloStrategy } from './core/theme/titulo.strategy';
import { UaiPreset } from './core/theme/uai-preset';

export const appConfig: ApplicationConfig = {
  providers: [
    provideBrowserGlobalErrorListeners(),
    provideRouter(
      routes,
      withComponentInputBinding(),
      withInMemoryScrolling({ scrollPositionRestoration: 'top' }),
      withPreloading(PrecargaPorRol),
      withNavigationErrorHandler(recargarSiCambioLaVersion),
    ),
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
        emptySearchMessage: 'Sin resultados',
        emptySelectionMessage: 'Ningún elemento seleccionado',
        searchMessage: 'Hay resultados disponibles',
        selectionMessage: '{0} elementos seleccionados',
        // Los lee el lector de pantalla. PrimeNG reemplaza el grupo completo, no lo combina.
        aria: {
          trueLabel: 'Sí',
          falseLabel: 'No',
          nullLabel: 'Sin seleccionar',
          selectAll: 'Todo seleccionado',
          unselectAll: 'Nada seleccionado',
          close: 'Cerrar',
          previous: 'Anterior',
          next: 'Siguiente',
          navigation: 'Navegación',
          pageLabel: 'Página {page}',
          firstPageLabel: 'Primera página',
          lastPageLabel: 'Última página',
          nextPageLabel: 'Página siguiente',
          prevPageLabel: 'Página anterior',
          previousPageLabel: 'Página anterior',
          rowsPerPageLabel: 'Filas por página',
          listLabel: 'Lista de opciones',
          removeLabel: 'Quitar',
        },
      },
    }),
    { provide: TitleStrategy, useClass: TituloStrategy },
    MessageService,
    ConfirmationService,
  ],
};
