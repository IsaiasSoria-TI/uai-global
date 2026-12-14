export type Rol = 'ESTUDIANTE' | 'ADMIN';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface Usuario {
  nombres: string;
  apellidos: string;
  email: string;
  rol: Rol;
}

export interface Sesion {
  token: string;
  expiraEn: string;
  usuario: Usuario;
}
