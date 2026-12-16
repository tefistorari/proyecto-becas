import { Rol } from "./rol";
import { TipoUsuario } from "./tipo-usuario";

export interface UsuarioResponse {
    id: number;
    nombre: string;
    apellido: string;
    email: string;
    rol: Rol;
    tipoUsuario: TipoUsuario | null;
}
