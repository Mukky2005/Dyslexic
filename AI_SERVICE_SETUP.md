# AI Service Setup Guide

## Overview
The AI service provides Tamil dyslexia support using Hugging Face models.

## Prerequisites
- Python 3.9 or higher
- pip package manager
- 4GB+ RAM (for model loading)

## Installation

### Step 1: Navigate to AI Service Directory

```bash
cd ai-service
```

### Step 2: Create Virtual Environment (Recommended)

```bash
# Windows
python -m venv venv
venv\Scripts\activate

# Linux/Mac
python3 -m venv venv
source venv/bin/activate
```

### Step 3: Install Dependencies

```bash
pip install -r requirements.txt
```

This will install:
- Flask (web framework)
- Transformers (Hugging Face)
- PyTorch (ML framework)
- SentencePiece (tokenization)

**Note**: This may take 5-10 minutes and download ~2GB of data.

### Step 4: Start AI Service

```bash
python app.py
```

Expected output:
```
INFO:__main__:Hugging Face transformers loaded successfully
INFO:__main__:Warming up AI models...
INFO:__main__:Loaded correction model: ai4bharat/IndicBART
INFO:__main__:Starting AI service on port 5000
 * Running on http://0.0.0.0:5000
```

## Models Used

### 1. IndicBART (Text Correction)
- **Model**: `ai4bharat/IndicBART`
- **Purpose**: Tamil text correction
- **Size**: ~1.5GB
- **Languages**: 11 Indian languages including Tamil

### 2. mT5 (Text Simplification)
- **Model**: `google/mt5-small`
- **Purpose**: Text simplification
- **Size**: ~1.2GB
- **Languages**: 101 languages including Tamil

## API Endpoints

### Health Check
```bash
GET http://localhost:5000/health
```

Response:
```json
{
  "status": "healthy",
  "service": "BrightBud-ai-service",
  "version": "2.0.0",
  "hf_available": true,
  "models_loaded": {
    "correction": true,
    "simplification": true
  }
}
```

### Text Correction
```bash
POST http://localhost:5000/correct
Content-Type: application/json

{
  "text": "Tamil text here",
  "language": "ta"
}
```

Response:
```json
{
  "original": "...",
  "corrected": "...",
  "suggestions": ["..."],
  "confidence": 0.85,
  "method": "ml_model"
}
```

### Text Simplification
```bash
POST http://localhost:5000/simplify
Content-Type: application/json

{
  "text": "Complex Tamil text",
  "language": "ta"
}
```

### Error Analysis
```bash
POST http://localhost:5000/analyze
Content-Type: application/json

{
  "errors": [
    {"type": "phonetic", "word": "..."},
    {"type": "visual", "word": "..."}
  ]
}
```

## Configuration

### Environment Variables

Create `.env` in `ai-service/` directory:

```bash
# AI Service Configuration
PORT=5000
FLASK_ENV=development

# Model Configuration
MODEL_CACHE_DIR=./models
MAX_LENGTH=100
BATCH_SIZE=1
```

### Model Caching

Models are cached in `~/.cache/huggingface/` by default.

To use custom cache directory:
```bash
export TRANSFORMERS_CACHE=/path/to/cache
```

## Performance Optimization

### GPU Acceleration (Optional)

If you have NVIDIA GPU:

```bash
# Install CUDA-enabled PyTorch
pip install torch torchvision torchaudio --index-url https://download.pytorch.org/whl/cu118
```

### Model Quantization

For faster inference with less memory:

```python
# In app.py, modify model loading:
correction_model = pipeline(
    "text2text-generation", 
    model=model_name,
    device=0,  # Use GPU
    torch_dtype=torch.float16  # Use half precision
)
```

## Troubleshooting

### Issue: "Out of memory"
**Solution**: 
- Close other applications
- Use smaller batch size
- Use CPU instead of GPU
- Use quantized models

### Issue: "Model download failed"
**Solution**:
- Check internet connection
- Try manual download:
  ```bash
  python -c "from transformers import AutoModel; AutoModel.from_pretrained('ai4bharat/IndicBART')"
  ```

### Issue: "Import error: transformers"
**Solution**:
```bash
pip install --upgrade transformers
```

### Issue: "Connection refused"
**Solution**:
- Check if port 5000 is available
- Change port in `.env`
- Check firewall settings

## Testing

Test the AI service:

```bash
# Test health endpoint
curl http://localhost:5000/health

# Test correction
curl -X POST http://localhost:5000/correct \
  -H "Content-Type: application/json" \
  -d '{"text":"test text","language":"ta"}'
```

## Production Deployment

### Using Gunicorn

```bash
pip install gunicorn

gunicorn -w 4 -b 0.0.0.0:5000 app:app
```

### Using Docker

```dockerfile
FROM python:3.9-slim

WORKDIR /app
COPY requirements.txt .
RUN pip install -r requirements.txt

COPY app.py .

EXPOSE 5000
CMD ["python", "app.py"]
```

Build and run:
```bash
docker build -t BrightBud-ai-service .
docker run -p 5000:5000 BrightBud-ai-service
```

## Monitoring

### Logging

Logs are written to stdout. To save to file:

```bash
python app.py > ai-service.log 2>&1
```

### Health Checks

Set up periodic health checks:

```bash
# Every 5 minutes
*/5 * * * * curl http://localhost:5000/health
```

---

**Status**: AI Service ready! ✅

Models will auto-download on first use (~3GB total).

