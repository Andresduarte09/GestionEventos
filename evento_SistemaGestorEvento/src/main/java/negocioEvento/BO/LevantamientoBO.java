/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package negocioEvento.BO;

import adapters.LevantamientoAdapter;
import com.mycompany.persistencia.AlmacenDatos;
import dto.DTOLevantamiento;
import modelo.Levantamiento;
import negocioEvento.interfaces.ILevantamientoBO;

/**
 * 
 * @author Ale
 */
public class LevantamientoBO implements ILevantamientoBO {

    private final AlmacenDatos almacen;

    public LevantamientoBO(AlmacenDatos almacen) {
        this.almacen = almacen;
    }
    
    public LevantamientoBO(){
        this(AlmacenDatos.getInstance());
    }
    
    @Override
    public DTOLevantamiento guardar(DTOLevantamiento dto) {
        Levantamiento dominio = LevantamientoAdapter.toDomain(dto);
        DTOLevantamiento dtoGuardado = LevantamientoAdapter.toDTO(dominio);
        almacen.getLevantamientos().add(dtoGuardado);
        return dtoGuardado;
    }

    @Override
    public DTOLevantamiento consultarPorEvento(int idEvento) {
        for (DTOLevantamiento dto : almacen.getLevantamientos()) {
            Levantamiento levantamiento =
                    LevantamientoAdapter.toDomain(dto);

            if (levantamiento.idEvento() == idEvento) {
                return LevantamientoAdapter.toDTO(levantamiento);
            }
        }

        return null;
    }
}