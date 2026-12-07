# Fixes

Resumen de los cambios aplicados en la raiz del proyecto. Para el detalle del
comportamiento anterior, el motivo y el efecto por archivo, consulta
[Detailed_fixes.md](./Detailed_fixes.md).

| Archivo | Cambio principal |
|---|---|
| [EnrollmentController](./java-api/src/main/java/edu/example/studentperformance/EnrollmentController.java) | Convierte y serializa JSON de matriculas, agrega un PUT para editar una nota puntual y asigna respuestas HTTP por tipo de error (400/404/409/503; 500 para fallos inesperados). |
| [EnrollmentService](./java-api/src/main/java/edu/example/studentperformance/EnrollmentService.java) | Antes solo validaba horas; ahora verifica estudiante/asignatura/curso, evita matriculas duplicadas y valida notas enteras de 0..100. Agrega la actualizacion puntual de nota y el error para estudiante inexistente. `StudentRepository` sigue guardando matriculas; los otros repositorios solo comprueban referencias. |
| [Main](./java-api/src/main/java/edu/example/studentperformance/Main.java) | Conecta los tres repositorios al servicio; el guardado de matriculas sigue a cargo de `StudentRepository`. |
| [StudentRepository](./java-api/src/main/java/edu/example/studentperformance/StudentRepository.java) | Conserva matriculas al editar; inserta nuevas o actualiza las existentes por su clave compuesta y mantiene la nota previa si recibe `null`. Tambien permite cambiar una nota puntual por SQL. |
| [StudentService](./java-api/src/main/java/edu/example/studentperformance/StudentService.java) | Cambia la validacion de notas de 0..10 a enteros finitos de 0..100 al crear o editar estudiantes. |
| [PredictionClient](./java-api/src/main/java/edu/example/studentperformance/PredictionClient.java) | Elimina la sobrecarga con `Course` y el envio de ese dato no utilizado; la solicitud conserva `study_hours` y la dificultad normalizada que Python necesita. |
| [StudentController](./java-api/src/main/java/edu/example/studentperformance/StudentController.java) | Añade una validacion para evitar borrados accidentales: `PUT /students/{id}` requiere `enrollments`; si falta o es `null`, responde HTTP 400. Usa `[]` para quitar las matriculas explicitamente. No es una reduccion de codigo. |
| [app.js](./java-api/src/main/resources/static/app.js) | Añade un `gradeInput` por matricula para mostrar/recoger su nota, la envia junto a la matricula y conserva la nota previa si el campo se deja vacio; el backend decide si el valor es valido. |
| [index.html](./java-api/src/main/resources/static/index.html) | Elimina una referencia interna del texto de la seccion. |
| [style.css](./java-api/src/main/resources/static/style.css) | Da formato al campo de nota agregado al formulario. |
| [predictor_subject.py](./python-api/app/predictor/predictor_subject.py) | Redondea la prediccion a entero y conserva un maximo de 100. |
| [main.py](./python-api/app/main.py) | Declara la nota predicha como entero en el esquema de respuesta. |
| [init.sql](./db/init.sql) | Aumenta a 100 el maximo de nota permitido por la restriccion de la tabla `enrollments`. |
| [Migracion SQL](./db/migrations/2026-11-29-grade-range-100.sql) | Actualiza una vez la restriccion de bases ya inicializadas; debe ejecutarse manualmente en cada volumen existente. |

## Candidato a eliminacion (sin eliminar)

El PUT que actualiza una nota por separado y su cadena de llamadas
(`EnrollmentController` -> `EnrollmentService.updateGrade` ->
`StudentRepository.updateEnrollmentGrade`) no tienen consumidor en `app.js` ni
en `requests.http`; la interfaz actual guarda notas como parte del estudiante.
El metodo del repositorio actualiza solo la nota de la matricula identificada
por estudiante, asignatura y curso. Si recibe `null`, la pone en SQL `NULL` sin
borrar la matricula; si no encuentra esa clave, informa al servicio para que la
ruta responda 404.

Para cambiar una nota a otro valor, la interfaz actual ya envia el estudiante
completo y `saveEnrollments` actualiza la nota recibida. Si el campo queda
vacio, ese recorrido conserva la nota anterior; la ruta puntual es la que
permite borrarla sin eliminar la matricula. Por tanto, el metodo es redundante
para la edicion normal de la interfaz, pero no para clientes directos o para
ese borrado puntual. Si ningun requisito ni cliente externo necesita esa
operacion, podria eliminarse toda la cadena; se conservaria la edicion normal
del formulario. No se ha eliminado porque no se pueden descartar esos
requisitos o consumidores externos buscando solo en este repositorio. El
detalle de la sentencia SQL, su resultado y el efecto de quitarla esta en
[Detailed_fixes.md](./Detailed_fixes.md#funcion-exacta-de-updateenrollmentgrade).

## Validacion

- Maven: `BUILD SUCCESS`; no hay pruebas Java configuradas.
- Predictor: comprobado `10.8 -> 11`, limite superior y sintaxis Python.
- JavaScript y FastAPI no se pudieron ejecutar en este entorno: no estan
  instalados Node ni `fastapi`.

## Pendientes

- La migracion para volumenes MySQL existentes aun no se ha ejecutado; hasta
  entonces esos volumenes pueden conservar el antiguo maximo de 10.
- El mensaje de error de `StudentController` no identifica especificamente una
  nota invalida.
- El POST de matricula con JSON `null` podria responder 500.
- La capa Java maneja predicciones como `double`, por lo que podria serializar
  valores enteros con `.0`.

## Bonues
usar framework spring y angular o react
