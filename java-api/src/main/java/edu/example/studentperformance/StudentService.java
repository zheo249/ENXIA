package edu.example.studentperformance;

import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class StudentService {
    public static final String DEFAULT_STRATEGY = "difficulty";
    public static final Set<String> STRATEGIES = Set.of("basic", "difficulty", "history");

    private final StudentRepository repository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final PredictionClient predictionClient;
    private final AcademicEventManager eventManager;

    public StudentService(StudentRepository repository,
            SubjectRepository subjectRepository,
            CourseRepository courseRepository,
            PredictionClient predictionClient,
            AcademicEventManager eventManager) {
        this.repository = repository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.predictionClient = predictionClient;
        this.eventManager = eventManager;
    }

    public List<Student> getAllStudents() {
        return repository.findAll();
    }

    public Student getStudent(int id) {
        return repository.findById(id);
    }

    public Student createStudent(Student student) {
        if (!isValid(student)) {
            return null;
        }
        
        student.setName(student.getName().trim());
        Student createdStudent = repository.create(student);

        if (createdStudent != null && createdStudent.getEnrollments() != null) {
            for (Enrollment enrollment : createdStudent.getEnrollments()) {

                AcademicEvent enrollmentEvent = new AcademicEvent(
                        AcademicEvent.EventType.NEW_ENROLLMENT,
                        createdStudent.getId(),
                        "Nueva matrícula registrada. Asignatura: "
                        + enrollment.getSubjectId()
                        + ", curso: " + enrollment.getCourseId()
                );

                eventManager.notifyObservers(enrollmentEvent);

                if (enrollment.getGrade() != null) {
                    AcademicEvent gradeEvent = new AcademicEvent(
                            AcademicEvent.EventType.NEW_GRADE,
                            createdStudent.getId(),
                            "Nueva calificación registrada: "
                            + enrollment.getGrade()
                            + ". Asignatura: " + enrollment.getSubjectId()
                            + ", curso: " + enrollment.getCourseId()
                    );

                    eventManager.notifyObservers(gradeEvent);
                }
            }
        }

        return createdStudent;
    }

    public Student updateStudent(int id, Student student) {
        Student previousStudent = repository.findById(id);

        if (previousStudent == null) {
            return null;
        }

        if (!isValid(student)) {
            return null;
        }
        
        student.setName(student.getName().trim());
        Student updatedStudent = repository.update(id, student);

        // Solo notificamos si el guardado se ha completado correctamente.
        if (updatedStudent != null) {
            detectEnrollmentAndGradeEvents(previousStudent, updatedStudent);
        }

        return updatedStudent;
    }

    private void detectEnrollmentAndGradeEvents(
            Student previousStudent, Student updatedStudent) {

        if (updatedStudent.getEnrollments() == null) {
            return;
        }

        List<Enrollment> previousEnrollments = previousStudent.getEnrollments();

        for (Enrollment newEnrollment : updatedStudent.getEnrollments()) {

            Enrollment previousEnrollment = null;

            if (previousEnrollments != null) {
                for (Enrollment oldEnrollment : previousEnrollments) {
                    if (oldEnrollment.getSubjectId() == newEnrollment.getSubjectId()
                            && oldEnrollment.getCourseId() == newEnrollment.getCourseId()) {
                        previousEnrollment = oldEnrollment;
                        break;
                    }
                }
            }

            // Si no existía, se ha creado una matrícula nueva.
            if (previousEnrollment == null) {
                AcademicEvent event = new AcademicEvent(
                        AcademicEvent.EventType.NEW_ENROLLMENT,
                        updatedStudent.getId(),
                        "Nueva matrícula registrada. Asignatura: "
                        + newEnrollment.getSubjectId()
                        + ", curso: " + newEnrollment.getCourseId()
                );

                eventManager.notifyObservers(event);
            }

            Double oldGrade = previousEnrollment == null
                    ? null : previousEnrollment.getGrade();

            Double newGrade = newEnrollment.getGrade();

            if (newGrade == null) {
                continue;
            }

            AcademicEvent.EventType eventType = null;
            String description = null;

            if (oldGrade == null) {
                eventType = AcademicEvent.EventType.NEW_GRADE;
                description = "Nueva calificación registrada: " + newGrade
                        + ". Asignatura: " + newEnrollment.getSubjectId()
                        + ", curso: " + newEnrollment.getCourseId();

            } else if (Double.compare(oldGrade, newGrade) != 0) {
                eventType = AcademicEvent.EventType.GRADE_UPDATED;
                description = "Calificación modificada de " + oldGrade
                        + " a " + newGrade
                        + ". Asignatura: " + newEnrollment.getSubjectId()
                        + ", curso: " + newEnrollment.getCourseId();
            }

            if (eventType != null) {
                AcademicEvent event = new AcademicEvent(
                        eventType,
                        updatedStudent.getId(),
                        description
                );

                eventManager.notifyObservers(event);
            }
        }
    }

    public boolean deleteStudent(int id) {
        return repository.delete(id);
    }

    public List<com.google.gson.JsonObject> predictAllSubjects(int studentId, String strategy)
            throws IOException, InterruptedException {

        Student student = repository.findById(studentId);

        if (student == null) {
            return null;
        }

        List<com.google.gson.JsonObject> results = new java.util.ArrayList<>();

        if (student.getEnrollments() != null && !student.getEnrollments().isEmpty()) {
            for (Enrollment enrollment : student.getEnrollments()) {
                Subject subject = subjectRepository.findById(enrollment.getSubjectId());

                if (subject != null) {
                    double grade = predictionClient.requestPrediction(
                            enrollment.getStudyHours(),
                            subject.getDifficulty(),
                            strategy,
                            previousGrades(student, enrollment)
                    ).predictedGrade();
                    com.google.gson.JsonObject item = new com.google.gson.JsonObject();
                    item.addProperty("subjectId", subject.getId());
                    item.addProperty("subjectName", subject.getName());
                    item.addProperty("difficulty", subject.getDifficulty());
                    item.addProperty("studyHours", enrollment.getStudyHours());
                    item.addProperty("predictedGrade", grade);
                    results.add(item);
                }
            }
        }

        return results;
    }

    /**
     * Mantiene compatibilidad con GET /students/{id}/prediction.
     */
    public PredictionResult predictGrade(int id, String strategy) throws IOException, InterruptedException {
        Student student = repository.findById(id);

        if (student == null) {
            return null;
        }

        if (student.getEnrollments() != null && !student.getEnrollments().isEmpty()) {
            Enrollment first = student.getEnrollments().get(0);
            Subject subject = subjectRepository.findById(first.getSubjectId());
            String difficulty = (subject != null) ? subject.getDifficulty() : "media";
            return predictionClient.requestPrediction(
                    first.getStudyHours(), difficulty, strategy, previousGrades(student, first));
        }

        return predictionClient.requestPrediction(
                student.getStudyHours(), "media", strategy, previousGrades(student, null));
    }

    private List<Double> previousGrades(Student student, Enrollment current) {
        List<Double> grades = new java.util.ArrayList<>();
        if (student.getEnrollments() != null) {
            for (Enrollment enrollment : student.getEnrollments()) {
                if (enrollment != current && enrollment.getGrade() != null) {
                    grades.add(enrollment.getGrade());
                }
            }
        }
        return grades;
    }

    private boolean isValid(Student student) {
        if (student == null) {
            return false;
        }
        

        if (student.getName() == null || student.getName().trim().isEmpty()) {
            return false;
        }

        if (Double.isNaN(student.getStudyHours()) || student.getStudyHours() < 0) {
            return false;
        }

        if (student.getEnrollments() != null) {
            Set<String> seenEnrollments = new HashSet<>();

            for (Enrollment enrollment : student.getEnrollments()) {
                if (enrollment == null) {
                    return false;
                }

                if (enrollment.getSubjectId() <= 0 || enrollment.getCourseId() <= 0) {
                    return false;
                }

                if (!seenEnrollments.add(
                        enrollment.getSubjectId() + ":" + enrollment.getCourseId())) {
                    return false;
                }

                Double grade = enrollment.getGrade();

                if (grade != null && (!Double.isFinite(grade)
                        || grade < 0 || grade > 10)) {
                    return false;
                }

                if (Double.isNaN(enrollment.getStudyHours())
                        || enrollment.getStudyHours() < 0) {
                    return false;
                }

                if (subjectRepository.findById(enrollment.getSubjectId()) == null) {
                    return false;
                }

                if (courseRepository.findById(enrollment.getCourseId()) == null) {
                    return false;
                }
            }
        }

        return true;
    }
}
