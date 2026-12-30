import json
import csv
import io

from app.main import generate_csv_report

def test_csv_report_is_not_null():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_csv_report(student_data)

    assert report is not None

def test_csv_report_contains_expected_headers():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_csv_report(student_data)
    reader = csv.reader(io.StringIO(report))

    headers = next(reader)

    assert headers == [
        "student_id", "student_name", "subject",
        "academic_year", "study_hours", "grade"
    ]

def test_csv_report_contains_student_information():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [
            {
                "name": "Matemáticas",
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": 9.0
            }
        ]
    }

    report = generate_csv_report(student_data)
    reader = csv.DictReader(io.StringIO(report))

    row = next(reader)
    assert row["student_id"] == "1"
    assert row["student_name"] == "Ana"

def test_csv_report_contains_all_enrollments():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [
            {
                "name": "Matemáticas",
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": 9.0
            },
            {
                "name": "Programación",
                "academic_year": "2025/2026",
                "study_hours": 6.0,
                "score": 7.5
            }
        ]
    }

    report = generate_csv_report(student_data)
    reader = csv.DictReader(io.StringIO(report))

    rows = list(reader)
    assert len(rows) == 2
    assert rows[0]["subject"] == "Matemáticas"
    assert rows[1]["subject"] == "Programación"

def test_csv_report_handles_empty_enrollments():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_csv_report(student_data)
    reader = csv.reader(io.StringIO(report))

    rows = list(reader)

    assert report is not None
    assert len(rows) == 1
    assert rows[0] == [
        "student_id",
        "student_name",
        "subject",
        "academic_year",
        "study_hours",
        "grade"
    ]

def test_csv_report_handles_missing_grades():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [
            {
                "name": "Matemáticas",
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": None
            }
        ]
    }

    report = generate_csv_report(student_data)
    reader = csv.DictReader(io.StringIO(report))

    row = next(reader)
    assert row["grade"] == ""

def test_csv_report_preserves_study_hours():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [
            {
                "name": "Matemáticas",
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": 9.0
            }
        ]
    }

    report = generate_csv_report(student_data)
    reader = csv.DictReader(io.StringIO(report))

    row = next(reader)
    assert float(row["study_hours"]) == 8.5

def test_csv_report_handles_special_characters():
    student_data = {
        "student": {"id": 1, "name": 'Ana "María", López'},
        "records": [
            {
                "name": 'Matemáticas, "nivel avanzado"',
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": 9.0
            }
        ]
    }

    report = generate_csv_report(student_data)
    reader = csv.DictReader(io.StringIO(report))

    row = next(reader)

    assert row["student_name"] == 'Ana "María", López'
    assert row["subject"] == 'Matemáticas, "nivel avanzado"'

def test_csv_report_contains_academic_statistics():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [],
        "statistics": {
            "total_enrollments": 3,
            "passed_subjects": 2,
            "failed_subjects": 1,
            "average_grade": 7.5
        }
    }

    report = generate_csv_report(student_data)

    assert "#statistics" in report
    assert "total_enrollments,passed_subjects,failed_subjects,average_grade" in report
    assert "3,2,1,7.5" in report

def test_csv_report_contains_all_additional_sections():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [],
        "statistics": {
            "total_enrollments": 3,
            "passed_subjects": 2,
            "failed_subjects": 1,
            "average_grade": 7.5
        },
        "predictions": [
            {
                "subject": "Matemáticas",
                "academic_year": "2025/2026",
                "predicted_grade": 8.5
            }
        ],
        "performance_summary": {
            "highest_grade_subject": "Matemáticas",
            "highest_grade": 9.5,
            "lowest_grade_subject": "Historia",
            "lowest_grade": 5.0,
            "distinct_academic_courses": 2
        }
    }

    report = generate_csv_report(student_data)

    assert "#statistics" in report
    assert "#predictions" in report
    assert "#performance_summary" in report

    assert "3,2,1,7.5" in report
    assert "Matemáticas,2025/2026,8.5" in report
    assert "Matemáticas,9.5,Historia,5.0,2" in report