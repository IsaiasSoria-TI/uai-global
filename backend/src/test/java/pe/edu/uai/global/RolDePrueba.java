package pe.edu.uai.global;

import pe.edu.uai.global.auth.Rol;
import pe.edu.uai.global.auth.RolNombre;

class RolDePrueba extends Rol {

    private final RolNombre nombre;

    RolDePrueba(RolNombre nombre) {
        this.nombre = nombre;
    }

    @Override
    public RolNombre getNombre() {
        return nombre;
    }
}
