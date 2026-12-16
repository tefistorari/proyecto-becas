import { Rol } from "./rol";
import { TipoUsuario } from "./tipo-usuario";

export interface AuthResponse {
    token: string;
    nombre: string;
    apellido: string;
    email: string;
    rol: Rol;
    tipoUsuario: TipoUsuario | null;
  }
