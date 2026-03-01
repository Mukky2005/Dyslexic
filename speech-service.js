/**
 * BrightBud Speech Service
 * Provides speech-to-text, text-to-speech, and audio recording capabilities
 * using Web Speech API with fallbacks and cross-browser support
 */

class SpeechService {
    constructor() {
        // Check browser support
        this.STTSupported = 'webkitSpeechRecognition' in window || 'SpeechRecognition' in window;
        this.TTSSupported = 'speechSynthesis' in window;

        // Initialize Speech Recognition
        if (this.STTSupported) {
            const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
            this.recognition = new SpeechRecognition();
            this.recognition.continuous = false;
            this.recognition.interimResults = true;
            this.recognition.maxAlternatives = 3;
        }

        // State management
        this.isListening = false;
        this.isSpeaking = false;
        this.currentUtterance = null;
        this.mediaRecorder = null;
        this.audioChunks = [];

        // Callbacks
        this.onResult = null;
        this.onError = null;
        this.onEnd = null;

        // Settings
        this.language = 'en-US';
        this.speechRate = 0.9; // Slower for dyslexic learners
        this.pitch = 1.0;
        this.volume = 1.0;
    }

    /**
     * Set language for speech recognition and synthesis
     * @param {string} lang - Language code (e.g., 'en-US', 'ta-IN')
     */
    setLanguage(lang) {
        this.language = lang;
        if (this.recognition) {
            this.recognition.lang = lang;
        }
    }

    /**
     * Set speech rate (0.1 to 10)
     * @param {number} rate - Speech rate
     */
    setSpeechRate(rate) {
        this.speechRate = Math.max(0.1, Math.min(10, rate));
    }

    // ==================== SPEECH-TO-TEXT (STT) ====================

    /**
     * Start listening for speech input
     * @param {Object} options - Configuration options
     * @returns {Promise<string>} Transcribed text
     */
    startListening(options = {}) {
        return new Promise((resolve, reject) => {
            if (!this.STTSupported) {
                reject(new Error('Speech recognition not supported in this browser'));
                return;
            }

            if (this.isListening) {
                reject(new Error('Already listening'));
                return;
            }

            // Configure recognition
            this.recognition.lang = options.language || this.language;
            this.recognition.continuous = options.continuous || false;

            let finalTranscript = '';
            let interimTranscript = '';

            this.recognition.onstart = () => {
                this.isListening = true;
                if (options.onStart) options.onStart();
            };

            this.recognition.onresult = (event) => {
                interimTranscript = '';

                for (let i = event.resultIndex; i < event.results.length; i++) {
                    const transcript = event.results[i][0].transcript;

                    if (event.results[i].isFinal) {
                        finalTranscript += transcript + ' ';
                    } else {
                        interimTranscript += transcript;
                    }
                }

                if (options.onInterim) {
                    options.onInterim(interimTranscript, finalTranscript.trim());
                }
            };

            this.recognition.onerror = (event) => {
                this.isListening = false;
                reject(new Error(`Speech recognition error: ${event.error}`));
            };

            this.recognition.onend = () => {
                this.isListening = false;
                if (options.onEnd) options.onEnd();
                resolve(finalTranscript.trim());
            };

            try {
                this.recognition.start();
            } catch (error) {
                this.isListening = false;
                reject(error);
            }
        });
    }

    /**
     * Stop listening
     */
    stopListening() {
        if (this.recognition && this.isListening) {
            this.recognition.stop();
            this.isListening = false;
        }
    }

    /**
     * Add STT to an input field
     * @param {HTMLElement} inputElement - Input or textarea element
     * @param {Object} options - Configuration options
     */
    enableSTTForInput(inputElement, options = {}) {
        if (!inputElement) return;

        // Create microphone button
        const micButton = document.createElement('button');
        micButton.type = 'button';
        micButton.className = 'stt-mic-button';
        micButton.innerHTML = '<i class="fas fa-microphone"></i>';
        micButton.title = 'Click to speak';
        micButton.style.cssText = `
            position: absolute;
            right: 10px;
            top: 50%;
            transform: translateY(-50%);
            background: var(--accent-primary, #4A90E2);
            color: white;
            border: none;
            border-radius: 50%;
            width: 40px;
            height: 40px;
            cursor: pointer;
            display: flex;
            align-items: center;
            justify-content: center;
            transition: all 0.3s ease;
        `;

        // Wrap input in container if not already
        if (inputElement.parentElement.style.position !== 'relative') {
            const wrapper = document.createElement('div');
            wrapper.style.position = 'relative';
            inputElement.parentElement.insertBefore(wrapper, inputElement);
            wrapper.appendChild(inputElement);
            wrapper.appendChild(micButton);
        } else {
            inputElement.parentElement.appendChild(micButton);
        }

        // Add padding to input to make room for button
        inputElement.style.paddingRight = '50px';

        // Handle click
        micButton.addEventListener('click', async () => {
            if (this.isListening) {
                this.stopListening();
                micButton.innerHTML = '<i class="fas fa-microphone"></i>';
                micButton.style.background = 'var(--accent-primary, #4A90E2)';
                return;
            }

            try {
                micButton.innerHTML = '<i class="fas fa-circle" style="animation: pulse 1.5s infinite;"></i>';
                micButton.style.background = '#E53935';

                const transcript = await this.startListening({
                    onInterim: (interim, final) => {
                        inputElement.value = final + interim;
                    }
                });

                inputElement.value = transcript;
                inputElement.dispatchEvent(new Event('input', { bubbles: true }));

                micButton.innerHTML = '<i class="fas fa-microphone"></i>';
                micButton.style.background = 'var(--accent-primary, #4A90E2)';
            } catch (error) {
                console.error('STT Error:', error);
                micButton.innerHTML = '<i class="fas fa-microphone"></i>';
                micButton.style.background = 'var(--accent-primary, #4A90E2)';
                alert('Could not recognize speech. Please try again.');
            }
        });
    }

    // ==================== TEXT-TO-SPEECH (TTS) ====================

    /**
     * Speak text aloud
     * @param {string} text - Text to speak
     * @param {Object} options - Configuration options
     * @returns {Promise<void>}
     */
    speak(text, options = {}) {
        return new Promise((resolve, reject) => {
            if (!this.TTSSupported) {
                reject(new Error('Speech synthesis not supported in this browser'));
                return;
            }

            // Cancel any ongoing speech
            if (this.isSpeaking) {
                window.speechSynthesis.cancel();
            }

            const utterance = new SpeechSynthesisUtterance(text);
            utterance.lang = options.language || this.language;
            utterance.rate = options.rate || this.speechRate;
            utterance.pitch = options.pitch || this.pitch;
            utterance.volume = options.volume || this.volume;

            utterance.onstart = () => {
                this.isSpeaking = true;
                if (options.onStart) options.onStart();
            };

            utterance.onend = () => {
                this.isSpeaking = false;
                if (options.onEnd) options.onEnd();
                resolve();
            };

            utterance.onerror = (event) => {
                this.isSpeaking = false;
                reject(new Error(`Speech synthesis error: ${event.error}`));
            };

            this.currentUtterance = utterance;
            window.speechSynthesis.speak(utterance);
        });
    }

    /**
     * Stop speaking
     */
    stopSpeaking() {
        if (this.TTSSupported && this.isSpeaking) {
            window.speechSynthesis.cancel();
            this.isSpeaking = false;
        }
    }

    /**
     * Pause speaking
     */
    pauseSpeaking() {
        if (this.TTSSupported && this.isSpeaking) {
            window.speechSynthesis.pause();
        }
    }

    /**
     * Resume speaking
     */
    resumeSpeaking() {
        if (this.TTSSupported) {
            window.speechSynthesis.resume();
        }
    }

    /**
     * Add TTS to an element (reads content on click)
     * @param {HTMLElement} element - Element to make speakable
     * @param {Object} options - Configuration options
     */
    enableTTSForElement(element, options = {}) {
        if (!element) return;

        element.style.cursor = 'pointer';
        element.title = 'Click to hear this read aloud';

        // Add speaker icon
        if (options.showIcon !== false) {
            const icon = document.createElement('i');
            icon.className = 'fas fa-volume-up tts-icon';
            icon.style.cssText = `
                margin-left: 8px;
                color: var(--accent-primary, #4A90E2);
                font-size: 0.9em;
            `;
            element.appendChild(icon);
        }

        element.addEventListener('click', async () => {
            const textToSpeak = options.text || element.textContent.trim();
            try {
                await this.speak(textToSpeak, options);
            } catch (error) {
                console.error('TTS Error:', error);
            }
        });
    }

    /**
     * Enable TTS for all elements with a specific class
     * @param {string} className - Class name to target
     * @param {Object} options - Configuration options
     */
    enableTTSForClass(className, options = {}) {
        const elements = document.querySelectorAll(`.${className}`);
        elements.forEach(element => this.enableTTSForElement(element, options));
    }

    // ==================== AUDIO RECORDING ====================

    /**
     * Start recording audio
     * @returns {Promise<void>}
     */
    async startRecording() {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
            this.mediaRecorder = new MediaRecorder(stream);
            this.audioChunks = [];

            this.mediaRecorder.ondataavailable = (event) => {
                this.audioChunks.push(event.data);
            };

            this.mediaRecorder.start();
            return Promise.resolve();
        } catch (error) {
            return Promise.reject(new Error('Could not access microphone: ' + error.message));
        }
    }

    /**
     * Stop recording and get audio blob
     * @returns {Promise<Blob>}
     */
    stopRecording() {
        return new Promise((resolve, reject) => {
            if (!this.mediaRecorder) {
                reject(new Error('No recording in progress'));
                return;
            }

            this.mediaRecorder.onstop = () => {
                const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });
                this.audioChunks = [];

                // Stop all tracks
                this.mediaRecorder.stream.getTracks().forEach(track => track.stop());

                resolve(audioBlob);
            };

            this.mediaRecorder.stop();
        });
    }

    /**
     * Play audio from blob
     * @param {Blob} audioBlob - Audio blob to play
     * @returns {Promise<void>}
     */
    playAudio(audioBlob) {
        return new Promise((resolve, reject) => {
            const audioUrl = URL.createObjectURL(audioBlob);
            const audio = new Audio(audioUrl);

            audio.onended = () => {
                URL.revokeObjectURL(audioUrl);
                resolve();
            };

            audio.onerror = (error) => {
                URL.revokeObjectURL(audioUrl);
                reject(error);
            };

            audio.play();
        });
    }

    // ==================== UTILITY METHODS ====================

    /**
     * Check if speech features are supported
     * @returns {Object} Support status
     */
    checkSupport() {
        return {
            stt: this.STTSupported,
            tts: this.TTSSupported,
            recording: 'mediaDevices' in navigator && 'getUserMedia' in navigator.mediaDevices
        };
    }

    /**
     * Get available voices for TTS
     * @returns {Array} Available voices
     */
    getAvailableVoices() {
        if (!this.TTSSupported) return [];
        return window.speechSynthesis.getVoices();
    }

    /**
     * Set voice for TTS
     * @param {string} voiceName - Name of voice to use
     */
    setVoice(voiceName) {
        const voices = this.getAvailableVoices();
        const voice = voices.find(v => v.name === voiceName);
        if (voice && this.currentUtterance) {
            this.currentUtterance.voice = voice;
        }
    }
}

// Create global instance
const speechService = new SpeechService();

// Export for use in modules
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { SpeechService, speechService };
}
