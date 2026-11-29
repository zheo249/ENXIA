# Registro detallado de cambios

Ultima actualizacion: 2026-11-28

Este documento es un registro de modificaciones respecto al codigo anterior,
no una guia general del funcionamiento de la aplicacion. Cada entrada indica
que cambio se hizo, que comportamiento anterior reemplaza y que problema o
mejora busca. Los enlaces son relativos a este archivo y abren el archivo
afectado.

El alcance es la raiz del proyecto. `ENXIA-repo/` no se ha modificado.

## Cambios aplicados

### Backend Java

#### [EnrollmentController](./java-api/src/main/java/edu/example/studentperformance/EnrollmentController.java)

- **Lectura de matriculas (GET).** Antes, `toJson` construia manualmente cada
  objeto de respuesta y solo incluia `subjectId`. Ahora serializa la lista con
  Gson. El cambio evita omitir del JSON campos existentes del modelo, como el
  curso, las horas, la asignatura y la calificacion.
- **Creacion de matriculas (POST).** Antes, `parseEnrollmentFromJson` devolvia
  un `Enrollment` vacio, sin copiar al objeto los valores enviados por el
  cliente. Ahora `gson.fromJson` transforma el cuerpo JSON en un `Enrollment`,
  permitiendo que el servicio reciba esos datos para validarlos y guardarlos.
- **Actualizacion directa de calificacion (PUT).** Se agrega una rama para la
  ruta `/api/students/{studentId}/enrollments/{subjectId}/{courseId}`. La
  expresion regular exige esa estructura con tres IDs numericos; `split("/")`
  separa la ruta y `Integer.parseInt` convierte los segmentos a IDs. El cuerpo
  se lee como JSON y se obtiene `grade`: si falta o es `null`, el valor enviado
  al servicio queda `null`; si contiene un numero, se convierte a `Double`.
  Despues se llama a `EnrollmentService.updateGrade` y, si termina bien, se
  devuelve HTTP 200. Asi un cliente puede cambiar solo la nota de una matricula
  sin enviar el estudiante completo. La rama requiere metodo PUT; la interfaz
  actual de `app.js` no la llama y sigue editando mediante `PUT /students/{id}`.
- **Bloque `catch`.** El bloque convierte excepciones en respuestas HTTP para
  que el cliente no reciba siempre un error interno generico:
  `JsonParseException` y `NumberFormatException` se traducen a 400 con un
  mensaje de JSON/IDs invalidos; `IllegalArgumentException` ya se capturaba
  antes y sigue devolviendo 400 para errores de validacion; `NotFoundException`
  devuelve 404, `ConflictException` 409 y `DataAccessException` 503. El ultimo
  `catch (Exception)` conserva un 500 para fallos no previstos. La captura
  especifica de `NumberFormatException` tambien le da un mensaje mas adecuado;
  antes ya podia quedar cubierta por `IllegalArgumentException`.
- **Respuesta de ruta no encontrada.** Antes se enviaba un 404 sin cuerpo. Ahora
  se envia JSON con la propiedad `error`. En conjunto, los estados y mensajes
  permiten que clientes como `app.js` presenten la causa del fallo.
- **Dependencia:** no se agrego una biblioteca nueva en este cambio. Gson ya
  estaba declarado en `java-api/pom.xml` y se utiliza en otros controladores.

#### [EnrollmentService](./java-api/src/main/java/edu/example/studentperformance/EnrollmentService.java)

- **Dependencias y responsabilidad.** Antes, el constructor recibia solo
  `StudentRepository`; ahora tambien recibe `SubjectRepository` y
  `CourseRepository`. Son repositorios, no entidades. `StudentRepository`
  continua siendo quien lee y guarda estudiantes y matriculas. Los otros dos
  se usan solo para comprobar con `findById` que las referencias existan: este
  servicio no crea, modifica ni borra asignaturas o cursos. Esas operaciones
  corresponden a `SubjectService`/`SubjectController` y
  `CourseService`/`CourseController`.
- **Consulta: `getStudentEnrollments`.** Antes devolvia directamente la lista
  de `findEnrollmentsByStudentId`, incluso si el ID no correspondia a un
  estudiante. Ahora primero busca el estudiante y lanza `NotFoundException` si
  no existe; asi la API puede distinguir “estudiante inexistente” de “estudiante
  existente sin matriculas”. Hay una oportunidad de simplificacion pendiente:
  `StudentRepository.findById` ya carga la lista de matriculas, y el metodo
  despues vuelve a consultarla. Reutilizar `student.getEnrollments()` podria
  evitar esa consulta repetida conservando el resultado funcional.
- **Creacion: `createEnrollment`.** Antes solo rechazaba horas negativas. Si el
  estudiante existia, inicializaba su lista si hacia falta, agregaba la
  matricula y actualizaba el estudiante; si no existia, terminaba sin informar
  el fallo. Ahora valida que las horas no sean negativas, que los IDs de
  asignatura/curso sean positivos, que la nota sea `null` o un numero finito,
  entero y entre 0 y 100, y que asignatura, curso y estudiante existan. Tambien
  busca una matricula con la misma asignatura y curso para impedir duplicados.
  Cuando todo es valido, agrega la matricula al estudiante y guarda el cambio
  mediante `StudentRepository`. El objetivo es detectar datos y referencias
  invalidas antes de intentar persistirlos, y responder con errores explicitos.
- **Actualizacion: `updateGrade`.** Este metodo no existia antes. Comprueba que
  exista el estudiante, valida la nota con la misma regla (admite `null` para
  quitarla) y solicita a `StudentRepository.updateEnrollmentGrade` que modifique
  solo la fila de esa matricula. Si el repositorio no encuentra la combinacion
  estudiante/asignatura/curso, lanza `NotFoundException`. El cambio evita
  necesitar una actualizacion completa del estudiante para cambiar una nota.
- **Regla compartida: `validateGrade`.** Metodo privado nuevo que concentra la
  validacion de la nota para creacion y actualizacion directa. Rechaza valores
  no finitos, decimales y valores fuera de 0..100; permite `null` porque una
  matricula puede no tener nota. La excepcion de validacion se convierte en
  HTTP 400 en `EnrollmentController`. No se agregaron bibliotecas externas.

#### [Main](./java-api/src/main/java/edu/example/studentperformance/Main.java)

- La creacion de `EnrollmentService` ahora le pasa `StudentRepository`,
  `SubjectRepository` y `CourseRepository`. `Main` actua como punto de
  ensamblaje: crea las dependencias y las conecta al servicio. El cambio
  permite las comprobaciones de existencia agregadas al servicio. El guardado
  y la lectura de matriculas siguen a cargo de `StudentRepository`; las otras
  dos dependencias solo permiten comprobar que existan la asignatura y el curso.

#### [StudentRepository](./java-api/src/main/java/edu/example/studentperformance/StudentRepository.java)

- **Actualizacion completa de estudiante.** Antes, `update` ejecutaba
  `DELETE FROM enrollments WHERE student_id = ?`: eliminaba todas las
  matriculas de ese estudiante (no las de toda la base) antes de insertar la
  lista recibida. Si el cliente omitia una matricula o su nota, podia perderse
  informacion que se queria conservar.
- **Reconciliacion selectiva.** Ahora `reconcileEnrollments` obtiene las claves
  de asignatura/curso recibidas, consulta las matriculas existentes de ese
  estudiante y borra solo las claves que ya no estan en la peticion. Las
  eliminaciones estan limitadas por estudiante, asignatura y curso. Asi, una
  actualizacion no elimina matriculas de otros estudiantes ni las matriculas
  del estudiante que siguen incluidas.
- **Persistencia de las matriculas recibidas.** `saveEnrollments` usa
  `INSERT ... ON DUPLICATE KEY UPDATE`. La clave primaria de `enrollments` en
  `db/init.sql` es `(student_id, subject_id, course_id)`, por lo que la
  sentencia puede distinguir una matricula nueva de una ya existente.
  Los cinco `?` son parametros de un `PreparedStatement`, rellenados con los
  IDs, las horas y la nota de cada objeto `Enrollment`; no se concatenan esos
  valores dentro del SQL. Si la clave no existe, inserta la fila. Si ya existe,
  `ON DUPLICATE KEY UPDATE` actualiza las horas y decide la nota con `CASE`:
  `VALUES(grade)` representa la nota que se intentaba insertar; si es `NULL`,
  conserva `enrollments.grade`, y si no, reemplaza la nota almacenada. Por tanto,
  una nota `0` se guarda como `0`, mientras que un `NULL` recibido durante esta
  sincronizacion significa “conservar la nota previa”, no borrarla. Esto evita
  perder una calificacion cuando la peticion de edicion no la incluye. La
  operacion se ejecuta en lote (`addBatch`/`executeBatch`) para las matriculas
  de la lista.
- **Atomicidad.** La actualizacion del estudiante, la reconciliacion y el
  guardado ocurren dentro de la transaccion existente. Se hace `commit` al
  completar todo y `rollback` si hay un error SQL, evitando dejar aplicada solo
  una parte de la actualizacion.
- **Edicion puntual de nota.** Se agrega
  `updateEnrollmentGrade(studentId, subjectId, courseId, grade)`. Ejecuta un
  `UPDATE` parametrizado sobre una sola fila identificada por la clave de la
  matricula, en vez de cargar y guardar de nuevo todas las matriculas. Guarda
  SQL `NULL` si se solicita borrar la nota y devuelve si encontro una fila.
  `EnrollmentService` usa ese resultado para responder cuando la matricula no
  existe. La ruta PUT que llama a este metodo esta disponible en el backend,
  aunque la interfaz actual no la utiliza. La utilidad y la posible retirada
  de este metodo se detallan en la seccion de codigo candidato a eliminacion.

#### [StudentController](./java-api/src/main/java/edu/example/studentperformance/StudentController.java)

- `PUT /students/{id}` ahora exige que el cuerpo incluya `enrollments` y que
  su valor no sea `null`. Si falta, es `null` o el cuerpo esta vacio, responde
  HTTP 400 antes de actualizar al estudiante. Esto evita que una peticion
  incompleta se interprete como una lista vacia y borre todas sus matriculas.
- `"enrollments": []` sigue siendo valido para borrar las matriculas de forma
  explicita. `POST /students` no cambia.
- Esta validacion agrega una comprobacion en el controlador para proteger los
  datos; no es una reduccion de codigo ni cambia el resto del flujo de edicion.

#### [StudentService](./java-api/src/main/java/edu/example/studentperformance/StudentService.java)

- La validacion `isValid` se aplica al crear y actualizar estudiantes. Antes
  rechazaba notas `NaN`, negativas o superiores a 10, pero aceptaba otros
  decimales dentro de ese intervalo. Ahora exige una nota finita, entera y
  dentro de 0..100, alineada con la escala solicitada y con la validacion de
  `EnrollmentService`.
- Si la nota no cumple la regla, el servicio rechaza el objeto; el controlador
  devuelve HTTP 400. El texto de error del controlador aun no identifica
  especificamente que la nota fue el campo invalido; esta discrepancia queda
  anotada en pendientes.

#### [PredictionClient](./java-api/src/main/java/edu/example/studentperformance/PredictionClient.java)

- Se elimina la sobrecarga que aceptaba un objeto `Course` y enviaba ese objeto
  en el JSON. Ningun llamador proporcionaba el curso y el servicio Python solo
  utiliza `study_hours` y `type`, asi que la peticion mantiene los datos que el
  predictor necesita sin ese parametro redundante.
- `requestPrediction` sigue normalizando la dificultad, enviando un `POST` a
  `/predict`, comprobando que la respuesta sea HTTP 200 y leyendo
  `predicted_grade`. El flujo de prediccion no cambia; se reduce la API del
  cliente Java a la unica forma de llamada utilizada.

### Interfaz web

#### [app.js](./java-api/src/main/resources/static/app.js)

- El mapa de matriculas cargadas ahora conserva tanto las horas como la nota.
  Antes solo retenia las horas; con el cambio, el formulario puede mostrar la
  nota ya guardada al editar un estudiante.
- En `renderStudentSubjectCheckboxes` se añade un `gradeInput` numerico por
  asignatura. Su `id` lo vincula con esa asignatura, se deshabilita cuando no
  esta seleccionada y, al editar, se rellena con la calificacion guardada. Se
  añade a la misma fila que el nombre de la asignatura y las horas. Esto permite
  introducir o revisar la nota de cada matricula concreta; no es una nota
  general del estudiante ni la prediccion automatica de Python.
- `collectEnrollmentsFromForm` lee el `gradeInput` y adjunta `grade` al objeto
  de esa matricula que se envia en el JSON del estudiante. Un campo vacio se
  representa como `null`. Al editar, si llega `null` y existe una nota previa
  para esa asignatura y curso, `saveStudent` conserva la nota anterior en vez
  de borrarla. El backend recibe asi los datos necesarios para guardar o
  validar la nota junto a la matricula correspondiente.
- Se retiro la validacion JavaScript de rango 0..100 y de numero entero, y se
  quitaron los atributos `min` y `max`. `step="any"` evita que el navegador
  bloquee decimales antes de enviar la peticion. El backend debe aceptar o
  rechazar la nota y la interfaz muestra el error recibido mediante
  `showApiError`.
- Esta eliminacion de validacion de negocio aplica a la nota. La interfaz
  conserva otras comprobaciones, por ejemplo las horas de estudio y la
  seleccion de curso.

#### [index.html](./java-api/src/main/resources/static/index.html)

- Se quito "(HU-04)" del texto de la leyenda de la seccion de asignaturas y
  horas. Es un cambio de presentacion, sin efecto sobre los datos ni las rutas.

#### [style.css](./java-api/src/main/resources/static/style.css)

- Se agrego una regla de ancho para `.enrollment-grade-input` (90 px), para que
  el nuevo control de nota encaje en la fila de matricula. No cambia validacion
  ni persistencia.

### Predictor Python

#### [predictor_subject.py](./python-api/app/predictor/predictor_subject.py)

- Antes, la funcion devolvia el resultado decimal de multiplicar las horas por
  el factor de dificultad; solo si superaba 100 lo reemplazaba por `100.0`.
  Ahora devuelve `min(round(predicted_grade), 100)`: la prediccion queda como
  entero y sigue teniendo un tope superior de 100. Por ejemplo, 10.8 se devuelve
  como 11.
- `round()` de Python redondea al entero mas cercano y, en empates exactos de
  `.5`, aplica redondeo al par mas cercano. La firma tambien corrige el tipo de
  dificultad de `float` a `str` y declara el retorno como `int`.

#### [main.py](./python-api/app/main.py)

- El tipo de `PredictionResponse.predicted_grade` cambia de `float` a `int`,
  alineando el esquema HTTP de FastAPI con el resultado entero del predictor.

### Esquema de base de datos

#### [init.sql](./db/init.sql)

- Antes, la restriccion `chk_enrollments_grade` rechazaba cualquier nota mayor
  que 10. Esto no coincidia con las validaciones Java, que ya permitian notas
  enteras de 0 a 100; por eso una nota como 75 podia pasar el servicio y aun asi
  ser rechazada al insertarse en MySQL.
- El maximo de la restriccion ahora es 100. Se mantiene el minimo de 0 y se
  sigue permitiendo `NULL` para matriculas sin nota.
- Este archivo solo crea las tablas cuando MySQL inicializa un volumen nuevo.
  `compose.yaml` conserva los datos en un volumen nombrado, por lo que cambiar
  `init.sql` no actualiza por si solo una base ya inicializada.

#### [2026-11-29-grade-range-100.sql](./db/migrations/2026-11-29-grade-range-100.sql)

- Migracion de un solo uso para una base existente que aun tenga el limite 10.
  Elimina y vuelve a crear `chk_enrollments_grade` con maximo 100; no borra ni
  transforma filas de estudiantes o matriculas.
- Debe ejecutarse una vez contra cada base ya inicializada. No se ha ejecutado
  contra una instancia MySQL desde esta sesion; hasta aplicarla, una base
  existente puede seguir rechazando notas de 11 a 100.

## Codigo candidato a eliminacion (no eliminado)

La revision de referencias locales no encontro llamadas desde `app.js` ni
`requests.http` a la ruta de actualizacion puntual. El unico recorrido
encontrado dentro del codigo Java es la llamada del controlador al servicio y
del servicio al repositorio, detallada abajo. Esto indica que el bloque no tiene
un consumidor local actualmente; no demuestra que no existan consumidores
externos ni que la especificacion de la practica no lo exija. Por eso se marca
como candidato, no como codigo ya eliminado.

### Ruta PUT de actualizacion puntual de nota

- [EnrollmentController](./java-api/src/main/java/edu/example/studentperformance/EnrollmentController.java),
  lineas **53-66**: rama que atiende
  `PUT /api/students/{studentId}/enrollments/{subjectId}/{courseId}`. Lee los
  IDs de la URL y `grade` del JSON y llama a `EnrollmentService.updateGrade`.
- [EnrollmentService](./java-api/src/main/java/edu/example/studentperformance/EnrollmentService.java),
  lineas **56-64**: `updateGrade`, unico punto de llamada que verifica el
  estudiante, valida la nota y delega la escritura. La busqueda local encontro
  que solo la rama anterior llama a este metodo.
- [StudentRepository](./java-api/src/main/java/edu/example/studentperformance/StudentRepository.java),
  lineas **156-172**: `updateEnrollmentGrade`, metodo SQL que actualiza una
  matricula puntual. Recibe los IDs de estudiante, asignatura y curso, ademas
  de la nota; ejecuta `UPDATE enrollments SET grade = ?` limitado por los tres
  IDs, que identifican la clave de esa matricula. No carga ni reemplaza el
  estudiante ni cambia las horas de estudio. La busqueda local encontro que
  solo `updateGrade` lo llama.
- [EnrollmentController](./java-api/src/main/java/edu/example/studentperformance/EnrollmentController.java),
  linea **4**: el import de `JsonObject` solo se utiliza para leer el cuerpo de
  esa rama PUT; si se elimina la ruta, ese import tambien deja de ser necesario.

### Funcion exacta de `updateEnrollmentGrade`

- El metodo prepara un `UPDATE` con `PreparedStatement`; la nota y los tres IDs
  se asignan como parametros, no se concatenan en el SQL. Si `grade` es
  `null`, usa `setNull` con `Types.DOUBLE`, lo que guarda SQL `NULL` y borra la
  calificacion sin borrar la matricula. Si no es `null`, guarda el valor con
  `setDouble`.
- `executeUpdate()` devuelve el numero de filas afectadas. El metodo devuelve
  `true` si encontro y actualizo la combinacion de IDs, y `false` si no habia
  una matricula con esa clave. `EnrollmentService.updateGrade` transforma ese
  `false` en `NotFoundException`, que el controlador responde como HTTP 404.
  Un error SQL se convierte en `DataAccessException` y se trata como error de
  acceso a datos en el controlador.
- Por tanto, es una operacion estrecha: cambia solamente la nota de una
  matricula concreta. Su ventaja es no tener que enviar ni sincronizar el
  estudiante entero; su capacidad exclusiva en el flujo actual es poder dejar
  la nota en `NULL` manteniendo la matricula existente.

### Por que parece no usarse y que se perderia al quitarlo

- La busqueda en el `app.js` actual encontro que el formulario guarda el objeto
  completo mediante `POST /students` o `PUT /students/{id}` (la seleccion de URL
  y metodo esta alrededor de las lineas **279-280**). Ese flujo incluye la nota
  en la matricula y la guarda mediante `StudentService` y
  `StudentRepository.update`/`saveEnrollments`; no necesita la ruta puntual.
- Para cambiar una nota existente por otro valor, el flujo completo de la
  interfaz ya es suficiente: manda el estudiante con sus matriculas, y
  `saveEnrollments` reemplaza la nota existente cuando recibe un valor no nulo.
  En cambio, al dejar vacio el campo, la interfaz manda `null` y el guardado
  completo lo interpreta como “conservar la nota previa”. La ruta puntual es
  distinta: interpreta ese `null` como “borrar la nota”. Por eso el formulario
  actual no usa `updateEnrollmentGrade` para editar una nota, pero el metodo
  permite una operacion adicional que no ofrece el formulario: limpiar solo la
  nota sin quitar la matricula.
- La busqueda en `requests.http` no encontro una peticion a la ruta PUT puntual.
  La busqueda de referencias Java solo encontro la cadena de llamadas descrita
  arriba. Esto no puede descartar aplicaciones o clientes fuera de este
  repositorio.
- Si no hay requisito de API ni cliente externo que necesite esta operacion
  puntual, se podrian retirar juntos la rama PUT, `updateGrade`,
  `updateEnrollmentGrade` y el import `JsonObject`. La edicion ordinaria de
  notas desde la interfaz se conservaria: seguiria enviando el estudiante
  completo y guardando los valores no nulos.
- Al quitar esa cadena, los clientes perderian la posibilidad de actualizar
  una sola nota sin enviar el estudiante completo y de ponerla en `NULL`
  mediante una operacion puntual. La interfaz actual no permite borrar solo la
  nota dejando vacio el campo (lo conserva); todavia se podria quitar y volver
  a crear la matricula sin nota, pero seria una operacion distinta y mas amplia.
- **Criterio practico:** para el uso actual limitado a la interfaz, este metodo
  no es necesario para cambiar o corregir una nota; es redundante para ese
  recorrido. Conviene conservarlo si la especificacion requiere la ruta
  puntual, si algun cliente directo la usa, o si se quiere ofrecer una forma
  directa de limpiar la nota sin borrar la matricula. La busqueda en el
  repositorio no puede confirmar que no existan esos requisitos o clientes
  externos.
- No se deben quitar por este motivo `validateGrade` de `EnrollmentService` ni
  los `catch` de errores: la validacion tambien se usa al crear matriculas y
  los manejadores atienden las rutas GET/POST existentes.
- Las lineas indicadas corresponden a la version inspeccionada el 2026-11-29;
  pueden cambiar si se edita el archivo.

## Verificaciones realizadas

- `mvn -f java-api/pom.xml test`: `BUILD SUCCESS`; Maven indico que el proyecto
  no tiene fuentes de pruebas Java configuradas.
- Prueba directa de `calculate_predicted_grade`: comprobados `10.8 -> 11`, el
  limite superior de 100 y el resultado para dificultad alta.
- `ast.parse` valido la sintaxis de los dos archivos Python modificados.
- `git diff --check` no reporto errores de formato en los cambios revisados.
- No se valido la sintaxis de JavaScript porque `node` no esta instalado.
- No se ejecuto el endpoint/modelo de FastAPI porque `fastapi` no esta
  instalado en el entorno.

## Pendientes y discrepancias detectadas

- **Aplicacion de la migracion SQL:** el esquema inicial ya acepta notas de
  0..100 y se agrego una migracion para las bases existentes. La migracion aun
  debe ejecutarse una vez en cada base persistente que se haya inicializado con
  el limite anterior de 10.
- **Mensaje HTTP 400 generico:** `StudentController` devuelve el mismo texto
  sobre nombre/horas cuando `StudentService.isValid` rechaza el estudiante,
  aunque el campo invalido sea la nota.
- **Cuerpo `null` en POST de matricula:** `EnrollmentController` puede recibir
  `null` de Gson y luego provocar una excepcion de puntero nulo; su captura
  generica puede devolver HTTP 500 en vez de HTTP 400.
- **Representacion decimal tras Java:** Python responde un entero, pero
  `PredictionClient`, `StudentService` y `StudentController` manejan la
  prediccion como `double`. La API Java podria serializar una nota entera como,
  por ejemplo, `11.0`, aunque su valor matematico sea entero.
