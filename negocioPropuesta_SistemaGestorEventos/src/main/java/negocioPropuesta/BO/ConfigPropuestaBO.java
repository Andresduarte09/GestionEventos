/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioPropuesta.BO;

import adapters.EquipoAdapter;
import adapters.PersonalAdapter;
import adapters.ServicioAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import subsistemaInfraestructura.fachada.FachadaInfraestructura;
import subsistemaInfraestructura.interfaces.ISubsistemaInfraestructura;
import subsistemaInfraestructura.excepciones.InfraestructuraException;
import negocioPropuesta.interfaces.IConfigPropuestaBO;
import dto.*;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import modelo.Equipo;
import modelo.Personal;
import modelo.Servicio;

/**
 * Clase encargada de consultar los recursos disponibles y verificar
 * su disponibilidad para la configuración de propuestas.
 *
 * @author Andre
 */
public class ConfigPropuestaBO implements IConfigPropuestaBO {

    private static ConfigPropuestaBO instancia;
    private final AlmacenDatos almacen;
    private final ISubsistemaInfraestructura proveedorExterno;

    /**
     * Constructor privado de ConfigPropuestaBO.
     *
     * @param almacen Almacén de datos del sistema.
     * @param proveedorExterno Subsistema de infraestructura.
     */
    private ConfigPropuestaBO(AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {
        this.almacen = almacen;
        this.proveedorExterno = proveedorExterno;
    }

    /**
     * Obtiene la instancia única de ConfigPropuestaBO.
     *
     * @param almacen Almacén de datos del sistema.
     * @param proveedorExterno Subsistema de infraestructura.
     * @return Instancia de ConfigPropuestaBO.
     */
    public static synchronized ConfigPropuestaBO getInstance() {
        return getInstance(AlmacenDatos.getInstance(), FachadaInfraestructura.getInstance());
    }

    public static synchronized ConfigPropuestaBO getInstance(AlmacenDatos almacen, ISubsistemaInfraestructura proveedorExterno) {
        if (instancia == null) {
            instancia = new ConfigPropuestaBO(almacen, proveedorExterno);
        }
        return instancia;
    }

    /**
     * Consulta los servicios disponibles en el almacén.
     *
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
     *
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
     *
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
     *
     * @return Lista de equipos del proveedor externo.
     * @throws IllegalStateException Si ocurre un error en la consulta o existen identificadores duplicados.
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
     *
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
     *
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
     *
     * @param seleccion Inventario con los recursos seleccionados.
     * @return true si los recursos son válidos y están disponibles, false en caso contrario.
     */
    @Override
    public boolean verificarDisponibilidad(DTOInventario seleccion) {
        if (seleccion == null) {
            return false;
        }

        if (seleccion.getServicios() != null) {
            Set<Integer> ids = new HashSet<>();

            for (DTOServicio solicitado : seleccion.getServicios()) {
                if (solicitado == null || !ids.add(solicitado.getIdServicio()) || consultarServicios().stream().noneMatch(s -> s.getIdServicio() == solicitado.getIdServicio())) {
                    return false;
                }
            }
        }

        if (seleccion.getEquipos() != null && !seleccion.getEquipos().isEmpty()) {
            List<DTOEquipo> equipos = consultarEquipos();
            Set<Integer> ids = new HashSet<>();

            for (DTOEquipo solicitado : seleccion.getEquipos()) {
                if (solicitado == null || !ids.add(solicitado.getIdEquipo()) || solicitado.getCantidadSeleccionada() < 0 || equipos.stream().noneMatch(e -> e.getIdEquipo() == solicitado.getIdEquipo() && e.getDisponibilidad() >= solicitado.getCantidadSeleccionada())) {
                    return false;
                }
            }
        }

        if (seleccion.getPersonal() != null) {
            Set<Integer> ids = new HashSet<>();

            for (DTOPersonal solicitado : seleccion.getPersonal()) {
                if (solicitado == null || !ids.add(solicitado.getIdEspecialidad()) || solicitado.getCantidad() < 0 || consultarPersonal().stream().noneMatch(p -> p.getIdEspecialidad() == solicitado.getIdEspecialidad())) {
                    return false;
                }
            }
        }
        return true;
    }

    /**
     * Genera una copia de un equipo sin cantidades seleccionadas.
     *
     * @param equipo Equipo original.
     * @return Copia del equipo.
     */
    private DTOEquipo copiarEquipo(DTOEquipo equipo) {
       if (equipo == null) {
            return null;
        }

        Equipo equipoDominio = EquipoAdapter.toDomain(equipo);

        Equipo copia = new Equipo(
                equipoDominio.id(),
                equipoDominio.nombre(),
                equipoDominio.disponibilidad(),
                0,
                equipoDominio.precioReferencia()
        );
        return EquipoAdapter.toDTO(copia);
    }

    /**
     * Genera una copia de un servicio sin seleccionarlo.
     *
     * @param servicio Servicio original.
     * @return Copia del servicio.
     */
    private DTOServicio copiarServicio(DTOServicio servicio) {
        if (servicio == null) {
            return null;
        }

        Servicio servicioDominio = ServicioAdapter.toDomain(servicio);

        Servicio copia = new Servicio(
                servicioDominio.id(),
                servicioDominio.nombre(),
                servicioDominio.descripcion(),
                false,
                servicioDominio.observaciones(),
                servicioDominio.precioReferencia()
        );

        return ServicioAdapter.toDTO(copia);
    }

    /**
     * Genera una copia del personal sin cantidades seleccionadas.
     *
     * @param personal Personal original.
     * @return Copia del personal.
     */
    private DTOPersonal copiarPersonal(DTOPersonal personal) {
        if (personal == null) {
            return null;
        }

        Personal personalDominio = PersonalAdapter.toDomain(personal);

        Personal copia = new Personal(
                personalDominio.id(),
                personalDominio.especialidad(),
                0,
                personalDominio.horasMontaje(),
                personalDominio.horasOperacion(),
                personalDominio.horasDesmontaje(),
                personalDominio.precioReferencia()
        );

        return PersonalAdapter.toDTO(copia);
    }
}