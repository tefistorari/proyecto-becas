export enum TipoSolicitante {
    DOCENTE = 'DOCENTE',
    ESTUDIANTE = 'ESTUDIANTE',
    GRADUADO = 'GRADUADO'
}

export const TipoSolicitanteDescripcion: Record<TipoSolicitante, string> = {
    [TipoSolicitante.DOCENTE]: 'Docente',
    [TipoSolicitante.ESTUDIANTE]: 'Estudiante',
    [TipoSolicitante.GRADUADO]: 'Graduado'
};
