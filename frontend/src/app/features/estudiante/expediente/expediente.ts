import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-expediente',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Mi expediente" />',
})
export class Expediente {}
