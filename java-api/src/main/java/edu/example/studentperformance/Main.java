package edu.example.studentperformance;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetSocketAddress;

/**
 * Punto de entrada que crea los objetos de la aplicación y arranca el servidor HTTP.
 */
public class Main {
    public static void main(String[] args) throws IOException {

        // Obtenemos la configuracion centralizada.
        AppConfig config = AppConfig.getInstance();

        // Las dependencias se conectan de forma explícita para mostrar la relación entre capas.
        Database database = new Database();
        StudentRepository repository = new StudentRepository(database);
        SubjectRepository subjectRepository = new SubjectRepository(database);
        CourseRepository courseRepository = new CourseRepository(database);
        
        // HU-03: Sistema de notificaciones mediante Observer
        NotificationRepository notificationRepository = new NotificationRepository(database);
        ActivityRepository activityRepository = new ActivityRepository(database);
        AcademicEventManager eventManager = new AcademicEventManager();
        eventManager.addObserver(new NotificationObserver(notificationRepository));
        eventManager.addObserver(new ActivityObserver(activityRepository));

        // en desarrollo local se utiliza localhost.
        String predictionServiceUrl = config.getPredictionServiceUrl();
        PredictionClient predictionClient = new PredictionClient(predictionServiceUrl);
        StudentService service = new StudentService(repository, subjectRepository, courseRepository, predictionClient, eventManager);
        StudentController controller = new StudentController(service);

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/students", controller);
        server.createContext("/notifications",
            new NotificationController(notificationRepository));
        
        SubjectService subjectService = new SubjectService(subjectRepository);
        SubjectController subjectController = new SubjectController(subjectService);
        server.createContext("/subjects", subjectController);
        
        CourseService courseService = new CourseService(courseRepository);
        server.createContext("/courses", new CourseController(courseService));

        // --- GESTIÓN DE MATRÍCULAS E HISTORIAL (HU-02 Tarea 2) ---
        EnrollmentService enrollmentService =
                new EnrollmentService(repository, subjectRepository, courseRepository, eventManager);
        new EnrollmentController(enrollmentService, server);

        // HU-06: informes academicos. El controlador solo conoce la fachada; la fachada
        // coordina la factoria, el repositorio y el adaptador del microservicio Python.
        ReportClient reportClient = new ReportClient(config.getReportServiceUrl());
        ReportGenerator reportGenerator = new PythonReportAdapter(reportClient);
        AcademicReportFacade reportFacade = new AcademicReportFacade(repository, courseRepository, predictionClient,  reportGenerator);
        server.createContext("/reports", new ReportController(reportFacade));

        server.createContext("/", new StaticFileHandler());
        server.start();

        System.out.println("Student Performance Predictor is running at http://localhost:8080");
    }
}