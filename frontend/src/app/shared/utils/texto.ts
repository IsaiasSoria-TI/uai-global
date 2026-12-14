/** Para buscar sin distinguir mayúsculas ni acentos. */
export const sinAcentos = (texto: string): string =>
  texto.normalize('NFD').replace(/\p{M}/gu, '').toLowerCase();
