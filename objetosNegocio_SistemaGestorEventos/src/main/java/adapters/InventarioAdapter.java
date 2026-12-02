/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Equipo;
import modelo.Inventario;
import modelo.Personal;
import modelo.Servicio;
import dto.DTOEquipo;
import dto.DTOInventario;
import dto.DTOPersonal;
import dto.DTOServicio;
import java.util.ArrayList;
import java.util.List;

/**
 * 
 * @author Andres
 */
public final class InventarioAdapter {

    private InventarioAdapter() {
    }

    public static Inventario toDomain(DTOInventario dto) {
        if (dto == null) {
            return null;
        }

        List<Equipo> equipos = new ArrayList<>();
        if (dto.getEquipos() != null) {
            for (DTOEquipo equipo : dto.getEquipos()) {
                equipos.add(EquipoAdapter.toDomain(equipo));
            }
        }

        List<Personal> personal = new ArrayList<>();
        if (dto.getPersonal() != null) {
            for (DTOPersonal persona : dto.getPersonal()) {
                personal.add(PersonalAdapter.toDomain(persona));
            }
        }

        List<Servicio> servicios = new ArrayList<>();
        if (dto.getServicios() != null) {
            for (DTOServicio servicio : dto.getServicios()) {
                servicios.add(ServicioAdapter.toDomain(servicio));
            }
        }

        return new Inventario(
                List.copyOf(equipos),
                List.copyOf(personal),
                List.copyOf(servicios),
                dto.getDisponibilidad()
        );
    }

    public static DTOInventario toDTO(Inventario dominio) {
        if (dominio == null) {
            return null;
        }

        List<DTOEquipo> equipos = new ArrayList<>();
        if (dominio.equipos() != null) {
            for (Equipo equipo : dominio.equipos()) {
                equipos.add(EquipoAdapter.toDTO(equipo));
            }
        }

        List<DTOPersonal> personal = new ArrayList<>();
        if (dominio.personal() != null) {
            for (Personal persona : dominio.personal()) {
                personal.add(PersonalAdapter.toDTO(persona));
            }
        }

        List<DTOServicio> servicios = new ArrayList<>();
        if (dominio.servicios() != null) {
            for (Servicio servicio : dominio.servicios()) {
                servicios.add(ServicioAdapter.toDTO(servicio));
            }
        }

        return new DTOInventario(
                equipos,
                personal,
                servicios,
                dominio.disponibilidad()
        );
    }
}
