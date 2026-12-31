import csv
import io
import json
from typing import Any

from fastapi import FastAPI, HTTPException, Response
from pydantic import BaseModel


app = FastAPI(title="Report Service")


class Student(BaseModel):
    id: int
    name: str


class Record(BaseModel):
    name: str                   # nombre de la asignatura
    academic_year: str          # curso académico, por ejemplo 2025/2026
    study_hours: float
    score: float | None = None  # nota; puede no existir


class Statistics(BaseModel):
    total_enrollments: int
    passed_subjects: int
    failed_subjects: int
    average_grade: float | str          # "N/A" si no hay notas


class Prediction(BaseModel):
    subject: str
    academic_year: str
    predicted_grade: float


class PerformanceSummary(BaseModel):
    highest_grade_subject: str
    highest_grade: float | None = None
    lowest_grade_subject: str
    lowest_grade: float | None = None
    distinct_academic_courses: int


class ReportRequest(BaseModel):
    student: Student
    records: list[Record] = []
    # Secciones opcionales añadidas por los decoradores del backend Java
    statistics: Statistics | None = None
    predictions: list[Prediction] | None = None
    performance_summary: PerformanceSummary | None = None


OPTIONAL_SECTIONS = ("statistics", "predictions", "performance_summary")


def _as_request(data: ReportRequest | dict[str, Any]) -> ReportRequest:
    return data if isinstance(data, ReportRequest) else ReportRequest.model_validate(data)


def generate_json_report(data: ReportRequest | dict[str, Any]) -> str:
    """Devuelve el informe como texto JSON; solo incluye las secciones solicitadas."""
    request = _as_request(data)
    document = request.model_dump()
    for section in OPTIONAL_SECTIONS:
        if document[section] is None:
            del document[section]
    return json.dumps(document, ensure_ascii=False)


def generate_csv_report(data: ReportRequest | dict[str, Any]) -> str:
    """Devuelve el informe como texto CSV.

    La primera tabla contiene las matrículas. Cada sección adicional se añade
    después, separada por una fila vacía y con una fila de título (#nombre).
    """
    request = _as_request(data)
    output = io.StringIO()
    writer = csv.writer(output)

    writer.writerow(["student_id", "student_name", "subject",
                     "academic_year", "study_hours", "grade"])
    for record in request.records:
        grade = "" if record.score is None else record.score
        writer.writerow([request.student.id, request.student.name, record.name,
                         record.academic_year, record.study_hours, grade])

    if request.statistics is not None:
        s = request.statistics
        writer.writerow([])
        writer.writerow(["#statistics"])
        writer.writerow(["total_enrollments", "passed_subjects",
                         "failed_subjects", "average_grade"])
        writer.writerow([s.total_enrollments, s.passed_subjects,
                         s.failed_subjects, s.average_grade])

    if request.predictions is not None:
        writer.writerow([])
        writer.writerow(["#predictions"])
        writer.writerow(["subject", "academic_year", "predicted_grade"])
        for p in request.predictions:
            writer.writerow([p.subject, p.academic_year, p.predicted_grade])

    if request.performance_summary is not None:
        m = request.performance_summary
        writer.writerow([])
        writer.writerow(["#performance_summary"])
        writer.writerow(["highest_grade_subject", "highest_grade",
                         "lowest_grade_subject", "lowest_grade",
                         "distinct_academic_courses"])
        writer.writerow([m.highest_grade_subject,
                         "" if m.highest_grade is None else m.highest_grade,
                         m.lowest_grade_subject,
                         "" if m.lowest_grade is None else m.lowest_grade,
                         m.distinct_academic_courses])

    return output.getvalue()


@app.post("/reports/{report_format}")
def generate_report(report_format: str, request: ReportRequest):
    """Genera el informe del estudiante en CSV o en JSON."""
    if report_format == "csv":
        return Response(content=generate_csv_report(request), media_type="text/csv")
    if report_format == "json":
        return Response(content=generate_json_report(request), media_type="application/json")
    raise HTTPException(status_code=400, detail="Formato no admitido: " + report_format)