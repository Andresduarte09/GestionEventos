/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.EquipoAdapter;
import adapters.PersonalAdapter;
import adapters.ServicioAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import subsistemaInfraestructura.fachada.FachadaInfraestructura;
import subsistemaInfraestructura.interfaces.ISubsistemaInfraestructura;
import subsistemaInfraestructura.excepciones.InfraestructuraException;
import interfaces.IConfigPropuestaBO;
import dto.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import modelo.Equipo;
import modelo.Personal;
import modelo.Servicio;

/**
 * Clase encargada de consultar los recursos disponibles y verificar
 * su disponibilidad para la configuración de propuestas.
 * También normaliza los cambios y valida los horarios.
 * @author Andre
 */
public class ConfigPropuestaBO implements IConfigPropuestaBO {
    private static ConfigPropuestaBO instancia;
    private final AlmacenDatos almacen;
    private final ISubsistemaInfraestructura proveedorExterno;

    /**
     * Constructor privado de ConfigPropuestaBO.
     * @param almacen Almacén de datos del sistema.
     * @param proveedorExterno Subsistema de infraestructura.
     */
    private ConfigPropuestaBO(AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {
        this.almacen = almacen;
        this.proveedorExterno = proveedorExterno;
    }

    /**
    * Obtiene la instancia única de ConfigPropuestaBO.
    * @return Instancia de ConfigPropuestaBO.
    */
   public static synchronized ConfigPropuestaBO getInstance() {
       if (instancia == null) {
           instancia = new ConfigPropuestaBO(AlmacenDatos.getInstance(), FachadaInfraestructura.getInstance());
       }
       return instancia;
   }
    /**
     * Consulta los servicios disponibles en el almacén.
     * @return Lista de servicios disponibles.
     */
    @Override
    public List<DTOServicio> consultarServicios() {
        List<DTOServicio> resultado = new ArrayList<>();
        for (DTOServicio servicio : almacen.getServicios()) {
            resultado.add(copiarServicio(servicio));
        }
        return resultado;
    }

    /**
     * Consulta los equipos internos y externos disponibles.
     * @return Lista de equipos disponibles.
     */
    @Override
    public List<DTOEquipo> consultarEquipos() {
        List<DTOEquipo> equipos = new ArrayList<>();
        for (DTOEquipo equipo : almacen.getEquipos()) {
            equipos.add(copiarEquipo(equipo));
        }
        equipos.addAll(consultarEquiposExternos());
        return equipos;
    }

    /**
     * Consulta los inventarios disponibles en el almacén.
     * @return Lista de inventarios disponibles.
     */
    @Override
    public List<DTOInventario> consultarInventarios() {
        List<DTOInventario> resultado = new ArrayList<>();
        for (DTOInventario inventario : almacen.getInventario()) {
            DTOInventario copia = new DTOInventario();
            copia.setDisponibilidad(inventario.getDisponibilidad());
            for (DTOEquipo equipo : inventario.getEquipos()) {
                copia.getEquipos().add(copiarEquipo(equipo));
            }
            for (DTOServicio servicio : inventario.getServicios()) {
                copia.getServicios().add(copiarServicio(servicio));
            }
            for (DTOPersonal personal : inventario.getPersonal()) {
                copia.getPersonal().add(copiarPersonal(personal));
            }
            resultado.add(copia);
        }
        return resultado;
    }

    /**
     * Consulta los equipos mediante el subsistema de infraestructura.
     * @return Lista de equipos del proveedor externo.
     * @throws IllegalStateException Si ocurre un error en la consulta
     * o existen identificadores duplicados.
     */
    @Override
    public List<DTOEquipo> consultarEquiposExternos() {
        List<DTOEquipo> resultado = new ArrayList<>();
        Set<Integer> ids = new HashSet<>();
        for (DTOEquipo equipo : almacen.getEquipos()) {
            ids.add(equipo.getIdEquipo());
        }
        try {
            for (DTOEquipo externo : proveedorExterno.consultarEquipos()) {
                if (!ids.add(externo.getIdEquipo())) {
                    throw new IllegalStateException("ID de equipo duplicado: " + externo.getIdEquipo());
                }
                resultado.add(copiarEquipo(externo));
            }
        } catch (InfraestructuraException ex) {
            throw new IllegalStateException("No fue posible consultar el proveedor externo: " + ex.getMessage(), ex);
        }
        return resultado;
    }

    /**
     * Busca equipos externos cuyo nombre coincida con el texto recibido.
     * @param texto Texto utilizado para realizar la búsqueda.
     * @return Lista de equipos encontrados.
     */
    @Override
    public List<DTOEquipo> buscarEquiposExternos(String texto) {
        List<DTOEquipo> resultado = new ArrayList<>();
        String filtro = texto == null ? "" : texto.trim().toLowerCase();
        for (DTOEquipo equipo : consultarEquiposExternos()) {
            if (equipo.getNombre() != null && equipo.getNombre().toLowerCase().contains(filtro)) {
                resultado.add(equipo);
            }
        }
        return resultado;
    }

    /**
     * Consulta el personal operativo disponible.
     * @return Lista de personal disponible.
     */
    @Override
    public List<DTOPersonal> consultarPersonal() {
        List<DTOPersonal> resultado = new ArrayList<>();
        for (DTOPersonal personal : almacen.getPersonal()) {
            resultado.add(copiarPersonal(personal));
        }
        return resultado;
    }

    /**
     * Verifica la existencia y disponibilidad de los recursos seleccionados.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos son válidos y están disponibles,
     * false en caso contrario.
     */
    @Override
    public boolean verificarDisponibilidad(DTOInventario seleccion) {
        if (seleccion == null) {
            return false;
        }
        if (seleccion.getServicios() != null) {
            Set<Integer> ids = new HashSet<>();
            for (DTOServicio solicitado : seleccion.getServicios()) {
                if (solicitado == null || !ids.add(solicitado.getIdServicio())
                        || consultarServicios().stream().noneMatch(s -> s.getIdServicio() == solicitado.getIdServicio())) {
                    return false;
                }
            }
        }
        if (seleccion.getEquipos() != null && !seleccion.getEquipos().isEmpty()) {
            List<DTOEquipo> equipos = consultarEquipos();
            Set<Integer> ids = new HashSet<>();
            for (DTOEquipo solicitado : seleccion.getEquipos()) {
                if (solicitado == null || !ids.add(solicitado.getIdEquipo())
                        || solicitado.getCantidadSeleccionada() < 0
                        || equipos.stream().noneMatch(e -> e.getIdEquipo() == solicitado.getIdEquipo()
                        && e.getDisponibilidad() >= solicitado.getCantidadSeleccionada())) {
                    return false;
                }
            }
        }
        if (seleccion.getPersonal() != null) {
            Set<Integer> ids = new HashSet<>();
            for (DTOPersonal solicitado : seleccion.getPersonal()) {
                if (solicitado == null || !ids.add(solicitado.getIdEspecialidad())
                        || solicitado.getCantidad() < 0
                        || consultarPersonal().stream().noneMatch(p -> p.getIdEspecialidad() == solicitado.getIdEspecialidad())) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Normaliza los cambios utilizando los datos del catálogo y conserva
     * los recursos que no fueron modificados.
     * @param cambios Inventario con los cambios solicitados.
     * @param anterior Inventario con la selección anterior.
     * @return Inventario con los cambios normalizados.
     */
    @Override
    public DTOInventario normalizarCambios(DTOInventario cambios, DTOInventario anterior) {
        DTOInventario normalizados = new DTOInventario();
        if (cambios.getServicios() != null) {
            for (DTOServicio servicio : consultarServicios()) {
                for (DTOServicio cambio : cambios.getServicios()) {
                    if (servicio.getIdServicio() == cambio.getIdServicio()) {
                        servicio.setSeleccionado(cambio.isSeleccionado());
                        normalizados.getServicios().add(servicio);
                    }
                }
            }
        }
        if (cambios.getEquipos() != null && !cambios.getEquipos().isEmpty()) {
            for (DTOEquipo equipo : consultarEquipos()) {
                for (DTOEquipo cambio : cambios.getEquipos()) {
                    if (equipo.getIdEquipo() == cambio.getIdEquipo()) {
                        equipo.setCantidadSeleccionada(cambio.getCantidadSeleccionada());
                        normalizados.getEquipos().add(equipo);
                    }
                }
            }
        }
        if (cambios.getPersonal() != null) {
            for (DTOPersonal personal : consultarPersonal()) {
                for (DTOPersonal cambio : cambios.getPersonal()) {
                    if (personal.getIdEspecialidad() == cambio.getIdEspecialidad()) {
                        personal.setCantidad(cambio.getCantidad());
                        normalizados.getPersonal().add(personal);
                    }
                }
            }
        }
        // Conserva los recursos que no fueron modificados.
        for (DTOServicio servicio : anterior.getServicios()) {
            if (normalizados.getServicios().stream().noneMatch(s -> s.getIdServicio() == servicio.getIdServicio())) {
                normalizados.getServicios().add(servicio);
            }
        }
        for (DTOEquipo equipo : anterior.getEquipos()) {
            if (normalizados.getEquipos().stream().noneMatch(e -> e.getIdEquipo() == equipo.getIdEquipo())) {
                normalizados.getEquipos().add(equipo);
            }
        }
        for (DTOPersonal personal : anterior.getPersonal()) {
            if (normalizados.getPersonal().stream().noneMatch(p -> p.getIdEspecialidad() == personal.getIdEspecialidad())) {
                normalizados.getPersonal().add(personal);
            }
        }
        return normalizados;
    }

    /**
     * Aplica las cantidades seleccionadas a los equipos consultados.
     * @param equipos Lista de equipos consultados.
     * @param seleccion Inventario con los recursos seleccionados.
     * @return Lista de equipos con sus cantidades seleccionadas.
     */
    @Override
    public List<DTOEquipo> aplicarSeleccionEquipos(List<DTOEquipo> equipos, DTOInventario seleccion) {
        for (DTOEquipo equipo : equipos) {
            for (DTOEquipo elegido : seleccion.getEquipos()) {
                if (equipo.getIdEquipo() == elegido.getIdEquipo()) {
                    equipo.setCantidadSeleccionada(elegido.getCantidadSeleccionada());
                }
            }
        }
        return equipos;
    }

    /**
     * Valida los horarios de montaje y desmontaje considerando
     * las horas requeridas por el personal y los cambios de día.
     * @param horarioMontaje Horario de inicio del montaje.
     * @param horarioDesmontaje Horario de finalización del desmontaje.
     * @param eventoActual Evento con su fecha y horarios.
     * @param seleccion Inventario con los recursos seleccionados.
     * @throws IllegalArgumentException Si los horarios son incorrectos.
     * @throws IllegalStateException Si no se encuentran los horarios del evento.
     */
    @Override
    public void validarHorario(String horarioMontaje, String horarioDesmontaje, DTOEvento eventoActual, DTOInventario seleccion) {
        if (horarioMontaje == null || horarioMontaje.isBlank()
                || horarioDesmontaje == null || horarioDesmontaje.isBlank()) {
            throw new IllegalArgumentException("Debes ingresar ambos horarios.");
        }
        LocalTime montaje;
        LocalTime desmontaje;
        try {
            montaje = LocalTime.parse(horarioMontaje.trim());
            desmontaje = LocalTime.parse(horarioDesmontaje.trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException("Los horarios deben tener formato HH:mm.");
        }
        if (eventoActual == null || eventoActual.getFechaEvento() == null
                || eventoActual.getHoraInicio() == null || eventoActual.getHoraFin() == null) {
            throw new IllegalStateException("No se encontraron los horarios del evento.");
        }
        int maxHorasMontaje = 0;
        int maxHorasDesmontaje = 0;
        for (DTOPersonal personal : seleccion.getPersonal()) {
            if (personal.getCantidad() > 0) {
                maxHorasMontaje = Math.max(maxHorasMontaje, personal.getHorasMontaje());
                maxHorasDesmontaje = Math.max(maxHorasDesmontaje, personal.getHorasDesmontaje());
            }
        }
        LocalDateTime inicioEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraInicio());
        LocalDateTime finEvento = LocalDateTime.of(eventoActual.getFechaEvento(), eventoActual.getHoraFin());
        // Considera eventos que terminan al día siguiente.
        if (finEvento.isBefore(inicioEvento)) {
            finEvento = finEvento.plusDays(1);
        }
        LocalDateTime fechaMontaje = LocalDateTime.of(inicioEvento.toLocalDate(), montaje);
        LocalDateTime fechaDesmontaje = LocalDateTime.of(finEvento.toLocalDate(), desmontaje);
        LocalDateTime horaMaximaMontaje = inicioEvento.minusHours(maxHorasMontaje);
        LocalDateTime horaMinimaDesmontaje = finEvento.plusHours(maxHorasDesmontaje);
        // Considera montajes realizados el día anterior.
        if (horaMaximaMontaje.toLocalDate().isBefore(inicioEvento.toLocalDate()) && fechaMontaje.isAfter(inicioEvento)) {
            fechaMontaje = fechaMontaje.minusDays(1);
        }
        // Considera desmontajes posteriores a medianoche.
        if (horaMinimaDesmontaje.toLocalDate().isAfter(finEvento.toLocalDate()) && fechaDesmontaje.isBefore(finEvento)) {
            fechaDesmontaje = fechaDesmontaje.plusDays(1);
        }
        DateTimeFormatter formato = DateTimeFormatter.ofPattern("HH:mm (dd/MM/yyyy)");
        if (fechaMontaje.isAfter(horaMaximaMontaje)) {
            throw new IllegalArgumentException("El montaje debe comenzar como máximo a las "
                    + horaMaximaMontaje.format(formato) + ".\nHoras requeridas: " + maxHorasMontaje);
        }
        if (fechaDesmontaje.isBefore(horaMinimaDesmontaje)) {
            throw new IllegalArgumentException("El desmontaje debe finalizar como mínimo a las "
                    + horaMinimaDesmontaje.format(formato) + ".\nHoras requeridas: " + maxHorasDesmontaje);
        }
    }

    /**
     * Genera una copia de un equipo sin cantidades seleccionadas.
     * @param equipo Equipo original.
     * @return Copia del equipo.
     */
    private DTOEquipo copiarEquipo(DTOEquipo equipo) {
        if (equipo == null) {
            return null;
        }
        Equipo equipoDominio = EquipoAdapter.toDomain(equipo);
        Equipo copia = new Equipo(equipoDominio.id(), equipoDominio.nombre(), equipoDominio.disponibilidad(), 0, equipoDominio.precioReferencia());
        return EquipoAdapter.toDTO(copia);
    }

    /**
     * Genera una copia de un servicio sin seleccionarlo.
     * @param servicio Servicio original.
     * @return Copia del servicio.
     */
    private DTOServicio copiarServicio(DTOServicio servicio) {
        if (servicio == null) {
            return null;
        }
        Servicio servicioDominio = ServicioAdapter.toDomain(servicio);
        Servicio copia = new Servicio(servicioDominio.id(), servicioDominio.nombre(), servicioDominio.descripcion(), false, servicioDominio.observaciones(), servicioDominio.precioReferencia());
        return ServicioAdapter.toDTO(copia);
    }

    /**
     * Genera una copia del personal sin cantidades seleccionadas.
     * @param personal Personal original.
     * @return Copia del personal.
     */
    private DTOPersonal copiarPersonal(DTOPersonal personal) {
        if (personal == null) {
            return null;
        }
        Personal personalDominio = PersonalAdapter.toDomain(personal);
        Personal copia = new Personal(personalDominio.id(), personalDominio.especialidad(), 0, personalDominio.horasMontaje(), personalDominio.horasOperacion(), personalDominio.horasDesmontaje(), personalDominio.precioReferencia());
        return PersonalAdapter.toDTO(copia);
    }
}