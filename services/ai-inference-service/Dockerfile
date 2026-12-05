# syntax=docker/dockerfile:1
FROM ghcr.io/astral-sh/uv:0.10.0 AS uv
FROM python:3.12-slim

WORKDIR /app

ENV PYTHONDONTWRITEBYTECODE=1 \
    PYTHONUNBUFFERED=1 \
    YOLO_CONFIG_DIR=/tmp/Ultralytics \
    YOLO_AUTOINSTALL=false \
    PATH="/opt/venv/bin:$PATH"

ARG AI_ACCELERATOR=cpu

RUN apt-get update && apt-get install -y --no-install-recommends \
    libgomp1 \
    && rm -rf /var/lib/apt/lists/*

COPY pyproject.toml uv.lock ./

# Mount uv temporarily; no uv binary or persistent package cache in the final image.
RUN --mount=from=uv,source=/uv,target=/bin/uv \
    case "$AI_ACCELERATOR" in cpu|cu130) ;; *) echo "Unsupported AI_ACCELERATOR: $AI_ACCELERATOR" >&2; exit 1 ;; esac \
    && UV_PROJECT_ENVIRONMENT=/opt/venv UV_PYTHON_DOWNLOADS=never UV_LINK_MODE=copy \
       uv sync --locked --no-cache --no-dev --no-install-project --extra "$AI_ACCELERATOR"

RUN useradd --create-home appuser \
    && mkdir -p /tmp/Ultralytics \
    && chown appuser:appuser /tmp/Ultralytics

COPY --chown=appuser:appuser app ./app

USER appuser

CMD ["python", "app/main.py"]
