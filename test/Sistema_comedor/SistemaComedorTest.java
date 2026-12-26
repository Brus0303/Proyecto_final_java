package Sistema_comedor;

import org.junit.Test;
import static org.junit.Assert.*;

public class SistemaComedorTest {

    @Test
    public void arbolInsertaYBusca() {
        Arbol arbol = new Arbol();
        arbol.insertar(new Estudiante("200", "Ana"));
        arbol.insertar(new Estudiante("100", "Luis"));
        arbol.insertar(new Estudiante("300", "Rosa"));
        assertEquals("Luis", arbol.buscar("100").getNombre());
        assertEquals("Rosa", arbol.buscar("300").getNombre());
        assertNull(arbol.buscar("999"));
    }

    @Test
    public void colaAtiendeAlPrimero() {
        Cola cola = new Cola();
        cola.encolar(1, "100", "almuerzo");
        cola.encolar(2, "200", "almuerzo");
        assertTrue(cola.contiene("100", "almuerzo"));
        assertFalse(cola.contiene("100", "cena"));
        assertEquals("100", cola.desencolar().codigo);
        assertEquals("200", cola.desencolar().codigo);
        assertTrue(cola.estaVacia());
        assertNull(cola.desencolar());
    }

    @Test
    public void pilaDeshaceLaUltima() {
        Pila pila = new Pila();
        pila.apilar(new Atencion("100", "2026-12-26", "desayuno"));
        pila.apilar(new Atencion("200", "2026-12-26", "cena"));
        assertTrue(pila.yaRecibio("100", "desayuno", "2026-12-26"));
        assertFalse(pila.yaRecibio("100", "desayuno", "2026-12-27"));
        assertEquals("200", pila.desapilar().getCodigo());
        assertEquals("100", pila.desapilar().getCodigo());
        assertTrue(pila.estaVacia());
    }
}