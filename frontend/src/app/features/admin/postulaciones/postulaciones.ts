import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-postulaciones',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Postulaciones" />',
})
export class Postulaciones {}
