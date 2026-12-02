/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit5TestClass.java to edit this template
 */

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import subsistemaInfraestructura.cliente.ProveedorExternoHTTP;
import subsistemaInfraestructura.dto.DTOEquipoProveedor;
import subsistemaInfraestructura.dto.DTORecursoProveedor;
import subsistemaInfraestructura.excepciones.InfraestructuraException;

/**
 * Pruebas del proveedor externo de infraestructura.
 *
 * @author Andre
 */
public class ProveedorExternoTest {

    private HttpServer servidor;
    private ProveedorExternoHTTP proveedor;
    private boolean disponible;

    @BeforeEach
    void configurar() throws IOException {

        disponible = true;

        servidor = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);

        servidor.createContext("/api/equipos", intercambio -> {

            String catalogo =
                    "idEquipo\tidRecurso\tnombre\tdisponibilidad\n"
                    + "1001\t1\tBocina\t20\n"
                    + "1002\t2\tMicrófono\t15\n"
                    + "1003\t3\tProyector\t10\n";

            byte[] respuesta = catalogo.getBytes(StandardCharsets.UTF_8);

            intercambio.getResponseHeaders().set(
                    "Content-Type",
                    "text/tab-separated-values");

            if (disponible) {
                intercambio.sendResponseHeaders(
                        200, respuesta.length);

                intercambio.getResponseBody().write(respuesta);
            } else {
                intercambio.sendResponseHeaders(503, -1);
            }

            intercambio.close();
        });

        servidor.createContext("/api/recursos", intercambio -> {

            String catalogo =
                    "idRecurso\tnombre\tdescripcion\tcapacidad\t"
                    + "precioReferencia\tunidadCapacidad\t"
                    + "tipoRecurso\tunidadMedida\testadoEnCatalogo\n"
                    + "1\tBocina\tEquipo de audio\t1\t500.0\t"
                    + "pieza\tEquipo\tpieza\tActivo\n";

            byte[] respuesta = catalogo.getBytes(
                    StandardCharsets.UTF_8);

            intercambio.getResponseHeaders().set(
                    "Content-Type",
                    "text/tab-separated-values");

            intercambio.sendResponseHeaders(
                    200, respuesta.length);

            intercambio.getResponseBody().write(respuesta);
            intercambio.close();
        });

        servidor.start();

        proveedor = new ProveedorExternoHTTP(
                "http://127.0.0.1:"
                + servidor.getAddress().getPort());
    }

    @AfterEach
    void finalizar() {
        if (servidor != null) {
            servidor.stop(0);
        }
    }

    @Test
    void catalogoNoEstaVacio() {

        List<DTOEquipoProveedor> catalogo =
                proveedor.consultarEquipos();

        assertNotNull(catalogo);
        assertFalse(catalogo.isEmpty());
    }

    @Test
    void identificadoresSonUnicosYPositivos() {

        List<DTOEquipoProveedor> catalogo =
                proveedor.consultarEquipos();

        Set<Integer> ids = new HashSet<>();

        for (DTOEquipoProveedor equipo : catalogo) {

            assertTrue(equipo.idEquipo() > 0);

            assertTrue(
                    ids.add(equipo.idEquipo()),
                    "ID repetido: " + equipo.idEquipo());
        }
    }

    @Test
    void modificarLaListaDevueltaNoAfectaElCatalogo() {

        List<DTOEquipoProveedor> catalogo =
                proveedor.consultarEquipos();

        int tamano = catalogo.size();

        assertThrows(
                UnsupportedOperationException.class,
                catalogo::clear);

        assertEquals(
                tamano,
                proveedor.consultarEquipos().size());
    }

    @Test
    void lanzaExcepcionSiEstaCaido() {

        disponible = false;

        assertThrows(
                InfraestructuraException.class,
                proveedor::consultarEquipos);
    }

    @Test
    void disponibilidadNoEsNegativa() {

        List<DTOEquipoProveedor> catalogo =
                proveedor.consultarEquipos();

        for (DTOEquipoProveedor equipo : catalogo) {
            assertTrue(equipo.disponibilidad() >= 0);
        }
    }

    @Test
    void consultarRecursosCorrectamente() {

        List<DTORecursoProveedor> recursos =
                proveedor.consultarRecursos();

        assertNotNull(recursos);
        assertFalse(recursos.isEmpty());

        DTORecursoProveedor recurso = recursos.get(0);

        assertEquals(1, recurso.idRecursoProveedor());
        assertEquals("Bocina", recurso.nombre());
        assertEquals(500.0f, recurso.precioReferencia());
        assertEquals("Activo", recurso.estadoEnCatalogo());
    }

    @Test
    void consultarEquiposCorrectamente() {

        List<DTOEquipoProveedor> equipos = proveedor.consultarEquipos();

        assertEquals(3, equipos.size());

        DTOEquipoProveedor equipo = equipos.get(0);

        assertEquals(1001, equipo.idEquipo());
        assertEquals("Bocina", equipo.nombre());
        assertEquals(20, equipo.disponibilidad());
    }
}