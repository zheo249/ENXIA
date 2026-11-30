def calculate_predicted_grade(study_hours: float, type: str) -> float:
    """Calcula una nota ficticia para demostrar la separación de servicios."""

    if type == "dificil":
        predicted_grade = study_hours * 0.08
    if type == "media":
        predicted_grade = study_hours * 0.10
    if type == "facil":
        predicted_grade = study_hours * 0.12

    return min(round(predicted_grade, 1), 10.0)
