import csv
import io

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


class ReportRequest(BaseModel):
    student: Student
    records: list[Record] = []


@app.post("/reports/{report_format}")
def generate_report(report_format: str, request: ReportRequest):
    """Genera el informe del estudiante en CSV o en JSON."""
    if report_format == "csv":
        output = io.StringIO()
        writer = csv.writer(output)
        writer.writerow(["student_id", "student_name", "subject",
                         "academic_year", "study_hours", "grade"])
        for record in request.records:
            grade = "" if record.score is None else record.score
            writer.writerow([request.student.id, request.student.name, record.name,
                             record.academic_year, record.study_hours, grade])
        return Response(content=output.getvalue(), media_type="text/csv")

    if report_format == "json":
        return request.model_dump()

    raise HTTPException(status_code=400, detail="Formato no admitido: " + report_format)
