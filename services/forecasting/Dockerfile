# TODO: Generate the complete Dockerfile.

FROM python:3.12-slim

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1

WORKDIR /app

RUN addgroup --system forecasting && \
    adduser --system --ingroup forecasting forecasting

COPY requirements.txt pyproject.toml ./

RUN pip install --upgrade pip && \
    pip install .

COPY src ./src

RUN chown -R forecasting:forecasting /app

USER forecasting

EXPOSE 8085

CMD ["uvicorn", "forecasting.main:app", "--host", "0.0.0.0", "--port", "8085"]