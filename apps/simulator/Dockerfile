# TODO: Generate the complete Dockerfile.
FROM python:3.12-slim AS runtime

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PYTHONPATH=/app/src

WORKDIR /app

RUN addgroup --system simulator \
    && adduser --system --ingroup simulator simulator

COPY requirements.txt .
RUN pip install --no-cache-dir --disable-pip-version-check -r requirements.txt

COPY pyproject.toml .
COPY src ./src
COPY README.md .

RUN chown -R simulator:simulator /app

USER simulator

ENTRYPOINT ["python", "-m", "simulator.main"]