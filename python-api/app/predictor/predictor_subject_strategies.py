from abc import ABC, abstractmethod


class PredictionStrategy(ABC):                  # el contrato
    @abstractmethod
    def calcular(self, study_hours: float, difficulty: str,
                 history: list[float]) -> float:
        """Devuelve la nota estimada, de 0 a 10.

        study_hours: horas de estudio de la asignatura.
        difficulty:  "facil", "media" o "dificil".
        history:     notas anteriores del estudiante (0-10); lista vacía si no tiene.
        """


def calculate_predicted_grade(study_hours: float, difficulty: str) -> float:
    """Calcula la nota base con la fórmula original ajustada por dificultad."""
    multiplier = {
        "dificil": 0.08,
        "media": 0.10,
        "facil": 0.12,
    }[difficulty]
    return min(round(study_hours * multiplier, 1), 10.0)


class BasicStrategy(PredictionStrategy):
    """Usa solo las horas de estudio: 0,1 puntos por hora, como mucho 10."""

    def calcular(self, study_hours: float, difficulty: str, history: list[float]) -> float:
        return min(round(study_hours * 0.10, 1), 10.0)


class DifficultyStrategy(PredictionStrategy):
    """Usa horas y dificultad, manteniendo el cálculo original."""

    def calcular(self, study_hours: float, difficulty: str, history: list[float]) -> float:
        return calculate_predicted_grade(study_hours, difficulty)


class HistoryStrategy(PredictionStrategy):
    """Combina la predicción por dificultad con el promedio de notas anteriores."""

    def calcular(self, study_hours: float, difficulty: str, history: list[float]) -> float:
        by_difficulty = calculate_predicted_grade(study_hours, difficulty)
        if not history:
            return by_difficulty
        average = sum(history) / len(history)
        return min(round((average + by_difficulty) / 2, 1), 10.0)
