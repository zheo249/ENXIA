package edu.example.studentperformance;

import java.util.List;

public class SubjectService {

    private final SubjectRepository repository;

    public SubjectService(SubjectRepository repository) {
        this.repository = repository;
    }

    public List<Subject> getAllSubjects() {
        return repository.findAll();
    }

    public Subject getSubject(int id) {
        Subject subject = repository.findById(id);
        if (subject == null) {
            throw new NotFoundException("Asignatura no encontrada: " + id);
        }
        return subject;
    }

    public Subject createSubject(Subject subject) {
        validateAndNormalize(subject);
        ensureNoDuplicateName(subject.getName(), null);
        return repository.create(subject);
    }

    public Subject updateSubject(int id, Subject subject) {
        Subject existing = getSubject(id);
        validateAndNormalize(subject);
        ensureNoDuplicateName(subject.getName(), existing.getId());
        subject.setId(id);
        Subject updated = repository.update(id, subject);
        if (updated == null) {
            throw new NotFoundException("Asignatura no encontrada: " + id);
        }
        return updated;
    }

    public void deleteSubject(int id) {
        getSubject(id);
        try {
            boolean deleted = repository.delete(id);
            if (!deleted) {
                throw new NotFoundException("Asignatura no encontrada: " + id);
            }
        } catch (DataAccessException exception) {
            throw new ConflictException(
                    "No se puede eliminar la asignatura porque tiene matrículas asociadas");
        }
    }

    private void validateAndNormalize(Subject subject) {
        if (subject == null) {
            throw new IllegalArgumentException("La asignatura no puede estar vacía");
        }
        if (subject.getName() == null || subject.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }
        String difficulty = subject.getDifficulty();
        if (!"EASY".equals(difficulty)
                && !"MEDIUM".equals(difficulty)
                && !"HARD".equals(difficulty)) {
            throw new IllegalArgumentException("La dificultad debe ser fácil, media o difícil");
        }
        subject.setName(subject.getName().trim());
    }

    private void ensureNoDuplicateName(String normalizedName, Integer currentId) {
        for (Subject existing : repository.findAll()) {
            if (existing.getName() == null) {
                continue;
            }
            boolean sameId = currentId != null && existing.getId() == currentId;
            if (!sameId && existing.getName().trim().equalsIgnoreCase(normalizedName)) {
                throw new ConflictException("Ya existe una asignatura con ese nombre");
            }
        }
    }
}