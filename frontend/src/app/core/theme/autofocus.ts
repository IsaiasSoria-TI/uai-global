import { AutoFocus } from 'primeng/autofocus';

/**
 * PrimeNG 21 pone el atributo `autofocus` a los campos y botones que no indican nada: trata
 * «sin definir» como verdadero. El navegador salta entonces al primero y la página se abre desplazada.
 *
 * Se corrige al importar este archivo. Lo hacen el login y el menú, que abarcan todas las pantallas;
 * desde `main.ts` sumaría PrimeNG a la carga inicial.
 */
const original = AutoFocus.prototype.onAfterContentChecked;
AutoFocus.prototype.onAfterContentChecked = function (this: AutoFocus) {
  this.autofocus ??= false;
  original.call(this);
};
