import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-detalle',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Detalle de convocatoria" />',
})
export class Detalle {}
