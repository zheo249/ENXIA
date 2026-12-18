package edu.example.studentperformance;

import java.util.List;

public class EnrollmentService {

    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;
    private final CourseRepository courseRepository;
    private final AcademicEventManager eventManager;

    public EnrollmentService(StudentRepository studentRepository,
                             SubjectRepository subjectRepository,
                             CourseRepository courseRepository,
                             AcademicEventManager eventManager) {
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
        this.courseRepository = courseRepository;
        this.eventManager = eventManager;
    }

    public List<Enrollment> getStudentEnrollments(int studentId) {
        if (studentRepository.findById(studentId) == null) {
            throw new NotFoundException("Estudiante no encontrado");
        }
        return studentRepository.findEnrollmentsByStudentId(studentId);
    }

    
public void createEnrollment(int studentId, Enrollment enrollment) {
    if (enrollment.getStudyHours() < 0) {
        throw new IllegalArgumentException(
                "Las horas de estudio no pueden ser negativas.");
    }

    if (enrollment.getSubjectId() <= 0 || enrollment.getCourseId() <= 0) {
        throw new IllegalArgumentException(
                "La asignatura y el curso académico son obligatorios.");
    }

    validateGrade(enrollment.getGrade());

    if (subjectRepository.findById(enrollment.getSubjectId()) == null) {
        throw new NotFoundException("Asignatura no encontrada");
    }

    if (courseRepository.findById(enrollment.getCourseId()) == null) {
        throw new NotFoundException("Curso académico no encontrado");
    }

    Student student = studentRepository.findById(studentId);

    if (student == null) {
        throw new NotFoundException("Estudiante no encontrado");
    }

    for (Enrollment existing : student.getEnrollments()) {
        if (existing.getSubjectId() == enrollment.getSubjectId()
                && existing.getCourseId() == enrollment.getCourseId()) {
            throw new ConflictException(
                    "La matrícula ya existe para esa asignatura y curso académico");
        }
    }

    // Guardamos primero la matrícula.
    student.getEnrollments().add(enrollment);

    Student updatedStudent = studentRepository.update(studentId, student);

    // Si el guardado no se completa, no generamos eventos.
    if (updatedStudent == null) {
        throw new IllegalStateException("No se pudo guardar la matrícula.");
    }

    // Notificamos la nueva matrícula.
    AcademicEvent enrollmentEvent = new AcademicEvent(
            AcademicEvent.EventType.NEW_ENROLLMENT,
            studentId,
            "Nueva matrícula registrada. Asignatura: "
                    + enrollment.getSubjectId()
                    + ", curso: " + enrollment.getCourseId()
    );

    eventManager.notifyObservers(enrollmentEvent);

    // Si también se ha registrado una calificación, notificamos ese evento.
    if (enrollment.getGrade() != null) {
        AcademicEvent gradeEvent = new AcademicEvent(
                AcademicEvent.EventType.NEW_GRADE,
                studentId,
                "Nueva calificación registrada: "
                        + enrollment.getGrade()
                        + ". Asignatura: " + enrollment.getSubjectId()
                        + ", curso: " + enrollment.getCourseId()
        );

        eventManager.notifyObservers(gradeEvent);
    }
}


    private void validateGrade(Double grade) {
        if (grade != null && (!Double.isFinite(grade)
                || grade < 0 || grade > 10)) {
            throw new IllegalArgumentException(
                    "La calificación debe ser un número entre 0 y 10 (se permiten decimales)");
        }
    }
}
