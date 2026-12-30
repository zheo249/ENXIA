import json
import csv
import io

from app.main import generate_json_report

def test_json_report_is_not_null():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_json_report(student_data)
    assert report is not None

def test_json_report_is_valid_json():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_json_report(student_data)

    result = json.loads(report)
    assert isinstance(result, dict)

def test_json_report_contains_student_information():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert result["student"]["id"] == 1
    assert result["student"]["name"] == "Ana"

def test_json_report_contains_all_enrollments():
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

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert len(result["records"]) == 2
    assert result["records"][0]["name"] == "Matemáticas"
    assert result["records"][1]["name"] == "Programación"

def test_json_report_handles_empty_enrollments():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": []
    }

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert result["student"]["name"] == "Ana"
    assert result["records"] == []

def test_json_report_preserves_null_grades():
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

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert result["records"][0]["score"] is None

def test_json_report_preserves_study_hours():
    student_data = {
            "student": {"id": 1, "name": "Ana"},
            "records": [{ "name": "Matemáticas",
                "academic_year": "2025/2026",
                "study_hours": 8.5,
                "score": 9.0
            }]
    }
    report = generate_json_report(student_data)
    result = json.loads(report)
    assert result["records"][0]["study_hours"] == 8.5

def test_json_report_contains_academic_statistics():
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

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert result["statistics"]["total_enrollments"] == 3
    assert result["statistics"]["passed_subjects"] == 2
    assert result["statistics"]["failed_subjects"] == 1
    assert result["statistics"]["average_grade"] == 7.5

def test_json_report_contains_academic_predictions():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [],
        "predictions": [
            {
                "subject": "Matemáticas",
                "academic_year": "2025/2026",
                "predicted_grade": 8.5
            },
            {
                "subject": "Programación",
                "academic_year": "2025/2026",
                "predicted_grade": 9.0
            }
        ]
    }

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert len(result["predictions"]) == 2
    assert result["predictions"][0]["subject"] == "Matemáticas"
    assert result["predictions"][0]["predicted_grade"] == 8.5
    assert result["predictions"][1]["subject"] == "Programación"
    assert result["predictions"][1]["predicted_grade"] == 9.0

def test_json_report_contains_performance_summary():
    student_data = {
        "student": {"id": 1, "name": "Ana"},
        "records": [],
        "performance_summary": {
            "highest_grade_subject": "Matemáticas",
            "highest_grade": 9.5,
            "lowest_grade_subject": "Historia",
            "lowest_grade": 5.0,
            "distinct_academic_courses": 2
        }
    }

    report = generate_json_report(student_data)
    result = json.loads(report)

    assert result["performance_summary"]["highest_grade_subject"] == "Matemáticas"
    assert result["performance_summary"]["highest_grade"] == 9.5
    assert result["performance_summary"]["lowest_grade_subject"] == "Historia"
    assert result["performance_summary"]["lowest_grade"] == 5.0
    assert result["performance_summary"]["distinct_academic_courses"] == 2


