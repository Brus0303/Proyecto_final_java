package Sistema_comedor;

import java.util.Scanner;
import org.neodatis.odb.ODB;
import org.neodatis.odb.ODBFactory;

/**
 * Este sistema ayuda a controlar los cupos del comedor universitario con
 * diferentes funciones como registrar, buscar y entre otras cosas.
 *
 * @author Brus Kennedi Ccora Mallqui
 * @author Xiomara Chanca Martinez
 * @author Abner Noe Espiritu Bedoya
 * @version 1.0.0
 */
public class SistemaComedor {

    /**
     * Metodo principal que inicia el sistema y permite al usuario interactuar
     * con sus funciones mediante el teclado
     *
     * @param args argumentos de la linea de comandos los cuales no se utilizan
     * @throws Exception si ocurre un error durante la ejecucion
     */
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        Arbol arbol = new Arbol();
        int opcion;
        int turno = 0;
        int desayunos = 210;
        int almuerzos = 210;
        int cenas = 210;
        String codigo;
        String nombre;
        String servicio;
        Cola cola = new Cola();
        Pila historial = new Pila();
        String hoy = java.time.LocalDate.now().toString();
        ODB odb = ODBFactory.open("comedor.odb");
        // Carga los estudiantes que estan guardados en el árbol.
        for (Object o : odb.getObjects(Estudiante.class)) {
            arbol.insertar((Estudiante) o);
        }
        // Recupera las atenciones de hoy y descuenta las raciones entregadas.
        for (Object o : odb.getObjects(Atencion.class)) {
            Atencion at = (Atencion) o;

            if (at.getFecha().equals(hoy)) {
                historial.apilar(at);
                if (at.getServicio().equals("desayuno")) {
                    desayunos--;
                } else if (at.getServicio().equals("almuerzo")) {
                    almuerzos--;
                } else {
                    cenas--;
                }
            }
        }
        // Menú principal: se repite hasta qye el estudiante porga salir.
        do {
            System.out.println("==Comedor Universitario==");
            System.out.println("1- Registrar");
            System.out.println("2- Buscar");
            System.out.println("3- Listar");
            System.out.println("4- Ingresar a la cola");
            System.out.println("5- Atender");
            System.out.println("6- Deshacer");
            System.out.println("7- Reporte");
            System.out.println("0- Salir");
            System.out.println("Opcion: ");
            opcion = sc.nextInt();
            sc.nextLine();
            switch (opcion) {
                case 1 -> {
                    // Registrar al estudiante.
                    System.out.println("Ingrese su codigo");
                    codigo = sc.nextLine();
                    System.out.println("Ingrese nombre");
                    nombre = sc.nextLine();
                    if (codigo.isEmpty() || nombre.isEmpty()) {
                        System.out.println("Datos invalidos");
                    } else if (arbol.buscar(codigo) != null) {
                        System.out.println("Codigo ya registrado");
                    } else {
                        Estudiante nuevo = new Estudiante(codigo, nombre);
                        arbol.insertar(nuevo);
                        odb.store(nuevo);
                        odb.commit();
                        System.out.println("Registrado");
                    }
                }
                case 2 -> {
                    // Buscar al estudiante en el árbol.
                    System.out.println("Ingrese su codigo");
                    codigo = sc.nextLine();
                    Estudiante e = arbol.buscar(codigo);
                    if (e != null) {
                        System.out.println(e.getCodigo() + " - " + e.getNombre());
                    } else {
                        System.out.println("No encontrado");
                    }
                }
                case 3 -> // Listar a los estudiantes según su codigo.
                    arbol.listar(arbol.raiz);
                case 4 -> {
                    // Ingresa en la cola al estudiante.
                    System.out.println("Ingrese su codigo");
                    codigo = sc.nextLine();
                    System.out.println("Servicio (desayuno, almuerzo o cena)");
                    servicio = sc.nextLine().trim().toLowerCase();
                    if (arbol.buscar(codigo) == null) {
                        System.out.println("Estudiante no registrado");
                    } else if (!servicio.equals("desayuno") && !servicio.equals("almuerzo") && !servicio.equals("cena")) {
                        System.out.println("Servicio invalido");
                    } else if (historial.yaRecibio(codigo, servicio, hoy)) {
                        System.out.println("Ya recibio ese servicio hoy");
                    } else if (cola.contiene(codigo, servicio)) {
                        System.out.println("Ya esta en la cola");
                    } else if ((servicio.equals("desayuno") && desayunos <= 0)
                            || (servicio.equals("almuerzo") && almuerzos <= 0)
                            || (servicio.equals("cena") && cenas <= 0)) {
                        System.out.println("No quedan raciones");
                    } else {
                        turno++;
                        cola.encolar(turno, codigo, servicio);
                        System.out.println("Turno " + turno + ", posicion " + cola.getTamaño());
                    }
                }
                case 5 -> {
                    // Atender al primero que esta en la cola.
                    if (cola.estaVacia()) {
                        System.out.println("Cola vacia");
                    } else {
                        Cola.Nodo n = cola.desencolar();
                        Atencion nueva = new Atencion(n.codigo, hoy, n.servicio);
                        historial.apilar(nueva);
                        odb.store(nueva);
                        odb.commit();
                        if (n.servicio.equals("desayuno")) {
                            desayunos--;
                        } else if (n.servicio.equals("almuerzo")) {
                            almuerzos--;
                        } else {
                            cenas--;
                        }
                        System.out.println("Atendido: turno " + n.turno + ", codigo " + n.codigo);
                    }
                }
                case 6 -> {
                    // Deshacer la última atención.
                    if (historial.estaVacia()) {
                        System.out.println("Nada que deshacer");
                    } else {
                        Atencion a = historial.desapilar();
                        odb.delete(a);
                        odb.commit();
                        if (a.getServicio().equals("desayuno")) {
                            desayunos++;
                        } else if (a.getServicio().equals("almuerzo")) {
                            almuerzos++;
                        } else {
                            cenas++;
                        }
                        System.out.println("Anulado: " + a.getCodigo());
                    }
                }
                case 7 -> {
                    // Reporte de la reparticion de raciones.
                    System.out.println("Desayuno: entregadas " + (210 - desayunos) + ", quedan " + desayunos);
                    System.out.println("Almuerzo: entregadas " + (210 - almuerzos) + ", quedan " + almuerzos);
                    System.out.println("Cena: entregadas " + (210 - cenas) + ", quedan " + cenas);
                }
                case 0 -> System.out.println("Saliendo...");
                default -> System.out.println("Opcion incorrecta, ingrese una opcion valida");
            }
        } while (opcion != 0);

        odb.close();
    }
}

/**
 * Representa a un estudiante registrado en el comedor universitario.
 */
class Estudiante {

    private String codigo;
    private String nombre;

    public Estudiante(String codigo, String nombre) {
        this.codigo = codigo;
        this.nombre = nombre;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }
}

/**
 * Representa una racion de comida entregada: a quien, en que fecha, y que
 * servicio.
 */
class Atencion {

    private String codigo;
    private String fecha;
    private String servicio;

    public Atencion(String codigo, String fecha, String servicio) {
        this.codigo = codigo;
        this.fecha = fecha;
        this.servicio = servicio;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getFecha() {
        return fecha;
    }

    public String getServicio() {
        return servicio;
    }
}

/**
 * Cola de turnos: el primero en llegar es el primero en ser atendido.
 */
class Cola {

    class Nodo {

        int turno;
        String codigo;
        String servicio;
        Nodo siguiente;

        Nodo(int turno, String codigo, String servicio) {
            this.turno = turno;
            this.codigo = codigo;
            this.servicio = servicio;
        }
    }
    private Nodo primero, ultimo;
    private int tamaño = 0;

    /**
     * Agrega un turno al final de la cola.
     *
     * @param turno es el numero del turno.
     * @param codigo es el codigo del estudiante.
     * @param servicio son los servicios de desauno, almuerzo y cena.
     */
    public void encolar(int turno, String codigo, String servicio) {
        Nodo n = new Nodo(turno, codigo, servicio);
        if (ultimo == null) {
            primero = ultimo = n;
        } else {
            ultimo.siguiente = n;
            ultimo = n;
        }
        tamaño++;
    }

    /**
     * Retorna el primer lugar de la cola.
     *
     * @return el turno retirado, o null si la cola esta vacia.
     */
    public Nodo desencolar() {
        if (primero == null) {
            return null;
        }
        Nodo n = primero;
        primero = primero.siguiente;
        if (primero == null) {
            ultimo = null;
        }
        tamaño--;
        return n;
    }

    public boolean estaVacia() {
        return primero == null;
    }

    /**
     * Verifica si el estudiante ya esta en la cola para un servicio.
     *
     * @param codigo es el codigo del estudiante
     * @param servicio servicio por el que esta el estudiante: desayunno,
     * almuerzo o cena.
     * @return true si ya esta en la cola.
     */
    public boolean contiene(String codigo, String servicio) {
        for (Nodo a = primero; a != null; a = a.siguiente) {
            if (a.codigo.equals(codigo) && a.servicio.equals(servicio)) {
                return true;
            }
        }
        return false;
    }

    /**
     * Cuenta los turnos en espera de un servicio.
     *
     * @param servicio desayuno, almuerzo o cena
     * @return cantidad de turnos en espera
     */
    public int contar(String servicio) {
        int total = 0;
        for (Nodo a = primero; a != null; a = a.siguiente) {
            if (a.servicio.equals(servicio)) {
                total++;
            }
        }
        return total;
    }

    public int getTamaño() {
        return tamaño;
    }
}

/**
 * Historial de atenciones en forma de pila : permite deshacer la última.
 */
class Pila {

    class Nodo {

        Atencion dato;
        Nodo abajo;

        Nodo(Atencion dato) {
            this.dato = dato;
        }
    }
    private Nodo tope;

    /**
     * Coloca una atencion en el tope de la pila
     *
     * @param a atencion a guardar
     */
    public void apilar(Atencion a) {
        Nodo n = new Nodo(a);
        n.abajo = tope;
        tope = n;
    }

    /**
     * Retira la atencion del tope de la pila.
     *
     * @return la ultima atencion, o null si la pila esta vacia
     */
    public Atencion desapilar() {
        if (tope == null) {
            return null;
        }
        Atencion a = tope.dato;
        tope = tope.abajo;
        return a;
    }

    public boolean estaVacia() {
        return tope == null;
    }

    /**
     * Verifica si el estudiante ya recibio un servicio en una fecha.
     *
     * @param codigo codigo del estudiante
     * @param servicio desayuno, almuerzo o cena
     * @param fecha fecha a consultar
     * @return true si ya lo recibio
     */
    public boolean yaRecibio(String codigo, String servicio, String fecha) {
        for (Nodo a = tope; a != null; a = a.abajo) {
            if (a.dato.getCodigo().equals(codigo)
                    && a.dato.getServicio().equals(servicio)
                    && a.dato.getFecha().equals(fecha)) {
                return true;
            }
        }
        return false;
    }
}

/**
 * Árbol binario de busqueda de de estudiantes, ordenados por codigo
 */
class Arbol {

    class Nodo {

        Estudiante dato;
        Nodo izq, der;

        Nodo(Estudiante dato) {
            this.dato = dato;
        }
    }
    Nodo raiz;

    /**
     * Inserta un estudiante en el árbol según su codigo.
     *
     * @param e estudiante a insertar en el arbol.
     */
    void insertar(Estudiante e) {
        if (raiz == null) {
            raiz = new Nodo(e);
            return;
        }
        Nodo actual = raiz;
        while (true) {
            if (e.getCodigo().compareTo(actual.dato.getCodigo()) < 0) {
                if (actual.izq == null) {
                    actual.izq = new Nodo(e);
                    return;
                }
                actual = actual.izq;
            } else {
                if (actual.der == null) {
                    actual.der = new Nodo(e);
                    return;
                }
                actual = actual.der;
            }
        }
    }

    /**
     * Busca un estudiante por su codigo.
     *
     * @param codigo codigo del estudiante
     * @return el estudiante encontrado, o null si no existe
     */
    Estudiante buscar(String codigo) {
        Nodo actual = raiz;
        while (actual != null) {
            int c = codigo.compareTo(actual.dato.getCodigo());
            if (c == 0) {
                return actual.dato;
            }
            if (c < 0) {
                actual = actual.izq;
            } else {
                actual = actual.der;
            }
        }
        return null;
    }

    /**
     * Muestra los estudiantes en orden ascendente de codigo (recorrido
     * inorden).
     *
     * @param nodo nodo desde donde inicia el recorrido
     */
    void listar(Nodo nodo) {
        if (nodo != null) {
            listar(nodo.izq);
            System.out.println(nodo.dato.getCodigo() + "-" + nodo.dato.getNombre());
            listar(nodo.der);
        }
    }
}
