from .predictor_subject_strategies import (
    BasicStrategy,
    DifficultyStrategy,
    HistoryStrategy,
    PredictionStrategy,
)

DEFAULT_STRATEGY = "difficulty"

STRATEGIES = {
    "basic": BasicStrategy(),
    "difficulty": DifficultyStrategy(),
    "history": HistoryStrategy(),
}


def get_strategy(name: str) -> PredictionStrategy:
    """Devuelve la estrategia indicada o falla si no existe."""
    try:
        return STRATEGIES[name]
    except KeyError as error:
        raise ValueError("Unknown strategy: " + name) from error
