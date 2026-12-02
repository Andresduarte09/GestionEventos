/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package adapters;

import modelo.Cliente;
import dto.DTOCliente;

/**
 * 
 * @author Andres
 */
public final class ClienteAdapter {

    private ClienteAdapter() {
    }

    public static Cliente toDomain(DTOCliente dto) {
        if (dto == null) {
            return null;
        }

        return new Cliente(
                dto.getIdCliente(),
                dto.getNombre(),
                dto.getCorreo(),
                dto.getTelefono(),
                dto.getTelefonoAlt()
        );
    }

    public static DTOCliente toDTO(Cliente dominio) {
        if (dominio == null) {
            return null;
        }

        return new DTOCliente(
                dominio.id(),
                dominio.nombre(),
                dominio.correo(),
                dominio.telefono(),
                dominio.telefonoAlt()
        );
    }
}
