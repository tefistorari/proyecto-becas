package com.UTN_BECAS.Sistema_Becas.Postulaciones.Mapper;

import com.UTN_BECAS.Sistema_Becas.Auth.Mapper.UsuarioMapper;
import com.UTN_BECAS.Sistema_Becas.Convocatorias.Mapper.ConvocatoriaMapper;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.DatosPersonalesHistorialResponse;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.GrupoFamiliarResponse;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.MateriasACursarResponse;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.MateriasARendirResponse;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionCarreraInvestigadorResponse;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Model.*;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionBecaBaseBisResponse;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionBecaBinidResponse;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionResponse;

import java.util.List;
import java.util.stream.Collectors;

public class PostulacionMapper {

    public static PostulacionResponse toResponse(Postulacion postulacion, PostulacionBecaBaseBis baseBis) {
        PostulacionResponse response = toResponse(postulacion);
        if (baseBis != null) {
            PostulacionBecaBaseBisResponse baseBisResponse = new PostulacionBecaBaseBisResponse();
            baseBisResponse.setTipoVivienda(baseBis.getTipoVivienda());
            baseBisResponse.setCondicionLaboral(baseBis.getCondicionLaboral());
            baseBisResponse.setCarrera(baseBis.getCarrera());
            baseBisResponse.setSalud(baseBis.getSalud());
            baseBisResponse.setTieneCondicionSalud(baseBis.isTieneCondicionSalud());
            baseBisResponse.setDetalleCondicionSalud(baseBis.getDetalleCondicionSalud());
            response.setBecaBaseBis(baseBisResponse);
        }
        return response;
    }

    public static PostulacionResponse toResponse(Postulacion postulacion, PostulacionBecaBinid binid) {
        PostulacionResponse response = toResponse(postulacion);
        if (binid != null) {
            PostulacionBecaBinidResponse binidResponse = new PostulacionBecaBinidResponse();
            binidResponse.setCategoriaBinid(binid.getCategoriaBinid());
            binidResponse.setCarreraGrado(binid.getCarreraGrado());
            binidResponse.setAnioIngreso(binid.getAnioIngreso());
            binidResponse.setAnioEgreso(binid.getAnioEgreso());
            binidResponse.setMateriasCursadas(binid.getMateriasCursadas());
            binidResponse.setPromedioConAplazos(binid.getPromedioConAplazos());
            binidResponse.setPromedioSinAplazos(binid.getPromedioSinAplazos());
            binidResponse.setPregunta(binid.getPregunta());
            binidResponse.setNombreDirectorProyecto(binid.getNombreDirectorProyecto());
            binidResponse.setApellidoDirectorProyecto(binid.getApellidoDirectorProyecto());
            binidResponse.setAccedioABecaBinidAnterior(binid.isAccedioABecaBinidAnterior());
            response.setBecaBinid(binidResponse);
        }
        return response;
    }

    public static PostulacionResponse toResponse(Postulacion postulacion, PostulacionCarreraInvestigador carreraInvestigador) {
        PostulacionResponse response = toResponse(postulacion);
        if (carreraInvestigador != null) {
            PostulacionCarreraInvestigadorResponse carreraResponse = new PostulacionCarreraInvestigadorResponse();
            carreraResponse.setCategoriaActual(carreraInvestigador.getCategoriaActual());
            carreraResponse.setCategoriaSolicitada(carreraInvestigador.getCategoriaSolicitada());
            carreraResponse.setMateria(carreraInvestigador.getMateria());
            carreraResponse.setCarreraGrado(carreraInvestigador.getCarreraGrado());
            carreraResponse.setTipoSolicitante(carreraInvestigador.getTipoSolicitante());
            response.setBecaCarreraInvestigador(carreraResponse);
        }
        return response;
    }

    public static PostulacionResponse toResponse(Postulacion postulacion) {
        PostulacionResponse response = new PostulacionResponse();
        response.setId(postulacion.getId());
        response.setFechaEnvio(postulacion.getFechaEnvio());
        response.setEstado(postulacion.getEstado());
        response.setConvocatoria(ConvocatoriaMapper.toResponse(postulacion.getConvocatoria()));
        response.setUsuario(UsuarioMapper.toResponse(postulacion.getUsuario()));

        // Datos personales historial
        if (postulacion.getDatosPersonalesHistorial() != null) {
            DatosPersonalesHistorial dp = postulacion.getDatosPersonalesHistorial();
            DatosPersonalesHistorialResponse dpResponse = new DatosPersonalesHistorialResponse();
            dpResponse.setId(dp.getId());
            dpResponse.setNombre(dp.getNombre());
            dpResponse.setApellido(dp.getApellido());
            dpResponse.setDni(dp.getDni());
            dpResponse.setFechaNacimiento(dp.getFechaNacimiento());
            dpResponse.setGenero(dp.getGenero());
            dpResponse.setCelular(dp.getCelular());
            dpResponse.setDomicilioCalle(dp.getDomicilioCalle());
            dpResponse.setDomicilioNumero(dp.getDomicilioNumero());
            dpResponse.setDomicilioPisoDepto(dp.getDomicilioPisoDepto());
            dpResponse.setCodigoPostal(dp.getCodigoPostal());
            dpResponse.setLocalidad(dp.getLocalidad());
            dpResponse.setProvincia(dp.getProvincia());
            dpResponse.setNacionalidad(dp.getNacionalidad());
            dpResponse.setCbuCvu(dp.getCbuCvu());
            dpResponse.setDomicilioFamiliarDistinto(dp.isDomicilioFamiliarDistinto());
            dpResponse.setDomicilioFamiliarCalle(dp.getDomicilioFamiliarCalle());
            dpResponse.setDomicilioFamiliarNumero(dp.getDomicilioFamiliarNumero());
            dpResponse.setDomicilioFamiliarPisoDepto(dp.getDomicilioFamiliarPisoDepto());
            dpResponse.setDomicilioFamiliarCodigoPostal(dp.getDomicilioFamiliarCodigoPostal());
            dpResponse.setDomicilioFamiliarLocalidad(dp.getDomicilioFamiliarLocalidad());
            dpResponse.setDomicilioFamiliarProvincia(dp.getDomicilioFamiliarProvincia());
            response.setDatosPersonalesHistorial(dpResponse);
        }

        // Grupo familiar
        if (postulacion.getGrupoFamiliar() != null) {
            List<GrupoFamiliarResponse> grupoFamiliarResponse = postulacion.getGrupoFamiliar()
                    .stream()
                    .map(gf -> {
                        GrupoFamiliarResponse gfResponse = new GrupoFamiliarResponse();
                        gfResponse.setId(gf.getId());
                        gfResponse.setNombre(gf.getNombre());
                        gfResponse.setApellido(gf.getApellido());
                        gfResponse.setDni(gf.getDni());
                        gfResponse.setParentesco(gf.getParentesco());
                        gfResponse.setOcupacion(gf.getOcupacion());
                        gfResponse.setIngreso(gf.getIngreso());
                        return gfResponse;
                    })
                    .collect(Collectors.toList());
            response.setGrupoFamiliar(grupoFamiliarResponse);
        }

        // Materias a cursar
        if (postulacion.getMateriasACursar() != null) {
            List<MateriasACursarResponse> materiasACursarResponse = postulacion.getMateriasACursar()
                    .stream()
                    .map(mc -> {
                        MateriasACursarResponse mcResponse = new MateriasACursarResponse();
                        mcResponse.setId(mc.getId());
                        mcResponse.setNombreMateria(mc.getNombreMateria());
                        mcResponse.setNivelMateria(mc.getNivelMateria());
                        mcResponse.setRegimenMateria(mc.getRegimenMateria());
                        mcResponse.setAnioMateria(mc.getAnioMateria());
                        return mcResponse;
                    })
                    .collect(Collectors.toList());
            response.setMateriasACursar(materiasACursarResponse);
        }

        // Materias a rendir
        if (postulacion.getMateriasARendir() != null) {
            List<MateriasARendirResponse> materiasARendirResponse = postulacion.getMateriasARendir()
                    .stream()
                    .map(mr -> {
                        MateriasARendirResponse mrResponse = new MateriasARendirResponse();
                        mrResponse.setId(mr.getId());
                        mrResponse.setNombreMateria(mr.getNombreMateria());
                        mrResponse.setNivelMateria(mr.getNivelMateria());
                        mrResponse.setMesMesa(mr.getMesMesa());
                        mrResponse.setAnioMesa(mr.getAnioMesa());
                        return mrResponse;
                    })
                    .collect(Collectors.toList());
            response.setMateriasARendir(materiasARendirResponse);
        }

        return response;
    }
}