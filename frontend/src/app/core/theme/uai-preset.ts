import { definePreset } from '@primeuix/themes';
import base from '@primeuix/themes/aura/base';
import badge from '@primeuix/themes/aura/badge';
import button from '@primeuix/themes/aura/button';
import checkbox from '@primeuix/themes/aura/checkbox';
import chip from '@primeuix/themes/aura/chip';
import confirmdialog from '@primeuix/themes/aura/confirmdialog';
import datatable from '@primeuix/themes/aura/datatable';
import dialog from '@primeuix/themes/aura/dialog';
import drawer from '@primeuix/themes/aura/drawer';
import iconfield from '@primeuix/themes/aura/iconfield';
import inputnumber from '@primeuix/themes/aura/inputnumber';
import inputtext from '@primeuix/themes/aura/inputtext';
import message from '@primeuix/themes/aura/message';
import multiselect from '@primeuix/themes/aura/multiselect';
import paginator from '@primeuix/themes/aura/paginator';
import password from '@primeuix/themes/aura/password';
import ripple from '@primeuix/themes/aura/ripple';
import select from '@primeuix/themes/aura/select';
import skeleton from '@primeuix/themes/aura/skeleton';
import textarea from '@primeuix/themes/aura/textarea';
import toast from '@primeuix/themes/aura/toast';
import toggleswitch from '@primeuix/themes/aura/toggleswitch';
import tooltip from '@primeuix/themes/aura/tooltip';
import virtualscroller from '@primeuix/themes/aura/virtualscroller';

/**
 * Solo los componentes que usa el portal: Aura completo suma unos 100 kB a la carga inicial.
 * Al usar otro componente de PrimeNG hay que agregarlo aquí o saldrá sin estilos de tema.
 */
const AURA = {
  ...base,
  components: {
    badge,
    button,
    checkbox,
    chip,
    confirmdialog,
    datatable,
    dialog,
    drawer,
    iconfield,
    inputnumber,
    inputtext,
    message,
    multiselect,
    paginator,
    password,
    ripple,
    select,
    skeleton,
    textarea,
    toast,
    toggleswitch,
    tooltip,
    virtualscroller,
  },
};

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
export const UaiPreset = definePreset(AURA, {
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
