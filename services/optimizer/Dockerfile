# TODO: Generate the complete Dockerfile.


FROM python:3.12-slim AS runtime

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    PIP_NO_CACHE_DIR=1

RUN addgroup --system optimizer \
    && adduser --system --ingroup optimizer optimizer

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY pyproject.toml .
COPY src ./src

RUN pip install --no-cache-dir .

USER optimizer

EXPOSE 8000

CMD ["uvicorn", "optimizer.main:app", "--host", "0.0.0.0", "--port", "8000"]