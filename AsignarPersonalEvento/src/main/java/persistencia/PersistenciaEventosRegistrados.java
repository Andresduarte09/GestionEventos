package persistencia;

import java.time.*;
import java.util.*;
import objetosDTO.*;

/**
 * Almacén de eventos, personal y asignaciones en memoria.
 * @author Andre
 */
public class PersistenciaEventosRegistrados implements IPersistenciaEventosRegistrados {
    private static final PersistenciaEventosRegistrados instancia = new PersistenciaEventosRegistrados();
    private final List<DTOEvento> eventos = new ArrayList<>();
    private final List<DTOPersonal> personal = new ArrayList<>();
    private final List<DTOAsignacionPersonal> asignaciones = new ArrayList<>();
    private final Map<Integer, List<String>> requeridas = new HashMap<>();
    private int siguienteId = 1;
    private PersistenciaEventosRegistrados() {
        eventos.add(new DTOEvento(123, "Boda de Mariana y José", LocalDate.of(2027, 1, 16), LocalTime.of(14, 0), LocalTime.of(16, 0), "Sin personal"));
        eventos.add(new DTOEvento(124, "Conferencia empresarial", LocalDate.of(2027, 1, 18), LocalTime.of(14, 0), LocalTime.of(18, 0), "Completo"));
        eventos.add(new DTOEvento(125, "Graduación universitaria", LocalDate.of(2027, 1, 21), LocalTime.of(15, 0), LocalTime.of(19, 0), "Completo"));
        eventos.add(new DTOEvento(126, "Exposición de fotografía", LocalDate.of(2027, 1, 16), LocalTime.of(15, 0), LocalTime.of(17, 0), "Completo"));
        eventos.add(new DTOEvento(127, "Cumpleaños de Valeria", LocalDate.of(2027, 1, 23), LocalTime.of(16, 0), LocalTime.of(21, 0), "Sin personal"));
        eventos.add(new DTOEvento(128, "Inauguración de restaurante", LocalDate.of(2027, 1, 25), LocalTime.of(12, 0), LocalTime.of(16, 0), "Sin personal"));
        eventos.add(new DTOEvento(129, "Cena de aniversario", LocalDate.of(2027, 1, 29), LocalTime.of(18, 0), LocalTime.of(23, 0), "Sin personal"));
        eventos.add(new DTOEvento(130, "Feria de emprendedores", LocalDate.of(2027, 2, 6), LocalTime.of(9, 0), LocalTime.of(17, 0), "Sin personal"));
        eventos.add(new DTOEvento(131, "Concierto escolar", LocalDate.of(2027, 2, 12), LocalTime.of(17, 0), LocalTime.of(21, 0), "Sin personal"));
        eventos.add(new DTOEvento(132, "Reunión familiar", LocalDate.of(2027, 2, 14), LocalTime.of(13, 0), LocalTime.of(18, 0), "Sin personal"));
        // Eventos adicionales para probar el solapamiento de horarios.
        eventos.add(new DTOEvento(133, "Boda de Laura y Miguel", LocalDate.of(2027, 2, 20), LocalTime.of(14, 0), LocalTime.of(16, 0), "Completo"));
        eventos.add(new DTOEvento(134, "Fiesta de cumpleaños de Daniel", LocalDate.of(2027, 2, 20), LocalTime.of(15, 0), LocalTime.of(17, 0), "Sin personal"));
        eventos.add(new DTOEvento(135, "Reunión de exalumnos", LocalDate.of(2027, 2, 20), LocalTime.of(14, 0), LocalTime.of(16, 0), "Sin personal"));
        eventos.add(new DTOEvento(136, "Entrega de reconocimientos", LocalDate.of(2027, 2, 20), LocalTime.of(14, 30), LocalTime.of(15, 30), "Sin personal"));
        eventos.add(new DTOEvento(137, "Feria de artesanías", LocalDate.of(2027, 2, 20), LocalTime.of(13, 0), LocalTime.of(18, 0), "Sin personal"));
        eventos.add(new DTOEvento(138, "Desayuno empresarial", LocalDate.of(2027, 2, 20), LocalTime.of(12, 0), LocalTime.of(14, 0), "Sin personal"));
        eventos.add(new DTOEvento(139, "Cena de graduación", LocalDate.of(2027, 2, 20), LocalTime.of(16, 0), LocalTime.of(19, 0), "Sin personal"));
        eventos.add(new DTOEvento(140, "Aniversario de Sofía y Ricardo", LocalDate.of(2027, 2, 21), LocalTime.of(14, 0), LocalTime.of(16, 0), "Sin personal"));
        eventos.add(new DTOEvento(141, "Fiesta de aniversario de la empresa", LocalDate.of(2027, 2, 27), LocalTime.of(22, 0), LocalTime.of(1, 0), "Completo"));
        eventos.add(new DTOEvento(142, "Presentación musical nocturna", LocalDate.of(2027, 2, 28), LocalTime.of(0, 30), LocalTime.of(2, 0), "Sin personal"));
        eventos.add(new DTOEvento(143, "Desayuno de asociación civil", LocalDate.of(2027, 2, 28), LocalTime.of(1, 0), LocalTime.of(3, 0), "Sin personal"));
        eventos.add(new DTOEvento(144, "Cena de vecinos", LocalDate.of(2027, 2, 27), LocalTime.of(20, 0), LocalTime.of(22, 30), "Sin personal"));
        eventos.add(new DTOEvento(145, "Festival de primavera", LocalDate.of(2027, 3, 6), LocalTime.of(10, 0), LocalTime.of(14, 0), "Sin personal"));
        eventos.add(new DTOEvento(146, "Celebración de bautizo", LocalDate.of(2027, 3, 7), LocalTime.of(12, 0), LocalTime.of(16, 0), "Sin personal"));
        String m="Auxiliar de montaje", a="Técnico de audio", i="Técnico de iluminación", l="Auxiliar de logística";
        personal.addAll(List.of(new DTOPersonal(1, "Carlos Ruiz", m), new DTOPersonal(2, "Elena Ríos", m), new DTOPersonal(3, "Pedro Vega", m), new DTOPersonal(4, "Luis Herrera", a), new DTOPersonal(5, "Ana Torres", i), new DTOPersonal(6, "Marta López", l), new DTOPersonal(7, "Diego Soto", m)));
        requeridas.put(123, List.of(m, m, a, i, l));
        requeridas.put(124, List.of(m, a));
        requeridas.put(125, List.of(i, l));
        requeridas.put(126, List.of(m));
        requeridas.put(127, List.of(m, a, l));
        requeridas.put(128, List.of(m, m, a, i, l));
        requeridas.put(129, List.of(m, i, l));
        requeridas.put(130, List.of(m, m, m, a, i, l));
        requeridas.put(131, List.of(m, m, a, i));
        requeridas.put(132, List.of(m, l));
        requeridas.put(133, List.of(m, m, a));
        requeridas.put(134, List.of(m, m, a));
        requeridas.put(135, List.of(m, a));
        requeridas.put(136, List.of(m, a));
        requeridas.put(137, List.of(m, m, m, a));
        requeridas.put(138, List.of(m, a));
        requeridas.put(139, List.of(m, a));
        requeridas.put(140, List.of(m, m, a));
        requeridas.put(141, List.of(m, i));
        requeridas.put(142, List.of(m, i));
        requeridas.put(143, List.of(m, i));
        requeridas.put(144, List.of(m, i));
        requeridas.put(145, List.of(m, m, a, i, l));
        requeridas.put(146, List.of(m, l));
        asignaciones.addAll(List.of(new DTOAsignacionPersonal(siguienteId++, 124, 1, m), new DTOAsignacionPersonal(siguienteId++, 124, 4, a), new DTOAsignacionPersonal(siguienteId++, 125, 5, i), new DTOAsignacionPersonal(siguienteId++, 125, 6, l), new DTOAsignacionPersonal(siguienteId++, 126, 7, m)));
        // Carlos, Elena y Luis están ocupados el 20 de febrero de 14:00 a 16:00.
        asignaciones.addAll(List.of(new DTOAsignacionPersonal(siguienteId++, 133, 1, m), new DTOAsignacionPersonal(siguienteId++, 133, 2, m), new DTOAsignacionPersonal(siguienteId++, 133, 4, a)));
        // Diego y Ana están ocupados desde el 27 de febrero a las 22:00 hasta el día siguiente a la 01:00.
        asignaciones.addAll(List.of(new DTOAsignacionPersonal(siguienteId++, 141, 7, m), new DTOAsignacionPersonal(siguienteId++, 141, 5, i)));
    }

    /**
     * Obtiene el almacén compartido.
     * @return instancia única
     */
    public static PersistenciaEventosRegistrados getInstance() {
        return instancia;
    }
    private DTOEvento copia(DTOEvento e) {
        return new DTOEvento(e.getIdEvento(), e.getNombre(), e.getFecha(), e.getHoraInicio(), e.getHoraFin(), e.getEstado());
    }
    private DTOPersonal copia(DTOPersonal p) {
        return new DTOPersonal(p.getIdPersonal(), p.getNombre(), p.getEspecialidad());
    }
    private DTOAsignacionPersonal copia(DTOAsignacionPersonal a) {
        return new DTOAsignacionPersonal(a.getIdAsignacion(), a.getIdEvento(), a.getIdPersonal(), a.getEspecialidad());
    }

    /**
     * Consulta los eventos registrados.
     * @return resultado de la operación
     */
    @Override
    public synchronized List<DTOEvento> consultarEventos() {
        return eventos.stream().map(this::copia).toList();
    }

    /**
     * Consulta un evento por su identificador.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public synchronized DTOEvento consultarEvento(int idEvento) {
        return eventos.stream().filter(e->e.getIdEvento()==idEvento).findFirst().map(this::copia).orElse(null);
    }

    /**
     * Obtiene las especialidades requeridas, incluyendo repeticiones por cantidad.
     * @param idEvento identificador del evento
     * @return resultado de la operación
     */
    @Override
    public List<String> consultarEspecialidadesRequeridas(int idEvento) {
        return requeridas.getOrDefault(idEvento, List.of());
    }

    /**
     * Consulta el personal de la especialidad indicada.
     * @param especialidad especialidad solicitada
     * @return resultado de la operación
     */
    @Override
    public List<DTOPersonal> consultarPersonalPorEspecialidad(String especialidad) {
        return personal.stream().filter(p->p.getEspecialidad().equalsIgnoreCase(especialidad)).map(this::copia).toList();
    }

    /**
     * Consulta las asignaciones confirmadas del personal indicado.
     * @param idsPersonal identificadores del personal
     * @return resultado de la operación
     */
    @Override
    public synchronized List<DTOAsignacionPersonal> consultarAsignacionesPorPersonal(List<Integer> idsPersonal) {
        return asignaciones.stream().filter(a->idsPersonal.contains(a.getIdPersonal())).map(this::copia).toList();
    }

    /**
     * Registra las asignaciones del evento y devuelve las guardadas.
     * @param idEvento identificador del evento
     * @param nuevas asignaciones a registrar
     * @return resultado de la operación
     */
    @Override
    public synchronized List<DTOAsignacionPersonal> registrarAsignacion(int idEvento, List<DTOAsignacionPersonal> nuevas) {
        DTOEvento evento = eventos.stream().filter(e->e.getIdEvento()==idEvento).findFirst().orElseThrow(()->new IllegalArgumentException("Evento inexistente"));
        if("Completo".equalsIgnoreCase(evento.getEstado())) {
            throw new IllegalArgumentException("El evento ya tiene todo el personal asignado.");
        }
        Set<Integer> ids = new HashSet<>();
        Map<String, Long> cantidades=new HashMap<>();
        for (DTOAsignacionPersonal a:nuevas) {
            if(a.getIdEvento()!=idEvento || !ids.add(a.getIdPersonal()) || personal.stream().noneMatch(p->p.getIdPersonal()==a.getIdPersonal() && p.getEspecialidad().equals(a.getEspecialidad())) || !requeridas.get(idEvento).contains(a.getEspecialidad())) throw new IllegalArgumentException("Asignación inválida");
            long cantidad=cantidades.merge(a.getEspecialidad(), 1L, Long::sum);
            int maximo=Collections.frequency(requeridas.get(idEvento), a.getEspecialidad());
            if(cantidad>maximo) {
                throw new IllegalArgumentException("No puedes asignar más de "+maximo+" personas para "+a.getEspecialidad());
            }
        }
        boolean completa=requeridas.get(idEvento).stream().allMatch(s->cantidades.getOrDefault(s, 0L)==Collections.frequency(requeridas.get(idEvento), s));
        List<DTOAsignacionPersonal> guardadas=new ArrayList<>();
        for(DTOAsignacionPersonal a:nuevas) guardadas.add(new DTOAsignacionPersonal(siguienteId++, idEvento, a.getIdPersonal(), a.getEspecialidad()));
        asignaciones.removeIf(a->a.getIdEvento()==idEvento);
        asignaciones.addAll(guardadas);
        evento.setEstado(completa?"Completo":"Pendiente");
        return guardadas.stream().map(this::copia).toList();
    }
}
