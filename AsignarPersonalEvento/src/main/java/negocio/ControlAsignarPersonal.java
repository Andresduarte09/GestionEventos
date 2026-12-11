package negocio;

import java.time.*;
import java.util.*;
import objetosDTO.*;
import BO.*;

/**
 * Aplica las reglas de disponibilidad y cobertura del CU-03.
 * @author Andre
 */
public class ControlAsignarPersonal {
    private final IEventoBO eventoBO=EventoBO.getInstance();
    private final IPersonalBO personalBO=PersonalBO.getInstance();
    private final IAsignacionPersonalBO asignacionPersonalBO=AsignacionPersonalBO.getInstance();

    /**
     * Consulta eventos.
     * @return eventos registrados
     */
    public List<DTOEvento> consultarEventos() {
        return eventoBO.consultarEventos();
    }

    /**
     * Consulta un evento.
     * @param idEvento identificador
     * @return evento o null
     */
    public DTOEvento consultarEvento(int idEvento) {
        return eventoBO.consultarEvento(idEvento);
    }

    /**
     * Consulta personal disponible.
     * @param idEvento evento
     * @param especialidad especialidad
     * @return personal sin conflictos
     */
    public List<DTOPersonal> consultarPersonalDisponible(int idEvento, String especialidad) {
        DTOEvento eventoActual=consultarEvento(idEvento);
        if(eventoActual==null || especialidad==null) return List.of();
        List<DTOPersonal> personal=personalBO.consultarPorEspecialidad(especialidad);
        List<Integer> ids=personal.stream().map(DTOPersonal::getIdPersonal).toList();
        List<Integer> ocupados=new ArrayList<>();
        for(DTOAsignacionPersonal a:asignacionPersonalBO.consultarAsignacionesPorPersonal(ids)) {
            if(a.getIdEvento()!=idEvento && verificarSolapamiento(eventoActual, eventoBO.consultarEvento(a.getIdEvento()))) ocupados.add(a.getIdPersonal());
        }
        return filtrarDisponibles(personal, ocupados);
    }

    /**
     * Valida la cobertura.
     * @param idEvento evento
     * @param personalSeleccionado selección
     * @return true si está completa
     */
    public boolean validarCobertura(int idEvento, List<DTOPersonal> personalSeleccionado) {
        return consultarEvento(idEvento)!=null && comprobarCobertura(eventoBO.consultarEspecialidadesRequeridas(idEvento), personalSeleccionado);
    }

    /**
     * Guarda la asignación tras verificar disponibilidad.
     * @param idEvento evento
     * @param asignaciones selección
     * @return asignaciones guardadas
     */
    public synchronized List<DTOAsignacionPersonal> guardarAsignacion(int idEvento, List<DTOAsignacionPersonal> asignaciones) {
        DTOEvento evento=consultarEvento(idEvento);
        if(evento==null || asignaciones==null) {
            throw new IllegalArgumentException("Evento o selección inválidos");
        }
        if("Completo".equalsIgnoreCase(evento.getEstado())) {
            throw new IllegalArgumentException("El evento ya tiene todo el personal asignado.");
        }
        Set<Integer> ids=new HashSet<>();
        for(DTOAsignacionPersonal a:asignaciones) {
            if(a.getIdEvento()!=idEvento || !ids.add(a.getIdPersonal()) || consultarPersonalDisponible(idEvento, a.getEspecialidad()).stream().noneMatch(p->p.getIdPersonal()==a.getIdPersonal())) throw new IllegalArgumentException("Personal no disponible o duplicado");
        }
        return asignacionPersonalBO.registrarAsignaciones(idEvento, asignaciones);
    }

    /**
     * Comprueba el cruce de horarios, incluso al pasar medianoche.
     * @param eventoActual evento actual
     * @param eventoAsignado evento confirmado
     * @return true si se cruzan
     */
    public boolean verificarSolapamiento(DTOEvento eventoActual, DTOEvento eventoAsignado) {
        if(eventoActual==null || eventoAsignado==null)return false;
        LocalDateTime inicioA=eventoActual.getFecha().atTime(eventoActual.getHoraInicio()), finA=eventoActual.getFecha().atTime(eventoActual.getHoraFin());
        LocalDateTime inicioB=eventoAsignado.getFecha().atTime(eventoAsignado.getHoraInicio()), finB=eventoAsignado.getFecha().atTime(eventoAsignado.getHoraFin());
        if(finA.isBefore(inicioA))finA=finA.plusDays(1);
        if(finB.isBefore(inicioB))finB=finB.plusDays(1);
        return inicioA.isBefore(finB)&&inicioB.isBefore(finA);
    }

    /**
     * Excluye personal ocupado.
     * @param personal candidatos
     * @param ocupados identificadores ocupados
     * @return candidatos libres
     */
    public List<DTOPersonal> filtrarDisponibles(List<DTOPersonal> personal, List<Integer> ocupados) {
        return personal.stream().filter(p->!ocupados.contains(p.getIdPersonal())).toList();
    }

    /**
     * Comprueba cantidades por especialidad sin contar duplicados.
     * @param requeridas especialidades requeridas
     * @param seleccionados personal elegido
     * @return cobertura completa
     */
    public boolean comprobarCobertura(List<String> requeridas, List<DTOPersonal> seleccionados) {
        if(requeridas.isEmpty()||seleccionados==null)return false;
        Map<String, Integer> cantidades=new HashMap<>();
        Set<Integer> ids=new HashSet<>();
        for(DTOPersonal p:seleccionados) if(ids.add(p.getIdPersonal())) cantidades.merge(p.getEspecialidad(), 1, Integer::sum);
        return requeridas.stream().allMatch(s->cantidades.getOrDefault(s, 0)>=Collections.frequency(requeridas, s));
    }

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return eventoBO.consultarEspecialidadesRequeridas(idEvento);
    }
}
