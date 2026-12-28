# Proyecto_final_java
# Sistema de Comedor Universitario

Aplicación de consola en Java para controlar la atención y las raciones diarias de un comedor universitario.

## Funciones

1. Registrar estudiantes
2. Buscar un estudiante por su código
3. Listar estudiantes ordenados por código
4. Ingresar a la cola de atención
5. Atender al primero de la cola
6. Deshacer la última atención
7. Ver el reporte de raciones

Cada servicio (desayuno, almuerzo y cena) tiene 210 raciones por día.

## Estructuras de datos

| Estructura | Clase | Uso |
|---|---|---|
| Árbol binario de búsqueda | `Arbol` | Guardar y buscar estudiantes por código |
| Cola (FIFO) | `Cola` | Atender en orden de llegada |
| Pila (LIFO) | `Pila` | Deshacer la última atención |

## Tecnologías

- Java (proyecto de NetBeans configurado con JDK 27)
- NeoDatis ODB 1.9.30.689 (base de datos orientada a objetos)

## Cómo ejecutar

1. Clonar el repositorio:
   ```
   git clone https://github.com/Brus0303/Proyecto_final_java.git
   ```
2. Abrir el proyecto en NetBeans.
3. Agregar `neodatis-odb-1.9.30.689.jar` en **Libraries → Add JAR/Folder**.
4. Ejecutar `SistemaComedor.java`.

Los datos se guardan en el archivo `comedor.odb`.

## Autores

- Brus Kennedi Ccora Mallqui
- Xiomara Chanca Martinez
- Abner Noe Espiritu Bedoya

