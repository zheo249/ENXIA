# Predictor del rendimiento de estudiantes

Student Performance Predictor es un ejemplo para aprender arquitectura de software en el aula. Un navegador utiliza una API HTTP en Java para gestionar estudiantes, la API almacena los estudiantes en MySQL y coordina las peticiones, y un servicio independiente en Python calcula una nota prevista ficticia. Este diseño deliberadamente pequeño permite observar las responsabilidades de presentación, negocio, almacenamiento y servicios externos sin introducir infraestructura de producción.

## Arquitectura

```text
Navegador (HTML, CSS, JavaScript)
            |
            | HTTP en el puerto 8080
            v
API Java (HttpServer y JDBC)
            |
            | JDBC en el puerto 3306
            v
Base de datos MySQL
            |
            | POST /predict en el puerto 8000
            v
API de predicción en Python (FastAPI)
```

El navegador se comunica únicamente con Java. Java también sirve el frontend, por lo que el ejemplo utiliza un único origen en el navegador y no necesita configuración CORS. Gson es la única dependencia de Java; Maven la descarga y proporciona comandos reproducibles para compilar y ejecutar el proyecto, pero Maven no forma parte de la lección.

## Requisitos previos

- JDK 21 o posterior
- Maven 3.9 o posterior
- Python 3.11 o posterior
- Docker (para MySQL, incluso al ejecutar Java y Python en local)

## Ejecución en línea de comandos

Abre la carpeta del repositorio. Primero arranca solo MySQL (queda publicado en el puerto 3307 del equipo):

```text
docker compose up -d mysql
```

Después, abre dos terminales.

En la primera terminal, inicia Python. Los siguientes comandos de PowerShell funcionan en Windows:

```powershell
cd python-api
python -m venv .venv
.venv\Scripts\Activate.ps1
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --reload --port 8000
```

En macOS o Linux, activa el entorno con:

```bash
cd python-api
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --reload --port 8000
```

En la segunda terminal, inicia Java:

```text
cd java-api
mvn compile exec:java
```

Abre estas direcciones:

- Aplicación web: <http://localhost:8080>
- Documentación interactiva de la API de Python: <http://localhost:8000/docs>

Los datos se guardan en MySQL, en un volumen de Docker (`mysql-data`), y se conservan aunque se detengan o reinicien los contenedores. Para borrarlos y empezar de cero: `docker compose down -v`.

## Ejecución con Docker Compose

Como alternativa a la ejecución manual, puedes construir e iniciar los servicios de Java y Python desde la raíz del repositorio:

```text
docker compose up --build
```

Abre la aplicación en <http://localhost:8080>. La documentación interactiva del servicio de Python continúa disponible en <http://localhost:8000/docs>. Dentro de Docker, Java utiliza el nombre de servicio `python-service` para comunicarse con Python y `mysql` para comunicarse con la base de datos.

La configuración de MySQL (usuario, contraseña, nombre de la base de datos) tiene valores por defecto en `compose.yaml`; para cambiarlos copia `.env.example` como `.env`. El esquema de tablas está en `db/init.sql` y solo se aplica al crear el volumen: tras modificarlo, ejecuta `docker compose down -v` y vuelve a levantar los servicios.

Para detener y eliminar los contenedores:

```text
docker compose down
```

Después de modificar el código o las dependencias, vuelve a construir las imágenes con:

```text
docker compose up --build
```

## Ejemplos de la API

PowerShell:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8080/students -ContentType "application/json" -Body '{"name":"Ana","studyHours":5}'
Invoke-RestMethod -Uri http://localhost:8080/students
Invoke-RestMethod -Uri http://localhost:8080/students/1/prediction
Invoke-RestMethod -Method Put -Uri http://localhost:8080/students/1 -ContentType "application/json" -Body '{"name":"Ana","studyHours":6,"enrollments":[]}'
Invoke-RestMethod -Method Delete -Uri http://localhost:8080/students/1
```

Bash:

```bash
curl -X POST http://localhost:8080/students -H 'Content-Type: application/json' -d '{"name":"Ana","studyHours":5}'
curl http://localhost:8080/students
curl http://localhost:8080/students/1/prediction
curl -X PUT http://localhost:8080/students/1 -H 'Content-Type: application/json' -d '{"name":"Ana","studyHours":6,"enrollments":[]}'
curl -X DELETE http://localhost:8080/students/1
```

`PUT /students/{id}` exige el campo `enrollments`, porque la lista recibida sustituye a las matrículas guardadas: si falta, Java responde `400`. Para dejar al estudiante sin matrículas se envía `"enrollments": []`.

Para llamar directamente a Python mientras se explica la separación entre servicios:

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8000/predict -ContentType "application/json" -Body '{"study_hours":50,"type":"media"}'
```

El resultado es `5.0` (la nota va de 0 a 10). Se obtiene mediante la fórmula didáctica ficticia `min(10, study_hours * factor)`, donde `factor` depende de la dificultad (`dificil` = 0,08; `media` = 0,10; `facil` = 0,12), así que en una asignatura media hacen falta 100 horas para llegar a un 10. No procede de un modelo entrenado ni constituye una predicción científicamente válida.

## Servicio de informes (HU-05)

Los informes los genera un segundo microservicio Python, `report-api`, independiente del de predicciones. Para ejecutarlo en local, en una tercera terminal:

```bash
cd report-api
python3 -m venv .venv
source .venv/bin/activate
python -m pip install -r requirements.txt
python -m uvicorn app.main:app --reload --port 8001
```

Con `docker compose up --build` se inicia junto al resto (`report-service`, puerto 8001). Ejemplo: `POST http://localhost:8001/reports/csv` (o `/reports/json`) con `{"student":{"id":1,"name":"Ana"},"records":[{"name":"Física","academic_year":"2025/2026","study_hours":40,"score":3.2}]}`.

Java y Python llaman distinto a los datos (`enrollments` / `records`, `subjectName` / `name`, `courseName` / `academic_year`, `grade` / `score`), así que `PythonReportAdapter` los traduce. Implementa la interfaz `ReportGenerator` y usa `ReportClient` para hablar con Python.

## Puntos de control didácticos

1. **REST básico:** comienza con `Student`, un `HttpServer` de Java, un `HashMap` y las operaciones de colección `GET /students` y `POST /students`. Utiliza los ejemplos de la API para explicar JSON, los métodos HTTP y los códigos de estado.
2. **Capas y CRUD:** separa `StudentController`, `StudentService` y `StudentRepository`; añade las operaciones de consulta, actualización y eliminación, junto con la interfaz HTML. El controlador contiene la lógica de presentación, el servicio mantiene las reglas de negocio y el repositorio es responsable del almacenamiento. Esto se parece a algunas ideas de MVC, pero una API HTTP no proporciona automáticamente una vista MVC tradicional.
3. **Servicios y predicción:** ejecuta FastAPI de forma independiente, llámala mediante `PredictionClient` y expone `GET /students/{id}/prediction`. Detén Python y repite una predicción para mostrar la respuesta `503` de Java. Dos programas que se comunican demuestran la descomposición en servicios, pero no todas las propiedades operativas de un sistema de microservicios de producción.


![Flujo de funcionamiento](flujo.png)

El repositorio mantiene una única versión final del código en lugar de tres carpetas duplicadas. Utiliza commits o etiquetas de Git para conservar estos puntos de control durante una secuencia didáctica en directo.

## Contrato REST

| Método | Ruta | Estado correcto | Propósito |
| --- | --- | --- | --- |
| GET | `/students` | `200` | Listar estudiantes |
| GET | `/students/{id}` | `200` | Consultar un estudiante |
| POST | `/students` | `201` | Crear un estudiante |
| PUT | `/students/{id}` | `200` | Actualizar un estudiante |
| DELETE | `/students/{id}` | `204` | Eliminar un estudiante |
| GET | `/students/{id}/prediction` | `200` | Solicitar una predicción ficticia |
| POST | `/predict` de Python | `200` | Calcular una predicción ficticia |

Java devuelve `400` cuando la entrada no es válida, `404` para un estudiante o una ruta desconocidos, `405` para un método no permitido y `503` cuando el servicio de Python o la base de datos no están disponibles.


