
# Pruebas funcionales - Copihue Express

## 1. Objetivo

Verificar el correcto funcionamiento de la aplicación,
sus operaciones CRUD, validaciones, reglas de negocio,
persistencia de datos e interfaz gráfica.

## 2. Entorno de pruebas

- Java 21.
- JavaFX.
- IntelliJ IDEA.
- Scene Builder.
- JDBC.
- XAMPP.
- phpMyAdmin.
- Windows.
- Base de datos: copihue_express.

## 3. Pruebas de operaciones CRUD

| ID | Prueba | Resultado esperado | Estado |
|----|--------|--------------------|--------|
| PF01 | Registrar un sobre | Guardar correctamente | Aprobada |
| PF02 | Registrar un paquete | Guardar correctamente | Aprobada |
| PF03 | Registrar una carga | Guardar correctamente | Aprobada |
| PF04 | Registrar nuevo remitente | Guardar remitente y envio | Aprobada |
| PF05 | Consultar envios | Mostrar registros existentes | Aprobada |
| PF06 | Editar un envio | Actualizar los datos | Aprobada |
| PF07 | Eliminar un envio | Eliminar previa confirmacion | Aprobada |
| PF08 | Cancelar formulario | Cerrar sin guardar | Aprobada |

## 4. Pruebas de validaciones

| ID | Prueba | Dato ingresado | Resultado |
|----|--------|---------------|-----------|
| PV01 | Codigo duplicado | PQ-000002 | Rechazado |
| PV02 | Codigo incorrecto | PQ-123 | Rechazado |
| PV03 | Descripcion obligatoria | Campo vacio | Rechazado |
| PV04 | Cantidad de hojas | 101 | Rechazado |
| PV05 | Peso de paquete | 31 kg | Rechazado |
| PV06 | Peso de carga | 30 kg | Rechazado |
| PV07 | Cantidad de bultos | 11 | Rechazado |
| PV08 | Formato de RUT | 123456 | Rechazado |
| PV09 | Formato de telefono | 12345 | Rechazado |
| PV10 | Campos numericos vacios | Sin valor | Rechazado |

Las validaciones impiden almacenar datos incorrectos
y muestran mensajes informativos al usuario.

## 5. Pruebas de reglas de negocio

### RN1 - Estados de los envios

Se utilizo el paquete PQ-000001 para comprobar
la actualizacion de estados.

Secuencia comprobada:

En bodega -> En ruta -> Entregado

Una vez entregado, se realizaron los siguientes intentos:

| Prueba | Resultado |
|--------|-----------|
| Editar envio entregado | Operacion bloqueada |
| Eliminar envio entregado | Operacion bloqueada |
| Actualizar peso pendiente | Disminucion de 8 kg |

El peso pendiente paso de 128 kg a 120 kg.

### RN2 - Limite de envios por remitente

Se utilizo el remitente ficticio 99999999-K.

Se registraron cinco envios asociados al remitente,
incluyendo un envio entregado.

Al intentar registrar un sexto envio, el sistema
mostro el siguiente mensaje:

"El remitente ya tiene 5 envios registrados".

Resultado: restriccion aplicada correctamente.

### RN3 - Capacidad maxima de bodega

La capacidad definida es:

| Tipo | Maximo de envios no entregados |
|------|-------------------------------|
| Sobre | 10 |
| Paquete | 6 |
| Carga | 3 |

Se realizo una prueba de capacidad para cargas
desde la interfaz grafica.

Al alcanzar el limite de tres cargas no entregadas,
el sistema debe impedir nuevos registros de este tipo.

Resultado de la prueba de cargas: aprobada.

### RN4 - Descuento automatico

Se comprobo el descuento del 10% cuando un remitente
alcanza tres envios registrados.

| Codigo | Costo original | Costo con descuento |
|--------|---------------:|--------------------:|
| SB-000001 | $7.200 | $6.480 |
| PQ-000001 | $10.800 | $9.720 |
| CG-000001 | $102.000 | $91.800 |
| Total | $120.000 | $108.000 |

Resultado: descuento aplicado correctamente.

## 6. Pruebas de busqueda y filtros

| Prueba | Resultado esperado |
|--------|--------------------|
| Buscar por codigo | Mostrar coincidencias |
| Buscar por RUT | Mostrar envios del remitente |
| Buscar por nombre | Mostrar coincidencias |
| Filtrar por Sobre | Mostrar solamente sobres |
| Filtrar por Paquete | Mostrar solamente paquetes |
| Filtrar por Carga | Mostrar solamente cargas |
| Seleccionar Todos | Mostrar todos los tipos |

La busqueda y los filtros se actualizan en tiempo real.

## 7. Pruebas de interfaz grafica

| Componente | Resultado |
|------------|-----------|
| Apertura del formulario | Correcto |
| Carga de remitentes | Correcto |
| Seleccion del tipo de envio | Correcto |
| Habilitacion dinamica de campos | Correcto |
| Bloqueo de campos durante edicion | Correcto |
| Estilos CSS de la ventana principal | Correcto |
| Estilos CSS del formulario | Correcto |
| Formato de moneda chilena | Correcto |

### Colores de estados

| Estado | Color |
|--------|-------|
| Admitido | Azul claro |
| En bodega | Amarillo claro |
| En ruta | Naranjo claro |
| Entregado | Verde claro |

## 8. Datos finales de demostracion

| Codigo | Tipo | Estado | Costo |
|--------|------|--------|------:|
| CG-000001 | Carga | Admitido | $91.800 |
| CG-000002 | Carga | En ruta | $120.000 |
| PQ-000001 | Paquete | Entregado | $9.720 |
| PQ-000002 | Paquete | En bodega | $19.800 |
| SB-000001 | Sobre | Admitido | $6.480 |
| SB-000002 | Sobre | Admitido | $3.000 |

### Indicadores finales

| Indicador | Resultado |
|-----------|-----------|
| Remitentes registrados | 4 |
| Envios registrados | 6 |
| Sobres | 2 |
| Paquetes | 2 |
| Cargas | 2 |
| Costo total | $250.800 |
| Peso pendiente | 335 kg |

## 9. Persistencia de datos

Los registros se almacenan en la base de datos mediante
JDBC y la implementacion de los patrones DAO y Repository.

Se verifico la recuperacion de los registros al ejecutar
nuevamente la aplicacion.

La estructura y los datos finales se encuentran en:

sql/copihue_express.sql

## 10. Conclusion

Las pruebas realizadas permitieron comprobar las
principales funcionalidades de Copihue Express,
incluyendo las operaciones CRUD, validaciones,
restricciones de negocio y actualizacion de indicadores.

Las pruebas manuales se realizaron durante el desarrollo
utilizando datos ficticios.
