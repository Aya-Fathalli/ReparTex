# =============================================================
# ReparTex — Image du service Python d'estimation (FastAPI)
# =============================================================

FROM python:3.12-slim
WORKDIR /app

# Dépendances d'abord (mises en cache tant que requirements.txt ne change pas)
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY scoring_service.py .

EXPOSE 8000
CMD ["uvicorn", "scoring_service:app", "--host", "0.0.0.0", "--port", "8000"]
