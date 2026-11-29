def calculate_predicted_grade(study_hours: float, type: str) -> int:
    """Calcula una nota ficticia para demostrar la separación de servicios."""

    if type == "dificil":
        predicted_grade = study_hours * 0.8
    if type == "media":
        predicted_grade = study_hours * 1.0
    if type == "facil":
        predicted_grade = study_hours * 1.2

    return min(round(predicted_grade), 100)
