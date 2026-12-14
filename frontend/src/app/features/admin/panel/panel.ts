import { Component } from '@angular/core';

import { EnConstruccion } from '../../../shared/components/en-construccion/en-construccion';

@Component({
  selector: 'app-panel',
  imports: [EnConstruccion],
  template: '<app-en-construccion titulo="Panel de administración" />',
})
export class Panel {}
