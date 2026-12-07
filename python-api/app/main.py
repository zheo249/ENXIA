from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field

from .predictor import DEFAULT_STRATEGY, get_strategy


app = FastAPI(title="Student Prediction Service")


class PredictionRequest(BaseModel):
    study_hours: float = Field(ge=0)
    type: str = Field(..., pattern="^(dificil|media|facil)$")
    strategy: str = DEFAULT_STRATEGY
    history: list[float] = Field(default_factory=list)

class PredictionResponse(BaseModel):
    predicted_grade: float
    strategy: str



@app.post("/predict", response_model=PredictionResponse)
def predict_grade(request: PredictionRequest) -> PredictionResponse:
    """Calcula la predicción con la estrategia pedida."""
    try:
        strategy = get_strategy(request.strategy)
    except ValueError as error:
        raise HTTPException(status_code=400, detail=str(error)) from error

    predicted_grade = strategy.calcular(request.study_hours, request.type, request.history)
    return PredictionResponse(predicted_grade=predicted_grade, strategy=request.strategy)
