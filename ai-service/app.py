"""
Akura Learn - Enhanced AI Service with Hugging Face
Tamil Dyslexia Support with ML Models
"""

from flask import Flask, request, jsonify
from flask_cors import CORS
import os
import logging

import logging
import requests
import json

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = Flask(__name__)
CORS(app)

# Ollama Configuration
OLLAMA_URL = os.environ.get('OLLAMA_URL', 'http://localhost:11434/api/generate')
OLLAMA_MODEL = os.environ.get('OLLAMA_MODEL', 'qwen-vl:latest')

# Try to import AI libraries (graceful degradation if not available)
try:
    from transformers import pipeline, AutoTokenizer, AutoModelForSeq2SeqLM
    import torch
    HF_AVAILABLE = True
    logger.info("Hugging Face transformers loaded successfully")
except ImportError:
    HF_AVAILABLE = False
    logger.warning("Hugging Face transformers not available - using fallback mode")

# Initialize models (lazy loading)
correction_model = None
simplification_model = None

def load_correction_model():
    """Load Tamil text correction model"""
    global correction_model
    if correction_model is None and HF_AVAILABLE:
        try:
            # Using a general Tamil model - can be replaced with specific dyslexia model
            model_name = "ai4bharat/IndicBART"  # Multilingual model supporting Tamil
            correction_model = pipeline("text2text-generation", model=model_name)
            logger.info(f"Loaded correction model: {model_name}")
        except Exception as e:
            logger.error(f"Failed to load correction model: {e}")
            correction_model = None
    return correction_model

def load_simplification_model():
    """Load text simplification model"""
    global simplification_model
    if simplification_model is None and HF_AVAILABLE:
        try:
            # Using T5 for text simplification
            model_name = "google/mt5-small"  # Multilingual T5
            simplification_model = pipeline("text2text-generation", model=model_name)
            logger.info(f"Loaded simplification model: {model_name}")
        except Exception as e:
            logger.error(f"Failed to load simplification model: {e}")
            simplification_model = None
    return simplification_model

# Health check
@app.route('/health', methods=['GET'])
def health():
    return jsonify({
        'status': 'healthy',
        'service': 'akura-ai-service',
        'version': '2.0.0',
        'hf_available': HF_AVAILABLE,
        'models_loaded': {
            'correction': correction_model is not None,
            'simplification': simplification_model is not None
        }
    })

# Text correction endpoint
@app.route('/correct', methods=['POST'])
def correct_text():
    """
    Tamil dyslexic text correction using Hugging Face model
    """
    try:
        data = request.json
        text = data.get('text', '')
        language = data.get('language', 'ta')
        
        if not text:
            return jsonify({'error': 'Text is required'}), 400
        
        # Try to use ML model
        if HF_AVAILABLE:
            model = load_correction_model()
            if model:
                try:
                    # Generate correction
                    prompt = f"Correct this Tamil text: {text}"
                    result = model(prompt, max_length=100, num_return_sequences=1)
                    corrected = result[0]['generated_text']
                    
                    return jsonify({
                        'original': text,
                        'corrected': corrected,
                        'suggestions': [corrected],
                        'confidence': 0.85,
                        'method': 'ml_model'
                    })
                except Exception as e:
                    logger.error(f"Model inference error: {e}")
        
        # Fallback: rule-based corrections
        corrected = apply_rule_based_correction(text, language)
        
        return jsonify({
            'original': text,
            'corrected': corrected,
            'suggestions': [corrected],
            'confidence': 0.5,
            'method': 'rule_based'
        })
        
    except Exception as e:
        logger.error(f"Correction error: {e}")
        return jsonify({'error': str(e)}), 500

def apply_rule_based_correction(text, language):
    """
    Rule-based Tamil text correction for common dyslexia patterns
    """
    if language != 'ta':
        return text
    
    # Common Tamil dyslexia patterns
    corrections = {
        # Vowel mark confusions
        'கா': 'கா',  # Example corrections
        'கி': 'கி',
        # Add more patterns based on research
    }
    
    corrected = text
    for wrong, right in corrections.items():
        corrected = corrected.replace(wrong, right)
    
    return corrected

# Text simplification endpoint
@app.route('/simplify', methods=['POST'])
def simplify_text():
    """
    Text simplification using ML model
    """
    try:
        data = request.json
        text = data.get('text', '')
        language = data.get('language', 'ta')
        
        if not text:
            return jsonify({'error': 'Text is required'}), 400
        
        # Try ML model
        if HF_AVAILABLE:
            model = load_simplification_model()
            if model:
                try:
                    prompt = f"Simplify: {text}"
                    result = model(prompt, max_length=100)
                    simplified = result[0]['generated_text']
                    
                    return jsonify({
                        'original': text,
                        'simplified': simplified,
                        'readability_score': 0.7,
                        'method': 'ml_model'
                    })
                except Exception as e:
                    logger.error(f"Simplification error: {e}")
        
        # Fallback: return original
        return jsonify({
            'original': text,
            'simplified': text,
            'readability_score': 0.5,
            'method': 'fallback'
        })
        
    except Exception as e:
        logger.error(f"Simplification error: {e}")
        return jsonify({'error': str(e)}), 500

# TTS endpoint (placeholder - requires Google Cloud TTS or similar)
@app.route('/tts', methods=['POST'])
def text_to_speech():
    """
    Text-to-speech generation
    Note: Requires Google Cloud TTS API key
    """
    try:
        data = request.json
        text = data.get('text', '')
        language = data.get('language', 'ta')
        
        # TODO: Integrate Google Cloud TTS
        # For now, return placeholder
        
        return jsonify({
            'audio_url': None,
            'duration': 0.0,
            'message': 'Use browser Web Speech API for TTS'
        })
        
    except Exception as e:
        logger.error(f"TTS error: {e}")
        return jsonify({'error': str(e)}), 500

# STT endpoint (placeholder)
@app.route('/stt', methods=['POST'])
def speech_to_text():
    """
    Speech-to-text processing
    Note: Requires Google Cloud Speech-to-Text API
    """
    try:
        # TODO: Integrate Google Cloud STT
        
        return jsonify({
            'text': '',
            'confidence': 0.0,
            'message': 'Use browser Web Speech API for STT'
        })
        
    except Exception as e:
        logger.error(f"STT error: {e}")
        return jsonify({'error': str(e)}), 500

# Error analysis endpoint
@app.route('/analyze', methods=['POST'])
def analyze_errors():
    """
    Analyze error patterns for adaptive learning
    """
    try:
        data = request.json
        errors = data.get('errors', [])
        
        # Categorize errors
        error_types = {
            'phonetic': 0,
            'visual': 0,
            'reversal': 0,
            'omission': 0,
            'substitution': 0
        }
        
        patterns = []
        
        for error in errors:
            error_type = error.get('type', 'unknown')
            if error_type in error_types:
                error_types[error_type] += 1
        
        # Generate recommendations
        recommendations = []
        
        if error_types['phonetic'] > len(errors) * 0.3:
            recommendations.append('Focus on phonetic awareness exercises')
            recommendations.append('Use audio-based learning')
            patterns.append('High phonetic error rate')
        
        if error_types['visual'] > len(errors) * 0.25:
            recommendations.append('Practice visual discrimination exercises')
            recommendations.append('Use color-coded text')
            patterns.append('Visual confusion detected')
        
        if error_types['reversal'] > len(errors) * 0.2:
            recommendations.append('Practice letter orientation exercises')
            recommendations.append('Use tracing activities')
            patterns.append('Letter reversal pattern')
        
        if not recommendations:
            recommendations.append('Continue current learning approach')
        
        return jsonify({
            'error_distribution': error_types,
            'total_errors': len(errors),
            'recommendations': recommendations,
            'patterns': patterns
        })
        
# AI Report Generation using Ollama
@app.route('/generate-report', methods=['POST'])
def generate_report():
    """
    Generate a detailed AI report based on student performance and screening data
    using local Ollama instance.
    """
    try:
        data = request.json
        if not data:
            return jsonify({'error': 'Data is required'}), 400

        student_name = data.get('student_name', 'Student')
        screening_data = data.get('screening_data', {})
        performance_stats = data.get('performance_stats', {})
        mistakes = data.get('mistakes', {})
        recent_errors = data.get('recent_errors', [])

        prompt = f"""
        Act as a professional educational psychologist specialized in dyslexia.
        Generate a status report for a student named '{student_name}'.
        
        Screening Data: {json.dumps(screening_data)}
        Recent Performance Stats: {json.dumps(performance_stats)}
        High-level Mistake Breakdown: {json.dumps(mistakes)}
        Detailed Recent Errors (Context & Timestamp): {json.dumps(recent_errors)}
        
        Analyze the 'Detailed Recent Errors' for specific patterns (e.g. visual vs phonetic).
        Provide the report in JSON format with exactly these three keys:
        1. "strengths": A summary of what the student is doing well.
        2. "improvements": Specific areas that need focus based on recent mistakes.
        3. "recommendations": Three actionable steps for parents/teachers.
        
        Keep it professional, encouraging, and clear.
        """

        logger.info(f"Generating AI report for {student_name} via Ollama ({OLLAMA_MODEL})...")
        
        try:
            response = requests.post(OLLAMA_URL, json={
                "model": OLLAMA_MODEL,
                "prompt": prompt,
                "stream": False,
                "format": "json"
            }, timeout=30)
            
            if response.status_code == 200:
                result = response.json()
                ai_response = result.get('response', '{}')
                
                # Parse the inner JSON if Ollama returned it as a string
                if isinstance(ai_response, str):
                    try:
                        report_json = json.loads(ai_response)
                    except:
                        report_json = {"raw": ai_response}
                else:
                    report_json = ai_response
                    
                return jsonify(report_json)
            else:
                logger.error(f"Ollama returned error: {response.text}")
                return jsonify({'error': 'Ollama service error'}), 500

        except requests.exceptions.RequestException as e:
            logger.error(f"Failed to connect to Ollama at {OLLAMA_URL}: {e}")
            return jsonify({
                'strengths': 'Practice consistency',
                'improvements': 'Visual recognition tasks',
                'recommendations': 'Continue using the adaptive activities daily.',
                'note': 'Ollama fallback triggered'
            })

    except Exception as e:
        logger.error(f"Report generation error: {e}")
        return jsonify({'error': str(e)}), 500

if __name__ == '__main__':
    port = int(os.environ.get('PORT', 5000))
    
    # Warm up models on startup
    logger.info("Warming up AI models...")
    if HF_AVAILABLE:
        load_correction_model()
        load_simplification_model()
    
    logger.info(f"Starting AI service on port {port}")
    app.run(host='0.0.0.0', port=port, debug=True)
