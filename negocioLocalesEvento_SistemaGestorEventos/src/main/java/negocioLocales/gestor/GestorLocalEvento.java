/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioLocales.gestor;

import dto.DTOLocalEvento;
import interfaces.ILocalEventoBO;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Ale
 */
public class GestorLocalEvento {

    private final ILocalEventoBO localEventoBO;

    public GestorLocalEvento(ILocalEventoBO localEventoBO) {
        this.localEventoBO = localEventoBO;
    }

    /**
     *
     * @param nombre Nombre del local que desea buscar
     * @param tipoLocal Tipo del local (jardín, auditorio o salón
     * @param capacidad Capacidad maxima de los locales
     * @return regresa la lista de los locales que cumplan los filtro o lista
     * vacia en caso de que no exista ninguno
     */
    public List<DTOLocalEvento> listarLocales(String nombre, String tipoLocal, int capacidad) {
        List<DTOLocalEvento> locales = localEventoBO.obtenerLocales(nombre, tipoLocal, capacidad);
        return locales == null ? new ArrayList<>() : new ArrayList<>(locales);
    }

    /**
     *
     * @param datos Datos del local que se desea agregar
     * @return guarda el local
     */
    public DTOLocalEvento registrarLocal(DTOLocalEvento datos) {
        if (!validarDatosLocal(datos)) {
            throw new IllegalArgumentException("Error datos inválidos.");
        }

        if (localEventoBO.existeLocal(datos.getNombreLocal(), datos.getTipoLocal())) {
            throw new IllegalStateException("El local ya existe");
        }

        return localEventoBO.guardar(datos);
    }

    /**
     * elimina un local segun su id
     *
     * @param idLocalEvento
     */
    public boolean eliminarLocal(int idLocalEvento) {
        if (localEventoBO.tieneReservasActivas(idLocalEvento)) {
            throw new IllegalStateException("El local tiene reservas activas "
                    + "y no se puede eliminar.");
        }

        localEventoBO.eliminarLocal(idLocalEvento);
        return true;
    }

    /**
     *
     * @param idLocalEvento del local
     * @return regresa true si el local tiene reservaciones y false en caso
     * contrario
     */
    public boolean tieneReservasActivas(int idLocalEvento) {
        return localEventoBO.tieneReservasActivas(idLocalEvento);
    }

    private boolean existeLocal(String nombre, String tipoLocal) {
        return localEventoBO.existeLocal(nombre, tipoLocal);
    }

    /**
     * Valida que los datos esten correctos
     */
    private boolean validarDatosLocal(DTOLocalEvento datos) {
        if (datos == null || datos.getCapacidad() <= 0 || datos.getPrecioLocal() < 0) {
            return false;
        }
        String[] datosObligatorios = {
            datos.getNombreLocal(),
            datos.getTipoLocal(),
            datos.getDimensionesLugar(),
            datos.getDistribucionEspacios(),
            datos.getCondicionesAcceso()
        };

        for (String campo : datosObligatorios) {
            if (campo == null || campo.isBlank()) {
                return false;
            }
        }
        return true;
    }

    /**
     * Consulta un local por su identificador.
     */
    public DTOLocalEvento consultarLocal(int idLocalEvento) {
        return localEventoBO.consultar(idLocalEvento);
    }

    /**
     * 
     * @param datos Datos del local
     * @return local actualizado
     */
    public DTOLocalEvento actualizarLocal(DTOLocalEvento datos) {
        if (!validarDatosLocal(datos)) {
            throw new IllegalArgumentException("Error datos inválidos.");
        }

        DTOLocalEvento actual = localEventoBO.consultar(datos.getIdLocalEvento());
        if (actual == null) {
            throw new IllegalArgumentException("El local no existe.");
        }

        if (localEventoBO.tieneReservasActivas(datos.getIdLocalEvento())) {
            throw new IllegalStateException("El local tiene reservas activas "
                    + "y no se puede editar.");
        }

        boolean cambioNombreOTipo
                = !actual.getNombreLocal().equalsIgnoreCase(datos.getNombreLocal().trim())
                || !actual.getTipoLocal().equalsIgnoreCase(datos.getTipoLocal().trim());

        if (cambioNombreOTipo && existeLocal(datos.getNombreLocal(), datos.getTipoLocal())) {
            throw new IllegalStateException("El local ya existe");
        }

        return localEventoBO.actualizarLocal(datos);
    }
}
