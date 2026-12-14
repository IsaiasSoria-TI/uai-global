import { definePreset } from '@primeuix/themes';
import Aura from '@primeuix/themes/aura';

/** El texto de avisos de Aura no llega al contraste mínimo (4.5:1) sobre su fondo claro. */
const AVISOS = {
  colorScheme: {
    light: {
      info: { color: '{blue.700}' },
      success: { color: '{green.700}' },
      warn: { color: '{yellow.800}' },
      error: { color: '{red.700}' },
    },
  },
};

/** Aura con la paleta `blue` como color primario (#1d4ed8 es blue.700). */
export const UaiPreset = definePreset(Aura, {
  semantic: {
    primary: {
      50: '{blue.50}',
      100: '{blue.100}',
      200: '{blue.200}',
      300: '{blue.300}',
      400: '{blue.400}',
      500: '{blue.500}',
      600: '{blue.600}',
      700: '{blue.700}',
      800: '{blue.800}',
      900: '{blue.900}',
      950: '{blue.950}',
    },
    colorScheme: {
      light: {
        primary: {
          color: '{primary.700}',
          contrastColor: '#ffffff',
          hoverColor: '{primary.800}',
          activeColor: '{primary.900}',
        },
      },
    },
  },
  components: { message: AVISOS, toast: AVISOS },
});
