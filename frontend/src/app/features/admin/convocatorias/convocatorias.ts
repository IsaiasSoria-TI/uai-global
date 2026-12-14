import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-admin-convocatorias',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Gestión de convocatorias" />',
})
export class AdminConvocatorias {}
