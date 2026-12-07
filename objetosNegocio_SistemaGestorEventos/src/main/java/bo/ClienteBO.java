/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package bo;

import adapters.ClienteAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOCliente;
import modelo.Cliente;
import interfaces.IClienteBO;

/**
 * 
 * @author Ale
 */
public class ClienteBO implements IClienteBO {

    private final AlmacenDatos almacen;

    public ClienteBO(){
        this(AlmacenDatos.getInstance());
    }
    public ClienteBO(AlmacenDatos almacen) {
        this.almacen = (almacen);
    }

    @Override
    public DTOCliente guardar(DTOCliente clienteDTO) {
        Cliente cliente = ClienteAdapter.toDomain(clienteDTO);

        int nuevoId = almacen.getClientes().stream()
                .mapToInt(DTOCliente::getIdCliente)
                .max()
                .orElse(0) + 1;

        Cliente clienteConId = new Cliente(
                nuevoId,
                cliente.nombre(),
                cliente.correo(),
                cliente.telefono(),
                cliente.telefonoAlt()
        );

        DTOCliente dtoGuardado = ClienteAdapter.toDTO(clienteConId);
        almacen.registrarCliente(dtoGuardado);
        return dtoGuardado;
    }

    @Override
    public DTOCliente consultarPorTelefono(String telefono) {
        for (DTOCliente dto : almacen.getClientes()) {
            Cliente cliente = ClienteAdapter.toDomain(dto);

            if (cliente.telefono() != null
                    && cliente.telefono().equals(telefono)) {
                return ClienteAdapter.toDTO(cliente);
            }
        }
        return null;
    }
    
    @Override
    public DTOCliente consultarPorId(int idCliente) {
        for (DTOCliente dto : almacen.getClientes()) {
            if (dto != null && dto.getIdCliente() == idCliente) {
                return ClienteAdapter.toDTO(
                        ClienteAdapter.toDomain(dto)
                );
            }
        }

        return null;
    }
}