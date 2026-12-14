import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-calculadora',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Calculadora de costos" />',
})
export class Calculadora {}
