/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioCotizacion.BO;

import adapters.CotizacionAdapter;
import adapters.EventoAdapter;
import adapters.LocalEventoAdapter;
import adapters.RecursoAdapter;
import adapters.VersionCotizacionAdapter;
import negocioCotizacion.interfaces.ICotizacionBO;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOCotizacion;
import dto.DTODetalleCotizacion;
import dto.DTOVersionCotizacion;
import java.util.List;
import java.util.ArrayList;
import dto.DTORecurso;
import dto.DTOEvento;
import dto.DTOLocalEvento;
import modelo.Cotizacion;
import modelo.Evento;
import modelo.LocalEvento;
import modelo.Recurso;
import modelo.VersionCotizacion;

/**
 *
 * @author lui
 */
public class CotizacionBO implements ICotizacionBO {

    private final AlmacenDatos almacen;

    /**
     * Inicializa el BO con el almacen indicado.
     *
     * @param almacen almacen de datos utilizado por el BO
     */
    public CotizacionBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    /**
     * Inicializa el BO con la instancia compartida del almacen.
     */
    public CotizacionBO() {
        this(AlmacenDatos.getInstance());
    }

    /**
     * Obtiene un identificador posterior a los de las cotizaciones registradas.
     *
     * @return siguiente identificador de cotizacion
     */
    @Override
    public int obtenerSiguienteIdCotizacion() {
        int nuevoID = 1;
        for (DTOCotizacion registro : almacen.getCotizaciones()) {
            nuevoID = Math.max(nuevoID, registro.getID() + 1);
        }
        return nuevoID;
    }

    /**
     * Obtiene un identificador posterior a los de las versiones registradas.
     *
     * @return siguiente identificador de version
     */
    @Override
    public int obtenerSiguienteIdVersion() {
        int nuevoID = 1;
        for (DTOVersionCotizacion registro : almacen.getVersionesCotizacion()) {
            nuevoID = Math.max(nuevoID, registro.getID() + 1);
        }
        return nuevoID;
    }

    /**
     * Obtiene un identificador posterior a los de los detalles registrados.
     *
     * @return siguiente identificador de detalle
     */
    @Override
    public int obtenerSiguienteIdDetalle() {
        int nuevoID = 1;
        for (DTODetalleCotizacion registro : almacen.getDetallesCotizacion()) {
            nuevoID = Math.max(nuevoID, registro.getID() + 1);
        }
        return nuevoID;
    }

    /**
     * Busca un recurso por nombre sin distinguir mayusculas y detecta coincidencias duplicadas.
     *
     * @param nombre nombre del recurso o servicio
     * @return recurso encontrado o null si no existe
     */
    @Override
    public DTORecurso consultarRecursoPorNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
                throw new IllegalArgumentException("El nombre del recurso no es válido.");
            }

            DTORecurso encontrado = null;

            for (DTORecurso recursoDTO : almacen.getRecursos()) {
                Recurso recurso = RecursoAdapter.toDomain(recursoDTO);

                if (recurso.nombre() != null
                        && recurso.nombre().trim().equalsIgnoreCase(nombre.trim())) {
                    if (encontrado != null) {
                        throw new IllegalStateException(
                                "Existen varios recursos con el nombre: " + nombre
                        );
                    }
                    encontrado = RecursoAdapter.toDTO(recurso);
                }
            }

            return encontrado;
    }

    /**
     * Consulta un recurso del catalogo por su identificador.
     *
     * @param idRecurso identificador del recurso
     * @return recurso encontrado o null si no existe
     */
    @Override
    public DTORecurso consultarRecurso(int idRecurso) {
        for (DTORecurso recursoDTO : almacen.getRecursos()) {
            Recurso recurso = RecursoAdapter.toDomain(recursoDTO);

            if (recurso.id() == idRecurso) {
                return RecursoAdapter.toDTO(recurso);
            }
        }
        return null;
    }

    /**
     * Consulta el evento asociado por su identificador.
     *
     * @param idEvento identificador del evento
     * @return evento encontrado o null si no existe
     */
    @Override
    public DTOEvento consultarEvento(int idEvento) {
        for (DTOEvento eventoDTO : almacen.getEventos()) {
            Evento evento = EventoAdapter.toDomain(eventoDTO);
            if (evento.id() == idEvento) {
                return EventoAdapter.toDTO(evento);
            }
        }
        return null;
    }

    /**
     * Consulta un local del catalogo por su identificador.
     *
     * @param idLocal identificador del local
     * @return local encontrado o null si no existe
     */
    @Override
    public DTOLocalEvento consultarLocal(int idLocal) {
        for (DTOLocalEvento localDTO : almacen.getLocalesEvento()) {
            LocalEvento local = LocalEventoAdapter.toDomain(localDTO);

            if (local.id() == idLocal) {
                return LocalEventoAdapter.toDTO(local);
            }
        }
        return null;
    }

    /**
     * Registra una cotizacion evitando identificadores y propuestas duplicados.
     *
     * @param cotizacion cotizacion a procesar
     * @return cotizacion registrada
     */
    @Override
    public DTOCotizacion guardar(DTOCotizacion cotizacion) {
        if (cotizacion == null || cotizacion.getID() <= 0) {
            throw new IllegalArgumentException("La cotizacion debe tener un ID valido.");
        }

        Cotizacion cotizacionDominio =
                CotizacionAdapter.toDomain(cotizacion);

        if (cotizacionDominio.idPropuesta() <= 0) {
            throw new IllegalArgumentException("La cotizacion debe tener una propuesta valida.");
        }

        if (consultar(cotizacionDominio.id()) != null) {
            throw new IllegalArgumentException("Ya existe una cotizacion con ese ID.");
        }

        if (consultarPorPropuesta(cotizacionDominio.idPropuesta()) != null) {
            throw new IllegalArgumentException("Ya existe una cotizacion para esta propuesta.");
        }

        DTOCotizacion cotizacionAdaptada = CotizacionAdapter.toDTO(cotizacionDominio);

        almacen.registrarCotizacion(cotizacionAdaptada);
        return cotizacionAdaptada;
    }

    /**
     * Consulta una cotizacion por su identificador.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return cotizacion encontrada o null si no existe
     */
    @Override
    public DTOCotizacion consultar(int idCotizacion) {
        for (DTOCotizacion cotizacionDTO : almacen.getCotizaciones()) {
            Cotizacion cotizacion = CotizacionAdapter.toDomain(cotizacionDTO);

            if (cotizacion.id() == idCotizacion) {
                return CotizacionAdapter.toDTO(cotizacion);
            }
        }
        return null;
    }

    /**
     * Consulta la cotizacion asociada a una propuesta.
     *
     * @param idPropuesta identificador de la propuesta
     * @return cotizacion asociada o null si no existe
     */
    @Override
    public DTOCotizacion consultarPorPropuesta(int idPropuesta) {
        if (idPropuesta <= 0) {
            throw new IllegalArgumentException(
                    "El ID de la propuesta debe ser mayor que cero."
            );
        }

        for (DTOCotizacion cotizacionDTO : almacen.getCotizaciones()) {
            Cotizacion cotizacion = CotizacionAdapter.toDomain(cotizacionDTO);

            if (cotizacion.idPropuesta() == idPropuesta) {
                return CotizacionAdapter.toDTO(cotizacion);
            }
        }

        return null;
    }

    /**
     * Actualiza los datos de una cotizacion existente sin duplicar su asociacion con una propuesta.
     *
     * @param cotizacion cotizacion a procesar
     */
    @Override
    public void actualizar(DTOCotizacion cotizacion) {
        if (cotizacion == null) {
            throw new IllegalArgumentException("La cotizacion no puede ser nula.");
        }

        DTOCotizacion existente = consultar(cotizacion.getID());

        if (existente == null) {
            throw new IllegalArgumentException("La cotizacion no existe.");
        }

        if (cotizacion.getIdPropuesta() <= 0) {
            throw new IllegalArgumentException("La propuesta debe tener un ID valido.");
        }

        DTOCotizacion asociada =
                consultarPorPropuesta(cotizacion.getIdPropuesta());

        if (asociada != null && asociada.getID() != cotizacion.getID()) {
            throw new IllegalArgumentException(
                    "La propuesta ya tiene otra cotizacion asociada."
            );
        }

        Cotizacion cotizacionDominio = CotizacionAdapter.toDomain(cotizacion);

        existente.setFecha(cotizacionDominio.fecha());
        existente.setEstadoGeneral(cotizacionDominio.estado());
        existente.setReglaDescuento(cotizacionDominio.reglaDescuento());
        existente.setIdPropuesta(cotizacionDominio.idPropuesta());
    }

    /**
     * Registra una version con una cotizacion existente y un numero de version no repetido.
     *
     * @param version version de cotizacion
     * @return version registrada
     */
    @Override
    public DTOVersionCotizacion guardarVersion(DTOVersionCotizacion version) {
        if (version == null || version.getID() <= 0) {
            throw new IllegalArgumentException("La version debe tener un ID valido.");
        }

        VersionCotizacion versionDominio =
                VersionCotizacionAdapter.toDomain(version);

        if (versionDominio.idCotizacion() <= 0
                || consultar(versionDominio.idCotizacion()) == null) {
            throw new IllegalArgumentException("La cotizacion asociada no existe.");
        }

        if (versionDominio.numero() <= 0) {
            throw new IllegalArgumentException(
                    "El numero de version debe ser mayor que cero."
            );
        }

        if (consultarVersion(versionDominio.id()) != null) {
            throw new IllegalArgumentException(
                    "Ya existe una version con ese ID."
            );
        }

        for (DTOVersionCotizacion existenteDTO
                : almacen.getVersionesCotizacion()) {
            VersionCotizacion existente = VersionCotizacionAdapter.toDomain(existenteDTO);

            if (existente.idCotizacion() == versionDominio.idCotizacion()
                    && existente.numero() == versionDominio.numero()) {
                throw new IllegalArgumentException(
                        "Ya existe ese numero de version para la cotizacion."
                );
            }
        }

        DTOVersionCotizacion versionAdaptada =
                VersionCotizacionAdapter.toDTO(versionDominio);

        almacen.registrarVersionCotizacion(versionAdaptada);
        return versionAdaptada;
    }

    /**
     * Consulta una version por su identificador.
     *
     * @param idVersion identificador de la version
     * @return version encontrada o null si no existe
     */
    @Override
    public DTOVersionCotizacion consultarVersion(int idVersion) {
        for (DTOVersionCotizacion version : almacen.getVersionesCotizacion()) {
            if (version.getID() == idVersion) {
                return version;
            }
        }

        return null;
    }

    /**
     * Registra un detalle validando su version asociada y sus datos.
     *
     * @param detalle detalle de la cotizacion
     * @return detalle registrado
     */
    @Override
    public DTODetalleCotizacion guardarDetalle(DTODetalleCotizacion detalle) {
        if (detalle == null || detalle.getID() <= 0) {
            throw new IllegalArgumentException("El detalle debe tener un ID valido.");
        }

        if (detalle.getIdVersion() <= 0 || consultarVersion(detalle.getIdVersion()) == null) {
            throw new IllegalArgumentException("La version asociada al detalle no existe.");
        }

        if (detalle.getHorarioFases() == null || detalle.getInventario() == null || detalle.getInventario().isEmpty()) {
            throw new IllegalArgumentException("El detalle debe tener horario e inventario.");
        }

        if (!Float.isFinite(detalle.getImporte()) || detalle.getImporte() < 0) {
            throw new IllegalArgumentException("El importe del detalle no es valido.");
        }

        for (DTODetalleCotizacion existente : almacen.getDetallesCotizacion()) {
            if (existente.getID() == detalle.getID()) {
                throw new IllegalArgumentException("Ya existe un detalle con ese ID.");
            }
        }

        almacen.getDetallesCotizacion().add(detalle);
        return detalle;
    }

    /**
     * Recupera los detalles registrados para una version.
     *
     * @param idVersion identificador de la version
     * @return lista de detalles de la version
     */
    @Override
    public List<DTODetalleCotizacion> consultarDetallesVersion(int idVersion) {
        List<DTODetalleCotizacion> detalles = new ArrayList<>();

        for (DTODetalleCotizacion detalle : almacen.getDetallesCotizacion()) {
            if (detalle.getIdVersion() == idVersion) {
                detalles.add(detalle);
            }
        }

        return detalles;
    }

    /**
     * Revierte el registro incompleto de la ultima version pendiente y, cuando corresponde, de la cotizacion nueva.
     *
     * @param idCotizacion identificador de la cotizacion
     * @param idVersion identificador de la version
     * @param cotizacionNueva indica si tambien se registro una cotizacion nueva
     */
    @Override
    public void revertirCreacionVersion(int idCotizacion, int idVersion, boolean cotizacionNueva) {
        DTOCotizacion cotizacion = consultar(idCotizacion);
        String estado = cotizacion == null ? null : cotizacion.getEstadoGeneral();
        if (!"Pendiente".equalsIgnoreCase(estado) && !"Solicitud de modificación".equalsIgnoreCase(estado)
                && !"Solicitud de modificacion".equalsIgnoreCase(estado)) {
            throw new IllegalStateException("No se puede revertir una cotización cerrada o inexistente.");
        }

        // Solo se elimina la última versión si quedó pendiente y su registro no se completó.
        if (idVersion > 0) {
            DTOVersionCotizacion version = consultarVersion(idVersion);

            if (version != null) {
                if (version.getIdCotizacion() != idCotizacion || !"Pendiente".equalsIgnoreCase(version.getEstado())) {
                    throw new IllegalStateException("La versión no se puede revertir.");
                }

                for (DTOVersionCotizacion registrada : almacen.getVersionesCotizacion()) {
                    if (registrada.getIdCotizacion() == idCotizacion && registrada.getNumero() > version.getNumero()) {
                        throw new IllegalStateException("Solo se puede revertir la última versión.");
                    }
                }

                almacen.getDetallesCotizacion().removeIf(detalle -> detalle.getIdVersion() == idVersion);
                almacen.getVersionesCotizacion().remove(version);
            }
        }

        if (cotizacionNueva) {
            for (DTOVersionCotizacion registrada : almacen.getVersionesCotizacion()) {
                if (registrada.getIdCotizacion() == idCotizacion) {
                    throw new IllegalStateException("La cotización todavía tiene versiones registradas.");
                }
            }

            almacen.getCotizaciones().remove(cotizacion);
        }
    }

    /**
     * Recupera las versiones de una cotizacion en orden ascendente de numero.
     *
     * @param idCotizacion identificador de la cotizacion
     * @return lista de versiones ordenadas
     */
    @Override
    public List<DTOVersionCotizacion> consultarVersionesCotizacion(int idCotizacion) {
        if (consultar(idCotizacion) == null) {
            throw new IllegalArgumentException("La cotizacion indicada no existe.");
        }

        List<DTOVersionCotizacion> versiones = new ArrayList<>();

        for (DTOVersionCotizacion version : almacen.getVersionesCotizacion()) {
            if (version.getIdCotizacion() == idCotizacion) {
                versiones.add(version);
            }
        }

        // Ordena las versiones de menor a mayor para recuperar la última desde el gestor.
        versiones.sort((v1, v2) -> Integer.compare(v1.getNumero(), v2.getNumero()));
        return versiones;
    }
}
