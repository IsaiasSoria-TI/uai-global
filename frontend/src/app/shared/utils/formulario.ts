/** Lleva el foco al primer campo con error, para que se vea y lo anuncie el lector de pantalla. */
export function enfocarPrimerError(): void {
  setTimeout(() =>
    document
      .querySelector<HTMLElement>(
        'form :is(input, textarea).ng-invalid, form .ng-invalid :is(input, [role="combobox"])',
      )
      ?.focus(),
  );
}
