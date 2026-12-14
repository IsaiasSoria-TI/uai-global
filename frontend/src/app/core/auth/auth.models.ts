export type Rol = 'ESTUDIANTE' | 'ADMIN';
export type Nivel = 'PREGRADO' | 'POSGRADO';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface Usuario {
  nombres: string;
  apellidos: string;
  email: string;
  rol: Rol;
  claveTemporal: boolean;
}

export interface Sesion {
  token: string;
  expiraEn: string;
  usuario: Usuario;
}

export interface Registro {
  nombres: string;
  apellidos: string;
  email: string;
  password: string;
  confirmacion: string;
  sedeId: number;
  carreraId: number;
  nivel: Nivel;
  ciclo: number;
}

export interface Perfil {
  nombres: string;
  apellidos: string;
  email: string;
  rol: Rol;
  sede: string | null;
  carrera: string | null;
  nivel: Nivel | null;
  ciclo: number | null;
  claveTemporal: boolean;
}

export const NIVELES: { label: string; value: Nivel }[] = [
  { label: 'Pregrado', value: 'PREGRADO' },
  { label: 'Posgrado', value: 'POSGRADO' },
];
