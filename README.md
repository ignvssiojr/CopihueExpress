
# Copihue Express

## Descripción del proyecto

Copihue Express es una aplicación de escritorio desarrollada
en Java para gestionar el registro, seguimiento y administración
de encomiendas.

El sistema permite administrar sobres, paquetes y cargas,
asociarlos a sus respectivos remitentes, calcular sus costos
y controlar sus estados de entrega.

Proyecto desarrollado para el Examen Final Transversal
de Desarrollo Orientado a Objetos (DSY1102), Duoc UC.

## Tecnologías utilizadas

- Java 21
- JavaFX
- Scene Builder
- Maven
- JDBC
- MySQL
- CSS
- IntelliJ IDEA
- Git y GitHub

## Funcionalidades

- Registro de sobres, paquetes y cargas.
- Registro de nuevos remitentes.
- Consulta de envíos registrados.
- Edición y eliminación de envíos.
- Búsqueda por código, RUT o nombre del remitente.
- Filtrado por tipo de envío.
- Cálculo automático de costos.
- Aplicación de descuentos.
- Control de capacidad de bodega.
- Validación de datos ingresados.
- Actualización de estados.
- Indicadores de cantidad, costo y peso pendiente.
- Identificación visual de los estados mediante colores.

## Arquitectura del proyecto

La aplicación utiliza la arquitectura MVC junto con
los patrones DAO y Repository.

### Modelo

Contiene las clases que representan las entidades
y características de los envíos.

- Envio
- Sobre
- Paquete
- Carga
- Remitente
- Pesable

### Vista

Contiene las interfaces gráficas desarrolladas con
JavaFX y Scene Builder.

- principal.fxml
- formulario.fxml

### Controlador

Administra los eventos y la interacción entre
el usuario y la aplicación.

- PrincipalController
- FormularioController

### DAO

Gestiona el acceso a la base de datos mediante JDBC
y sentencias SQL preparadas.

### Repository

Centraliza las operaciones del sistema y aplica
las reglas de negocio.

## Programación orientada a objetos

El proyecto incorpora los siguientes conceptos:

- Encapsulamiento.
- Abstracción.
- Herencia.
- Polimorfismo.
- Interfaces.
- Sobrescritura de métodos.
- Sobrecarga de métodos.
- Colecciones tipadas.
- Manejo de excepciones.

## Reglas de negocio

### RN1 - Estados de los envíos

Los estados disponibles son:

1. Admitido.
2. En bodega.
3. En ruta.
4. Entregado.

Un envío solamente puede mantener su estado actual
o avanzar al siguiente.

Los envíos entregados no pueden editarse ni eliminarse.

### RN2 - Límite por remitente

Cada remitente puede tener un máximo de cinco
envíos registrados, incluyendo los entregados.

### RN3 - Capacidad de bodega

La capacidad máxima de envíos no entregados es:

| Tipo | Capacidad |
|------|-----------|
| Sobre | 10 |
| Paquete | 6 |
| Carga | 3 |

### RN4 - Descuento automático

Cuando un remitente tiene tres o más envíos registrados,
se aplica un descuento del 10% a todos sus envíos.

El descuento se recalcula cuando se registra
o elimina un envío.

## Base de datos

La base de datos se denomina copihue_express
y contiene dos tablas:

- remitentes
- envios

Existe una relación de uno a muchos entre ambas tablas.

El script de creación y población se encuentra en:

sql/copihue_express.sql

## Modelo entidad-relación

![Modelo entidad-relacion](documentacion/MER_CopihueExpress.png)

## Requisitos de instalación

- JDK 21.
- IntelliJ IDEA.
- Maven.
- Servidor de base de datos compatible.
- phpMyAdmin para importar el script SQL, si se utiliza XAMPP.

## Instrucciones de instalación

1. Clonar o descargar el repositorio.
2. Abrir el proyecto con IntelliJ IDEA.
3. Configurar el JDK 21.
4. Cargar las dependencias de Maven.
5. Iniciar el servidor de base de datos.
6. Importar el archivo sql/copihue_express.sql
   en una instalación nueva.
7. Verificar la configuración de Conexion.java.
8. Ejecutar la clase Launcher.java.

## Ejecución

La clase principal para iniciar la aplicación es:

org.example.aplicacion.Launcher

También se puede ejecutar mediante el objetivo de Maven:

    mvn javafx:run

## Datos de demostración

La base de datos incluye los siguientes datos ficticios:

- Cuatro remitentes.
- Dos sobres.
- Dos paquetes.
- Dos cargas.
- Envíos en los cuatro estados disponibles.

Los indicadores iniciales son:

| Indicador | Valor |
|-----------|-------|
| Envíos registrados | 6 |
| Costo total | $250.800 |
| Peso pendiente | 335 kg |

## Estructura del proyecto

    CopihueExpress/
    ├── documentacion/
    │   └── MER_CopihueExpress.png
    ├── sql/
    │   └── copihue_express.sql
    ├── src/
    │   └── main/
    │       ├── java/
    │       │   └── org/example/
    │       │       ├── aplicacion/
    │       │       ├── config/
    │       │       ├── controlador/
    │       │       ├── dao/
    │       │       ├── modelo/
    │       │       └── repository/
    │       └── resources/
    │           ├── estilos/
    │           └── vistas/
    ├── .gitignore
    ├── pom.xml
    └── README.md

## Contexto académico

- Institución: Duoc UC.
- Carrera: Ingeniería en Informática.
- Asignatura: Desarrollo Orientado a Objetos.
- Código: DSY1102.
- Año: 2026.
