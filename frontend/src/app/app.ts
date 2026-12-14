import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ConfirmDialogPassThrough } from 'primeng/types/confirmdialog';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, ToastModule, ConfirmDialogModule],
  template: `
    <router-outlet />
    <p-toast [breakpoints]="{ '640px': { width: 'calc(100vw - 2rem)', right: '1rem' } }" />
    <p-confirmdialog [pt]="textoCerrar" [style]="{ width: '28rem' }" [breakpoints]="{ '640px': '95vw' }" />
  `,
})
export class App {
  /** PrimeNG no da nombre accesible a la «X» de la confirmación. */
  protected readonly textoCerrar = { pcCloseButton: { root: { 'aria-label': 'Cerrar' } } } as ConfirmDialogPassThrough;
}
