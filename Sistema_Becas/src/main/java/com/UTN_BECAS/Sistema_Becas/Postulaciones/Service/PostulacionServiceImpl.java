package com.UTN_BECAS.Sistema_Becas.Postulaciones.Service;

import com.UTN_BECAS.Sistema_Becas.Archivos.Model.TipoArchivo;
import com.UTN_BECAS.Sistema_Becas.Archivos.Repository.ArchivoRepository;
import com.UTN_BECAS.Sistema_Becas.Auth.Model.TipoUsuario;
import com.UTN_BECAS.Sistema_Becas.Auth.Model.Usuario;
import com.UTN_BECAS.Sistema_Becas.Auth.Repository.UsuarioRepository;
import com.UTN_BECAS.Sistema_Becas.Convocatorias.Model.Convocatoria;
import com.UTN_BECAS.Sistema_Becas.Convocatorias.Repository.ConvocatoriaRepository;
import com.UTN_BECAS.Sistema_Becas.Core.Exception.ConflictoException;
import com.UTN_BECAS.Sistema_Becas.Core.Exception.RecursoNoEncontradoException;
import com.UTN_BECAS.Sistema_Becas.Core.Exception.ReglaDeNegocioException;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionBaseBisUnificadoRequest;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionBinidUnificadoRequest;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionCarreraInvestigadorUnificadoRequest;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.DTO.PostulacionResponse;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Enums.CategoriaBinid;
import com.UTN_BECAS.Sistema_Becas.Convocatorias.Model.EstadoConvocatoria;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Enums.EstadoPostulacion;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Enums.TipoSolicitante;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.DatosPersonalesRequest;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.GrupoFamiliarRequest;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.MateriasACursarRequest;
import com.UTN_BECAS.Sistema_Becas.Estudiantes.DTO.MateriasARendirRequest;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Mapper.PostulacionMapper;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Model.*;
import com.UTN_BECAS.Sistema_Becas.Postulaciones.Repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PostulacionServiceImpl implements PostulacionService {

    @Autowired
    private PostulacionRepository postulacionRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private ConvocatoriaRepository convocatoriaRepository;

    @Autowired
    private PostulacionBecaBaseBisRepository baseBisRepository;

    @Autowired
    private PostulacionBecaBinidRepository binidRepository;

    @Autowired
    private PostulacionCarreraInvestigadorRepository carreraInvestigadorRepository;

    @Autowired
    private DatosPersonalesHistorialRepository datosPersonalesHistorialRepository;

    @Autowired
    private GrupoFamiliarRepository grupoFamiliarRepository;

    @Autowired
    private MateriasACursarRepository materiasACursarRepository;

    @Autowired
    private MateriasARendirRepository materiasARendirRepository;

    @Autowired
    private HistorialBecaBinidRepository historialBecaBinidRepository;

    @Autowired
    private ArchivoRepository archivoRepository;

    @Override
    @Transactional
    public PostulacionResponse postularBaseBis(Long usuarioId, PostulacionBaseBisUnificadoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        validarQueNoSeaDocente(usuario);

        Convocatoria convocatoria = convocatoriaRepository.findById(request.getConvocatoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));

        if (convocatoria.getEstado() != EstadoConvocatoria.ABIERTA) {
            throw new ReglaDeNegocioException("La convocatoria no está abierta");
        }

        if (postulacionRepository.existsByUsuarioIdAndConvocatoriaId(usuarioId, request.getConvocatoriaId())) {
            throw new ConflictoException("Ya te postulaste a esta convocatoria");
        }

        if (request.getMateriasACursar() == null || request.getMateriasACursar().isEmpty()) {
            throw new ReglaDeNegocioException("Debe cargar al menos una materia a cursar");
        }

        if (request.getMateriasARendir() == null || request.getMateriasARendir().isEmpty()) {
            throw new ReglaDeNegocioException("Debe cargar al menos una materia a rendir");
        }

        // Crear postulacion
        Postulacion postulacion = new Postulacion();
        postulacion.setUsuario(usuario);
        postulacion.setConvocatoria(convocatoria);
        postulacion.setEstado(EstadoPostulacion.BORRADOR);
        postulacionRepository.save(postulacion);

        // 2.Datos personales historial
        DatosPersonalesRequest dp = request.getDatosPersonales();
        DatosPersonalesHistorial historial = new DatosPersonalesHistorial();
        historial.setPostulacion(postulacion);
        historial.setNombre(usuario.getNombre());
        historial.setApellido(usuario.getApellido());
        historial.setDni(dp.getDni());
        historial.setFechaNacimiento(dp.getFechaNacimiento());
        historial.setGenero(dp.getGenero());
        historial.setCelular(dp.getCelular());
        historial.setDomicilioCalle(dp.getDomicilioCalle());
        historial.setDomicilioNumero(dp.getDomicilioNumero());
        historial.setDomicilioPisoDepto(dp.getDomicilioPisoDepto());
        historial.setCodigoPostal(dp.getCodigoPostal());
        historial.setLocalidad(dp.getLocalidad());
        historial.setProvincia(dp.getProvincia());
        historial.setNacionalidad(dp.getNacionalidad());
        historial.setCbuCvu(dp.getCbuCvu());
        historial.setDomicilioFamiliarDistinto(dp.getDomicilioFamiliarDistinto());
        if (Boolean.TRUE.equals(dp.getDomicilioFamiliarDistinto())) {
            historial.setDomicilioFamiliarCalle(dp.getDomicilioFamiliarCalle());
            historial.setDomicilioFamiliarNumero(dp.getDomicilioFamiliarNumero());
            historial.setDomicilioFamiliarPisoDepto(dp.getDomicilioFamiliarPisoDepto());
            historial.setDomicilioFamiliarCodigoPostal(dp.getDomicilioFamiliarCodigoPostal());
            historial.setDomicilioFamiliarLocalidad(dp.getDomicilioFamiliarLocalidad());
            historial.setDomicilioFamiliarProvincia(dp.getDomicilioFamiliarProvincia());
        }
        datosPersonalesHistorialRepository.save(historial);
        postulacion.setDatosPersonalesHistorial(historial);

        // 3.Datos especificos BASE-BIS
        PostulacionBecaBaseBis baseBis = new PostulacionBecaBaseBis();
        baseBis.setPostulacion(postulacion);
        baseBis.setTipoVivienda(request.getTipoVivienda());
        baseBis.setCondicionLaboral(request.getCondicionLaboral());
        baseBis.setCarrera(request.getCarrera());
        baseBis.setSalud(request.getSalud());
        baseBis.setTieneCondicionSalud(request.getTieneCondicionSalud());
        baseBis.setDetalleCondicionSalud(request.getDetalleCondicionSalud());
        baseBisRepository.save(baseBis);

        // 4.grupo familiar
        if (request.getGrupoFamiliar() != null) {
            for (GrupoFamiliarRequest gf : request.getGrupoFamiliar()) {
                GrupoFamiliar familiar = new GrupoFamiliar();
                familiar.setPostulacion(postulacion);
                familiar.setNombre(gf.getNombre());
                familiar.setApellido(gf.getApellido());
                familiar.setDni(gf.getDni());
                familiar.setParentesco(gf.getParentesco());
                familiar.setOcupacion(gf.getOcupacion());
                familiar.setIngreso(gf.getIngreso());
                grupoFamiliarRepository.save(familiar);
                postulacion.getGrupoFamiliar().add(familiar);
            }
        }

        // 5.Materias a cursar
        if (request.getMateriasACursar() != null) {
            for (MateriasACursarRequest mc : request.getMateriasACursar()) {
                MateriasACursar materia = new MateriasACursar();
                materia.setPostulacion(postulacion);
                materia.setNombreMateria(mc.getNombreMateria());
                materia.setNivelMateria(mc.getNivelMateria());
                materia.setRegimenMateria(mc.getRegimenMateria());
                materia.setAnioMateria(mc.getAnioMateria());
                materiasACursarRepository.save(materia);
                postulacion.getMateriasACursar().add(materia);
            }
        }

        // 6. Materias a rendir
        if (request.getMateriasARendir() != null) {
            for (MateriasARendirRequest mr : request.getMateriasARendir()) {
                MateriasARendir materia = new MateriasARendir();
                materia.setPostulacion(postulacion);
                materia.setNombreMateria(mr.getNombreMateria());
                materia.setNivelMateria(mr.getNivelMateria());
                materia.setMesMesa(mr.getMesMesa());
                materia.setAnioMesa(mr.getAnioMesa());
                materiasARendirRepository.save(materia);
                postulacion.getMateriasARendir().add(materia);
            }
        }

        return PostulacionMapper.toResponse(postulacion, baseBis);
    }

    @Override
    @Transactional
    public PostulacionResponse postularBinid(Long usuarioId, PostulacionBinidUnificadoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        validarQueNoSeaDocente(usuario);

        Convocatoria convocatoria = convocatoriaRepository.findById(request.getConvocatoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));

        if (convocatoria.getEstado() != EstadoConvocatoria.ABIERTA) {
            throw new ReglaDeNegocioException("La convocatoria no está abierta");
        }

        if (postulacionRepository.existsByUsuarioIdAndConvocatoriaId(usuarioId, request.getConvocatoriaId())) {
            throw new ConflictoException("Ya te postulaste a esta convocatoria");
        }

        if ((request.getCategoriaBinid() == CategoriaBinid.GRADUADO ||
                request.getCategoriaBinid() == CategoriaBinid.EGRESADO) &&
                request.getAnioEgreso() == null) {
            throw new ReglaDeNegocioException("El año del egreso es obligatorio para egresados y graduados");
        }

        if (request.getAnioEgreso() != null) {
            int anioActual = LocalDate.now().getYear();
            if (request.getAnioEgreso() < anioActual - 3) {
                throw new ReglaDeNegocioException("Solo pueden postularse hasta 3 años después de recibido el título");
            }
        }

        if (request.getCategoriaBinid() == CategoriaBinid.ESTUDIANTE_AVANZADO
                && request.getMateriasCursadas() == null) {
            throw new ReglaDeNegocioException("Las materias cursadas son obligatorias para estudiantes avanzados");
        }

        long renovaciones = historialBecaBinidRepository.countByUsuarioId(usuarioId);
        if (renovaciones >= 2) {
            throw new ReglaDeNegocioException("Superaste el límite de renovaciones BINID");
        }

        // 1. Crear postulacion
        Postulacion postulacion = new Postulacion();
        postulacion.setUsuario(usuario);
        postulacion.setConvocatoria(convocatoria);
        postulacion.setEstado(EstadoPostulacion.BORRADOR);
        postulacionRepository.save(postulacion);

        // 2. Datos personales historial
        DatosPersonalesRequest dp = request.getDatosPersonales();
        DatosPersonalesHistorial historial = new DatosPersonalesHistorial();
        historial.setPostulacion(postulacion);
        historial.setNombre(usuario.getNombre());
        historial.setApellido(usuario.getApellido());
        historial.setDni(dp.getDni());
        historial.setFechaNacimiento(dp.getFechaNacimiento());
        historial.setGenero(dp.getGenero());
        historial.setCelular(dp.getCelular());
        historial.setDomicilioCalle(dp.getDomicilioCalle());
        historial.setDomicilioNumero(dp.getDomicilioNumero());
        historial.setDomicilioPisoDepto(dp.getDomicilioPisoDepto());
        historial.setCodigoPostal(dp.getCodigoPostal());
        historial.setLocalidad(dp.getLocalidad());
        historial.setProvincia(dp.getProvincia());
        historial.setNacionalidad(dp.getNacionalidad());
        historial.setCbuCvu(dp.getCbuCvu());
        historial.setDomicilioFamiliarDistinto(dp.getDomicilioFamiliarDistinto());
        if (Boolean.TRUE.equals(dp.getDomicilioFamiliarDistinto())) {
            historial.setDomicilioFamiliarCalle(dp.getDomicilioFamiliarCalle());
            historial.setDomicilioFamiliarNumero(dp.getDomicilioFamiliarNumero());
            historial.setDomicilioFamiliarPisoDepto(dp.getDomicilioFamiliarPisoDepto());
            historial.setDomicilioFamiliarCodigoPostal(dp.getDomicilioFamiliarCodigoPostal());
            historial.setDomicilioFamiliarLocalidad(dp.getDomicilioFamiliarLocalidad());
            historial.setDomicilioFamiliarProvincia(dp.getDomicilioFamiliarProvincia());
        }
        datosPersonalesHistorialRepository.save(historial);
        postulacion.setDatosPersonalesHistorial(historial);

        // 3. Datos especificos BINID
        PostulacionBecaBinid binid = new PostulacionBecaBinid();
        binid.setPostulacion(postulacion);
        binid.setCategoriaBinid(request.getCategoriaBinid());
        binid.setCarreraGrado(request.getCarreraGrado());
        binid.setAnioIngreso(request.getAnioIngreso());
        binid.setAnioEgreso(request.getAnioEgreso());
        binid.setMateriasCursadas(request.getMateriasCursadas());
        binid.setPromedioConAplazos(request.getPromedioConAplazos());
        binid.setPromedioSinAplazos(request.getPromedioSinAplazos());
        binid.setPregunta(request.getPregunta());
        binid.setNombreDirectorProyecto(request.getNombreDirectorProyecto());
        binid.setApellidoDirectorProyecto(request.getApellidoDirectorProyecto());
        binid.setAccedioABecaBinidAnterior(request.getAccedioABecaBinidAnterior());
        binidRepository.save(binid);

        // 4. Guardar historial BINID
        HistorialBecaBinid historialBinid = new HistorialBecaBinid(usuario, postulacion);
        historialBecaBinidRepository.save(historialBinid);

        return PostulacionMapper.toResponse(postulacion, binid);
    }

    @Override
    @Transactional
    public PostulacionResponse postularCarreraInvestigador(Long usuarioId,
            PostulacionCarreraInvestigadorUnificadoRequest request) {
        Usuario usuario = usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));

        Convocatoria convocatoria = convocatoriaRepository.findById(request.getConvocatoriaId())
                .orElseThrow(() -> new RecursoNoEncontradoException("Convocatoria no encontrada"));

        if (convocatoria.getEstado() != EstadoConvocatoria.ABIERTA) {
            throw new ReglaDeNegocioException("La convocatoria no está abierta");
        }

        if (postulacionRepository.existsByUsuarioIdAndConvocatoriaId(usuarioId, request.getConvocatoriaId())) {
            throw new ConflictoException("Ya te postulaste a esta convocatoria");
        }

        // 1. Crear postulacion
        Postulacion postulacion = new Postulacion();
        postulacion.setUsuario(usuario);
        postulacion.setConvocatoria(convocatoria);
        postulacion.setEstado(EstadoPostulacion.BORRADOR);
        postulacionRepository.save(postulacion);

        // 2. Datos personales historial
        DatosPersonalesRequest dp = request.getDatosPersonales();
        DatosPersonalesHistorial historial = new DatosPersonalesHistorial();
        historial.setPostulacion(postulacion);
        historial.setNombre(usuario.getNombre());
        historial.setApellido(usuario.getApellido());
        historial.setDni(dp.getDni());
        historial.setFechaNacimiento(dp.getFechaNacimiento());
        historial.setGenero(dp.getGenero());
        historial.setCelular(dp.getCelular());
        historial.setDomicilioCalle(dp.getDomicilioCalle());
        historial.setDomicilioNumero(dp.getDomicilioNumero());
        historial.setDomicilioPisoDepto(dp.getDomicilioPisoDepto());
        historial.setCodigoPostal(dp.getCodigoPostal());
        historial.setLocalidad(dp.getLocalidad());
        historial.setProvincia(dp.getProvincia());
        historial.setNacionalidad(dp.getNacionalidad());
        historial.setCbuCvu(dp.getCbuCvu());
        historial.setDomicilioFamiliarDistinto(dp.getDomicilioFamiliarDistinto());
        if (Boolean.TRUE.equals(dp.getDomicilioFamiliarDistinto())) {
            historial.setDomicilioFamiliarCalle(dp.getDomicilioFamiliarCalle());
            historial.setDomicilioFamiliarNumero(dp.getDomicilioFamiliarNumero());
            historial.setDomicilioFamiliarPisoDepto(dp.getDomicilioFamiliarPisoDepto());
            historial.setDomicilioFamiliarCodigoPostal(dp.getDomicilioFamiliarCodigoPostal());
            historial.setDomicilioFamiliarLocalidad(dp.getDomicilioFamiliarLocalidad());
            historial.setDomicilioFamiliarProvincia(dp.getDomicilioFamiliarProvincia());
        }
        datosPersonalesHistorialRepository.save(historial);
        postulacion.setDatosPersonalesHistorial(historial);

        // 3. Datos especificos CarreraInvestigador
        PostulacionCarreraInvestigador carreraInvestigador = new PostulacionCarreraInvestigador();
        carreraInvestigador.setPostulacion(postulacion);
        carreraInvestigador.setCategoriaActual(request.getCategoriaActual());
        carreraInvestigador.setCategoriaSolicitada(request.getCategoriaSolicitada());
        carreraInvestigador.setMateria(request.getMateria());
        carreraInvestigador.setCarreraGrado(request.getCarreraGrado());
        TipoSolicitante tipo = request.getTipoSolicitante();

        if (usuario.getTipoUsuario() == TipoUsuario.DOCENTE) {
            tipo = TipoSolicitante.DOCENTE;
        } else if (tipo == TipoSolicitante.DOCENTE) {
            throw new ReglaDeNegocioException("Solo los docentes pueden postularse como Docente");
        }

        carreraInvestigador.setTipoSolicitante(tipo);
        carreraInvestigadorRepository.save(carreraInvestigador);

        return PostulacionMapper.toResponse(postulacion, carreraInvestigador);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostulacionResponse> listarPorUsuario(Long usuarioId) {
        return postulacionRepository.findByUsuarioId(usuarioId)
                .stream()
                .map(p -> {
                    PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionBecaBinid binid = binidRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository
                            .findByPostulacionId(p.getId()).orElse(null);

                    PostulacionResponse response;
                    if (baseBis != null)
                        response = PostulacionMapper.toResponse(p, baseBis);
                    else if (binid != null)
                        response = PostulacionMapper.toResponse(p, binid);
                    else if (carreraInvestigador != null)
                        response = PostulacionMapper.toResponse(p, carreraInvestigador);
                    else
                        response = PostulacionMapper.toResponse(p);

                    return aplicarVisibilidad(response, p);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostulacionResponse> listarTodas() {
        return postulacionRepository.findAll()
                .stream()
                .map(p -> {
                    PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionBecaBinid binid = binidRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository
                            .findByPostulacionId(p.getId()).orElse(null);
                    if (baseBis != null)
                        return PostulacionMapper.toResponse(p, baseBis);
                    if (binid != null)
                        return PostulacionMapper.toResponse(p, binid);
                    if (carreraInvestigador != null)
                        return PostulacionMapper.toResponse(p, carreraInvestigador);
                    return PostulacionMapper.toResponse(p);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostulacionResponse> listarPorEstado(EstadoPostulacion estado) {
        return postulacionRepository.findByEstado(estado)
                .stream()
                .map(p -> {
                    PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionBecaBinid binid = binidRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository
                            .findByPostulacionId(p.getId()).orElse(null);
                    if (baseBis != null)
                        return PostulacionMapper.toResponse(p, baseBis);
                    if (binid != null)
                        return PostulacionMapper.toResponse(p, binid);
                    if (carreraInvestigador != null)
                        return PostulacionMapper.toResponse(p, carreraInvestigador);
                    return PostulacionMapper.toResponse(p);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public PostulacionResponse buscarPorId(Long id, Long usuarioId, boolean esAdmin) {
        Postulacion postulacion = postulacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Postulacion no encontrada"));

        if (!esAdmin && !postulacion.getUsuario().getId().equals(usuarioId)) {
            throw new AccessDeniedException("No tenés acceso a esta postulación");
        }

        PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(id).orElse(null);
        PostulacionBecaBinid binid = binidRepository.findByPostulacionId(id).orElse(null);
        PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository.findByPostulacionId(id)
                .orElse(null);

        PostulacionResponse response;
        if (baseBis != null)
            response = PostulacionMapper.toResponse(postulacion, baseBis);
        else if (binid != null)
            response = PostulacionMapper.toResponse(postulacion, binid);
        else if (carreraInvestigador != null)
            response = PostulacionMapper.toResponse(postulacion, carreraInvestigador);
        else
            response = PostulacionMapper.toResponse(postulacion);

        return esAdmin ? response : aplicarVisibilidad(response, postulacion);
    }

    @Override
    @Transactional
    public PostulacionResponse cambiarEstado(Long id, EstadoPostulacion estado) {
        Postulacion postulacion = postulacionRepository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Postulacion no encontrada"));
        postulacion.setEstado(estado);
        postulacionRepository.save(postulacion);

        PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(id).orElse(null);
        PostulacionBecaBinid binid = binidRepository.findByPostulacionId(id).orElse(null);
        PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository.findByPostulacionId(id)
                .orElse(null);
        if (baseBis != null)
            return PostulacionMapper.toResponse(postulacion, baseBis);
        if (binid != null)
            return PostulacionMapper.toResponse(postulacion, binid);
        if (carreraInvestigador != null)
            return PostulacionMapper.toResponse(postulacion, carreraInvestigador);
        return PostulacionMapper.toResponse(postulacion);
    }

    @Override
    @Transactional
    public PostulacionResponse finalizar(Long postulacionId, Long usuarioId) {
        Postulacion postulacion = postulacionRepository.findById(postulacionId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Postulacion no encontrada"));

        if (!postulacion.getUsuario().getId().equals(usuarioId)) {
            throw new AccessDeniedException("No tenés acceso a esta postulación");
        }

        if (postulacion.getEstado() != EstadoPostulacion.BORRADOR) {
            throw new ReglaDeNegocioException("Solo se pueden finalizar postulaciones en estado BORRADOR");
        }

        List<TipoArchivo> archivosSubidos = archivoRepository.findByPostulacionId(postulacionId)
                .stream()
                .map(a -> a.getTipoArchivo())
                .collect(Collectors.toList());

        boolean esBaseBis = baseBisRepository.findByPostulacionId(postulacionId).isPresent();
        boolean esBinid = binidRepository.findByPostulacionId(postulacionId).isPresent();
        boolean esCarreraInvestigador = carreraInvestigadorRepository.findByPostulacionId(postulacionId).isPresent();

        if (esBaseBis) {
            if (!archivosSubidos.contains(TipoArchivo.DNI)) {
                throw new ReglaDeNegocioException("Falta el archivo DNI obligatorio");
            }
        }

        if (esBinid) {
            List<TipoArchivo> obligatoriosBinid = List.of(
                    TipoArchivo.DNI,
                    TipoArchivo.NOTA_AVAL_DIRECTOR,
                    TipoArchivo.CARTA_MOTIVACION,
                    TipoArchivo.ANALITICO,
                    TipoArchivo.CERTIFICADO_ALUMNO_REGULAR);

            List<TipoArchivo> faltantes = obligatoriosBinid.stream()
                    .filter(tipo -> !archivosSubidos.contains(tipo))
                    .collect(Collectors.toList());

            if (!faltantes.isEmpty()) {
                throw new ReglaDeNegocioException("Faltan los siguientes archivos obligatorios: " + faltantes);
            }
        }

        if (esCarreraInvestigador) {
            List<TipoArchivo> obligatoriosCarreraInvestigador = List.of(
                    TipoArchivo.FORMULARIO_INSCRIPCION,
                    TipoArchivo.CURRICULUM_VITAE);
            List<TipoArchivo> faltantes = obligatoriosCarreraInvestigador.stream()
                    .filter(tipo -> !archivosSubidos.contains(tipo))
                    .collect(Collectors.toList());
            if (!faltantes.isEmpty()) {
                throw new ReglaDeNegocioException("Faltan los siguientes archivos obligatorios: " + faltantes);
            }
        }

        postulacion.setFechaEnvio(LocalDateTime.now());
        postulacion.setEstado(EstadoPostulacion.PENDIENTE);
        postulacionRepository.save(postulacion);

        if (esBaseBis) {
            PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(postulacionId).orElse(null);
            return PostulacionMapper.toResponse(postulacion, baseBis);
        }

        if (esBinid) {
            PostulacionBecaBinid binid = binidRepository.findByPostulacionId(postulacionId).orElse(null);
            return PostulacionMapper.toResponse(postulacion, binid);
        }

        if (esCarreraInvestigador) {
            PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository
                    .findByPostulacionId(postulacionId).orElse(null);
            return PostulacionMapper.toResponse(postulacion, carreraInvestigador);
        }

        return PostulacionMapper.toResponse(postulacion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PostulacionResponse> listarPorConvocatoria(Long convocatoriaId) {
        if (!convocatoriaRepository.existsById(convocatoriaId)) {
            throw new RecursoNoEncontradoException("Convocatoria no encontrada");
        }

        return postulacionRepository.findByConvocatoriaId(convocatoriaId)
                .stream()
                .map(p -> {
                    PostulacionBecaBaseBis baseBis = baseBisRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionBecaBinid binid = binidRepository.findByPostulacionId(p.getId()).orElse(null);
                    PostulacionCarreraInvestigador carreraInvestigador = carreraInvestigadorRepository
                            .findByPostulacionId(p.getId()).orElse(null);
                    if (baseBis != null)
                        return PostulacionMapper.toResponse(p, baseBis);
                    if (binid != null)
                        return PostulacionMapper.toResponse(p, binid);
                    if (carreraInvestigador != null)
                        return PostulacionMapper.toResponse(p, carreraInvestigador);
                    return PostulacionMapper.toResponse(p);
                })
                .collect(Collectors.toList());
    }

    private PostulacionResponse aplicarVisibilidad(PostulacionResponse response, Postulacion postulacion) {
        boolean publicados = postulacion.getConvocatoria().isResultadosPublicados();
        EstadoPostulacion estado = postulacion.getEstado();

        boolean esResultado = estado == EstadoPostulacion.EN_REVISION
                || estado == EstadoPostulacion.ACEPTADO
                || estado == EstadoPostulacion.RECHAZADO;

        if (!publicados && esResultado) {
            response.setEstado(EstadoPostulacion.PENDIENTE);
        }
        return response;
    }

    private void validarQueNoSeaDocente(Usuario usuario) {
        if (usuario.getTipoUsuario() == TipoUsuario.DOCENTE) {
            throw new ReglaDeNegocioException(
                    "Los docentes solo pueden postularse a Carrera Investigador");
        }
    }
}
