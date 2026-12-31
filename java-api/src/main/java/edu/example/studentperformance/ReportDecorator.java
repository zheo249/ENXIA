/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package edu.example.studentperformance;
import java.util.*;
/**
 *
 * @author UX54060
 */
public abstract class ReportDecorator extends AcademicReport {
    protected final AcademicReport wrapped;

    protected ReportDecorator(AcademicReport wrapped) {
        super(Objects.requireNonNull(wrapped, "El informe a decorar es obligatorio").getStudentId());
        this.wrapped = wrapped;
    }

    @Override
    public String getFormat() {
        return wrapped.getFormat();
    }

    @Override
    public String getContentType() {
        return wrapped.getContentType();
    }

    @Override
    public String getFileExtension() {
        return wrapped.getFileExtension();
    }

    @Override
    public Map<String, Object> getAdditionalSections(Student student) {
        // Conserva todo lo anterior; cada subclase añade solo lo suyo.
        return new LinkedHashMap<>(wrapped.getAdditionalSections(student));
    }
}