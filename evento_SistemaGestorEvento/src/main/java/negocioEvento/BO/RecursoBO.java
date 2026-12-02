/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.BO;

import adapters.RecursoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTORecurso;
import java.util.ArrayList;
import java.util.List;
import modelo.Recurso;
import negocioEvento.interfaces.IRecursoBO;

/**
 * 
 * @author Andres
 */
public class RecursoBO implements IRecursoBO {

    private final AlmacenDatos almacen;

    public RecursoBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }

    public RecursoBO(){
        this(AlmacenDatos.getInstance());
    }
    @Override
    public DTORecurso crearRecurso(DTORecurso dto) {
        if (dto == null) {
            throw new IllegalArgumentException("El recurso no puede ser nulo.");
        }

        Recurso recurso = RecursoAdapter.toDomain(dto);
        DTORecurso dtoGuardado = RecursoAdapter.toDTO(recurso);
        almacen.getRecursos().add(dtoGuardado);
        return dtoGuardado;
    }
    @Override
    public DTORecurso consultarRecurso(int idRecurso) {
        for (DTORecurso dto : almacen.getRecursos()) {
            Recurso recurso = RecursoAdapter.toDomain(dto);

            if (recurso.id() == idRecurso) {
                return RecursoAdapter.toDTO(recurso);
            }
        }
        return null;
    }
    @Override
    public List<DTORecurso> obtenerTodosLosRecursos() {
        List<DTORecurso> resultado = new ArrayList<>();

        for (DTORecurso dto : almacen.getRecursos()) {
            resultado.add(
                    RecursoAdapter.toDTO(RecursoAdapter.toDomain(dto))
            );
        }
        return resultado;
    }
}