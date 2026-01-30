// BrightBud - Screening Assessment Logic
// Comprehensive dyslexia screening with 5 sections

// Assessment Data Structure
const assessmentData = {
    sectionA: {
        name: 'Letter & Symbol Recognition',
        tasks: [
            { type: 'letterPair', letters: ['b', 'd'], correct: 'different' },
            { type: 'letterPair', letters: ['p', 'q'], correct: 'different' },
            { type: 'letterPair', letters: ['m', 'w'], correct: 'different' },
            { type: 'letterPair', letters: ['n', 'u'], correct: 'different' },
            { type: 'letterPair', letters: ['a', 'a'], correct: 'same' }
        ]
    },
    sectionB: {
        name: 'Phonological Awareness',
        tasks: [
            {
                type: 'soundMatching',
                question: 'Which word starts with the same sound as "cat"?',
                options: ['bat', 'sun', 'car', 'pen'],
                correct: 'car'
            },
            {
                type: 'soundMatching',
                question: 'Which word rhymes with "dog"?',
                options: ['log', 'cat', 'run', 'sit'],
                correct: 'log'
            },
            {
                type: 'nonWord',
                instruction: 'Read this word out loud',
                word: 'lat'
            },
            {
                type: 'nonWord',
                instruction: 'Read this word out loud',
                word: 'pem'
            },
            {
                type: 'nonWord',
                instruction: 'Read this word out loud',
                word: 'gop'
            }
        ]
    },
    sectionC: {
        name: 'Reading & Decoding',
        tasks: [
            {
                type: 'timedReading',
                passage: 'The cat sat on the mat. It was a sunny day. The cat liked to play with a ball.'
            },
            {
                type: 'readAloud',
                text: 'The elephant walked slowly through the forest.'
            }
        ]
    },
    sectionD: {
        name: 'Writing & Spelling',
        tasks: [
            { type: 'dictation', word: 'elephant', audio: 'elephant' },
            { type: 'dictation', word: 'beautiful', audio: 'beautiful' },
            { type: 'dictation', word: 'friend', audio: 'friend' },
            {
                type: 'sentenceCopy',
                sentence: 'The quick brown fox jumps over the lazy dog.'
            }
        ]
    },
    sectionE: {
        name: 'Memory & Sequencing',
        tasks: [
            { type: 'sequenceRecall', sequence: '3 7 2 9' },
            { type: 'sequenceRecall', sequence: '5 1 8 4 6' },
            {
                type: 'instructionMemory',
                instruction: 'Click the circle, then square, then triangle',
                shapes: ['circle', 'square', 'triangle', 'star']
            }
        ]
    }
};

// Tamil Assessment Data
const assessmentDataTamil = {
    sectionA: {
        name: 'Letter & Symbol Recognition (எழுத்து மற்றும் குறியீடு அறிதல்)',
        tasks: [
            { type: 'letterPair', letters: ['க', 'ங'], correct: 'different' },
            { type: 'letterPair', letters: ['ச', 'ஞ'], correct: 'different' },
            { type: 'letterPair', letters: ['ட', 'ண'], correct: 'different' },
            { type: 'letterPair', letters: ['த', 'ந'], correct: 'different' },
            { type: 'letterPair', letters: ['அ', 'அ'], correct: 'same' }
        ]
    },
    sectionB: {
        name: 'Phonological Awareness (ஒலியியல் விழிப்புணர்வு)',
        tasks: [
            {
                type: 'soundMatching',
                question: 'Which word starts with the same sound as "அம்மா" (Mother)?',
                options: ['அப்பா (Father)', 'இலை (Leaf)', 'உப்பு (Salt)', 'எலி (Rat)'],
                correct: 'அப்பா (Father)'
            },
            {
                type: 'nonWord',
                instruction: 'Read this word out loud',
                word: 'பம (Pama)'
            },
            {
                type: 'nonWord',
                instruction: 'Read this word out loud',
                word: 'லத (Latha)'
            }
        ]
    },
    sectionC: {
        name: 'Reading & Decoding (வாசிப்பு மற்றும் புரிதல்)',
        tasks: [
            {
                type: 'timedReading',
                passage: 'பூனை பாயில் அமர்ந்தது. அது ஒரு வெயில் நாள். பூனை பந்துடன் விளையாட விரும்பியது.'
            }
        ]
    },
    sectionD: {
        name: 'Writing & Spelling (எழுதுதல் மற்றும் எழுத்துப்பிழை)',
        tasks: [
            { type: 'dictation', word: 'யானை', audio: 'yanai' },
            { type: 'dictation', word: 'அழகான', audio: 'azhagana' },
            {
                type: 'sentenceCopy',
                sentence: 'விரைவான பழுப்பு நரி சோம்பேறி நாயின் மீது குதித்தது.'
            }
        ]
    },
    sectionE: {
        name: 'Memory & Sequencing (நினைவாற்றல்)',
        tasks: [
            { type: 'sequenceRecall', sequence: '3 7 2 9' },
            { type: 'sequenceRecall', sequence: '5 1 8 4 6' },
            {
                type: 'instructionMemory',
                instruction: 'Click the circle, then square, then triangle',
                shapes: ['circle', 'square', 'triangle', 'star']
            }
        ]
    }
};

// State Management
let currentSection = 'sectionA';
let currentTaskIndex = 0;
let responses = {};
let startTimes = {};
let sectionOrder = ['sectionA', 'sectionB', 'sectionC', 'sectionD', 'sectionE'];
let totalTasks = 0;
let completedTasks = 0;

// Calculate total tasks
Object.keys(assessmentData).forEach(section => {
    totalTasks += assessmentData[section].tasks.length;
});

// Initialize Assessment
function initAssessment() {
    const profile = JSON.parse(sessionStorage.getItem('studentProfile') || '{}');
    responses.profile = profile;
    responses.sections = {};

    // Select data based on language (default to English)
    const data = profile.language === 'ta' ? assessmentDataTamil : assessmentData;

    // Override global assessment logic to use selected data
    // Note: In a cleaner implementation we would pass data as arg, but adapting existing code:
    window.currentAssessmentData = data;

    // Recalculate total tasks
    totalTasks = 0;
    Object.keys(window.currentAssessmentData).forEach(section => {
        totalTasks += window.currentAssessmentData[section].tasks.length;
    });

    loadTask();
}

// Helper to get data
function getAssessmentData() {
    return window.currentAssessmentData || assessmentData;
}

// Load Current Task
function loadTask() {
    const data = getAssessmentData();
    const section = data[currentSection];
    const task = section.tasks[currentTaskIndex];

    // Update header
    document.getElementById('sectionName').textContent = `Section ${currentSection.slice(-1).toUpperCase()}: ${section.name}`;
    document.getElementById('taskCounter').textContent = `Task ${completedTasks + 1} of ${totalTasks}`;

    // Update progress bar
    const progress = (completedTasks / totalTasks) * 100;
    document.getElementById('progressFill').style.width = `${progress}%`;

    // Record start time
    startTimes[`${currentSection}_${currentTaskIndex}`] = Date.now();

    // Render task based on type
    const container = document.getElementById('taskContainer');
    container.innerHTML = renderTask(task);

    // Add event listeners
    attachTaskListeners(task);
}

// Render Task HTML
function renderTask(task) {
    const encouragements = [
        "You're doing great!",
        "Keep going!",
        "Nice work!",
        "You've got this!",
        "Excellent effort!"
    ];
    const randomEncouragement = encouragements[Math.floor(Math.random() * encouragements.length)];

    switch (task.type) {
        case 'letterPair':
            return `
                <div class="task-header">
                    <h2>Letter Recognition</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Look at these two letters. Are they the same or different?</strong></p>
                </div>
                <div class="letter-pair">
                    <div class="letter-display">${task.letters[0]}</div>
                    <div class="letter-display">${task.letters[1]}</div>
                </div>
                <div class="answer-buttons">
                    <button class="btn btn-primary btn-large answer-btn" onclick="submitAnswer('same')">
                        <i class="fas fa-equals"></i> Same
                    </button>
                    <button class="btn btn-secondary btn-large answer-btn" onclick="submitAnswer('different')">
                        <i class="fas fa-not-equal"></i> Different
                    </button>
                </div>
                <div class="encouragement">${randomEncouragement}</div>
            `;

        case 'soundMatching':
            return `
                <div class="task-header">
                    <h2>Sound Matching</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>${task.question}</strong></p>
                </div>
                <div class="word-options">
                    ${task.options.map(option => `
                        <div class="word-option" onclick="selectWord('${option}')">
                            ${option}
                        </div>
                    `).join('')}
                </div>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitWordAnswer()" disabled id="submitBtn">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
                <div class="support-tools">
                    <button class="support-btn" onclick="playAudio('question')">
                        <i class="fas fa-volume-up"></i> Repeat Question
                    </button>
                </div>
            `;

        case 'nonWord':
            return `
                <div class="task-header">
                    <h2>Word Reading</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>${task.instruction}</strong></p>
                </div>
                <div class="sequence-display" style="font-size: 64px;">
                    ${task.word}
                </div>
                <div class="task-actions">
                    <button class="btn btn-outline btn-large" onclick="recordAudio()">
                        <i class="fas fa-microphone"></i> Record My Voice
                    </button>
                    <button class="btn btn-primary btn-large" onclick="submitAnswer('read')">
                        I've Read It <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;

        case 'timedReading':
            return `
                <div class="task-header">
                    <h2>Reading Exercise</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Read this passage out loud at your own pace</strong></p>
                </div>
                <div class="timer" id="readingTimer">Time: 0s</div>
                <div class="reading-passage" id="readingPassage">
                    ${task.passage.split(' ').map((word, i) =>
                `<span class="reading-word" data-index="${i}">${word}</span>`
            ).join(' ')}
                </div>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="finishReading()">
                        I'm Done Reading <i class="fas fa-check"></i>
                    </button>
                </div>
                <div class="support-tools">
                    <button class="support-btn" onclick="highlightWords()">
                        <i class="fas fa-highlighter"></i> Highlight Words
                    </button>
                </div>
            `;

        case 'readAloud':
            return `
                <div class="task-header">
                    <h2>Read Aloud</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Read this sentence out loud</strong></p>
                </div>
                <div class="reading-passage" style="font-size: 24px; text-align: center;">
                    ${task.text}
                </div>
                <div class="task-actions">
                    <button class="btn btn-outline btn-large" onclick="recordAudio()">
                        <i class="fas fa-microphone"></i> Record My Voice
                    </button>
                    <button class="btn btn-primary btn-large" onclick="submitAnswer('read')">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;

        case 'dictation':
            return `
                <div class="task-header">
                    <h2>Spelling</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Listen to the word and type what you hear</strong></p>
                </div>
                <div class="audio-player">
                    <button class="play-button" onclick="playDictation()">
                        <i class="fas fa-play"></i>
                    </button>
                    <p style="margin-top: var(--spacing-md); color: var(--text-secondary);">
                        Click to hear the word
                    </p>
                </div>
                <input type="text" class="dictation-input" id="dictationInput" placeholder="Type the word here" autocomplete="off">
                <div class="task-actions">
                    <button class="btn btn-outline btn-large" onclick="playDictation()">
                        <i class="fas fa-redo"></i> Play Again
                    </button>
                    <button class="btn btn-primary btn-large" onclick="submitDictation()">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;

        case 'sentenceCopy':
            return `
                <div class="task-header">
                    <h2>Sentence Copying</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Copy this sentence exactly as you see it</strong></p>
                </div>
                <div class="reading-passage" style="font-size: 20px;">
                    ${task.sentence}
                </div>
                <textarea id="copyInput" placeholder="Type the sentence here..." style="font-size: 18px; min-height: 100px;"></textarea>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitCopy()">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;

        case 'sequenceRecall':
            return `
                <div class="task-header">
                    <h2>Memory Exercise</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>Remember this sequence. It will disappear in 5 seconds.</strong></p>
                </div>
                <div class="sequence-display" id="sequenceDisplay">
                    ${task.sequence}
                </div>
                <input type="text" class="sequence-input" id="sequenceInput" placeholder="Type the sequence" style="display: none;" autocomplete="off">
                <div class="task-actions" id="sequenceActions" style="display: none;">
                    <button class="btn btn-primary btn-large" onclick="submitSequence()">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;

        case 'instructionMemory':
            return `
                <div class="task-header">
                    <h2>Follow Instructions</h2>
                </div>
                <div class="task-instruction">
                    <p><strong>${task.instruction}</strong></p>
                </div>
                <div class="word-options" id="shapeOptions">
                    ${task.shapes.map(shape => `
                        <div class="word-option" onclick="selectShape('${shape}')">
                            <i class="fas fa-${shape === 'circle' ? 'circle' : shape === 'square' ? 'square' : shape === 'triangle' ? 'play' : 'star'}" style="font-size: 32px;"></i>
                            <div style="margin-top: 8px;">${shape}</div>
                        </div>
                    `).join('')}
                </div>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitShapeSequence()">
                        Continue <i class="fas fa-arrow-right"></i>
                    </button>
                </div>
            `;
    }
}

// Task-specific variables
let selectedWord = null;
let readingStartTime = null;
let wordHighlightIndex = 0;
let shapeSequence = [];

// Audio & Speech State
let mediaRecorder = null;
let audioChunks = [];
let isRecording = false;
let recordedAudioUrl = null;
let recognition = null;
let currentTranscript = "";

// Initialize Speech Recognition
function initSpeechRecognition() {
    if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
        console.warn("Speech recognition not supported in this browser.");
        return null;
    }

    const SpeechRecognition = window.SpeechRecognition || window.webkitSpeechRecognition;
    const recog = new SpeechRecognition();

    recog.continuous = true;
    recog.interimResults = true;

    recog.onresult = (event) => {
        let interimTranscript = "";
        for (let i = event.resultIndex; i < event.results.length; ++i) {
            if (event.results[i].isFinal) {
                currentTranscript += event.results[i][0].transcript;
            } else {
                interimTranscript += event.results[i][0].transcript;
            }
        }

        const feedbackEl = document.getElementById('speechFeedback');
        if (feedbackEl) {
            feedbackEl.innerHTML = `<strong>I heard:</strong> <span>${currentTranscript}</span> <em style="color:var(--text-muted)">${interimTranscript}</em>`;
        }
    };

    recog.onerror = (event) => {
        console.error("Speech recognition error:", event.error);
    };

    return recog;
}

// Similarity Algorithm (Levenshtein Distance)
function calculateSimilarity(str1, str2) {
    const s1 = str1.toLowerCase().trim();
    const s2 = str2.toLowerCase().trim();
    if (!s1 || !s2) return 0;

    const track = Array(s2.length + 1).fill(null).map(() =>
        Array(s1.length + 1).fill(null));
    for (let i = 0; i <= s1.length; i += 1) track[0][i] = i;
    for (let j = 0; j <= s2.length; j += 1) track[j][0] = j;
    for (let j = 1; j <= s2.length; j += 1) {
        for (let i = 1; i <= s1.length; i += 1) {
            const indicator = s1[i - 1] === s2[j - 1] ? 0 : 1;
            track[j][i] = Math.min(
                track[j][i - 1] + 1,
                track[j - 1][i] + 1,
                track[j - 1][i - 1] + indicator,
            );
        }
    }
    const distance = track[s2.length][s1.length];
    const maxLength = Math.max(s1.length, s2.length);
    return maxLength === 0 ? 1 : 1 - (distance / maxLength);
}

// Attach Event Listeners
function attachTaskListeners(task) {
    if (task.type === 'timedReading') {
        readingStartTime = Date.now();
        const timer = setInterval(() => {
            const elapsed = Math.floor((Date.now() - readingStartTime) / 1000);
            const timerElement = document.getElementById('readingTimer');
            if (timerElement) timerElement.textContent = `Time: ${elapsed}s`;
        }, 1000);

        // Store timer to clear later
        window.currentTimer = timer;
    }

    if (task.type === 'sequenceRecall') {
        const display = document.getElementById('sequenceDisplay');
        if (display) {
            setTimeout(() => {
                display.style.display = 'none';
                const input = document.getElementById('sequenceInput');
                const actions = document.getElementById('sequenceActions');
                if (input) {
                    input.style.display = 'block';
                    input.focus();
                }
                if (actions) actions.style.display = 'flex';
            }, 5000);
        }
    }

    // Prepare Speech Recognition
    if (task.type === 'readAloud' || task.type === 'nonWord' || task.type === 'timedReading') {
        recognition = initSpeechRecognition();
        if (recognition) {
            const profile = JSON.parse(sessionStorage.getItem('studentProfile') || '{}');
            recognition.lang = profile.language === 'ta' ? 'ta-IN' : 'en-US';
        }
    }
}

// Answer Submission Functions
function submitAnswer(answer) {
    const data = { answer };
    if (currentTranscript) {
        data.transcript = currentTranscript;
        const task = getAssessmentData()[currentSection].tasks[currentTaskIndex];
        const target = task.text || task.word || task.passage || "";
        if (target) {
            data.speechAccuracy = calculateSimilarity(currentTranscript, target);
        }
    }
    recordResponse(data);
    currentTranscript = "";
    nextTask();
}

function selectWord(word) {
    document.querySelectorAll('.word-option').forEach(opt => {
        opt.classList.remove('selected');
    });
    event.target.classList.add('selected');
    selectedWord = word;
    const submitBtn = document.getElementById('submitBtn');
    if (submitBtn) submitBtn.disabled = false;
}

function submitWordAnswer() {
    if (selectedWord) {
        recordResponse({ answer: selectedWord });
        selectedWord = null;
        nextTask();
    }
}

function playAudio(type) {
    if (!window.speechSynthesis) {
        console.error("Speech synthesis not supported");
        return;
    }

    // Cancel any ongoing speech and resume if paused
    speechSynthesis.cancel();
    if (speechSynthesis.paused) {
        speechSynthesis.resume();
    }

    // Use a small timeout to ensure the clear completes
    setTimeout(() => {
        const data = getAssessmentData();
        const section = data[currentSection];
        if (!section || !section.tasks) return;

        const task = section.tasks[currentTaskIndex];
        if (!task) return;

        let textToSpeak = "";
        if (type === 'question' && task.question) {
            textToSpeak = task.question;
        } else if (type === 'instruction' && task.instruction) {
            textToSpeak = task.instruction;
        }

        if (!textToSpeak) return;

        const utterance = new SpeechSynthesisUtterance(textToSpeak);
        const profile = JSON.parse(sessionStorage.getItem('studentProfile') || '{}');

        if (profile.language === 'ta') {
            utterance.lang = 'ta-IN';
        } else {
            utterance.lang = 'en-US';
        }

        utterance.rate = 0.9;
        speechSynthesis.speak(utterance);
    }, 100);
}

async function recordAudio() {
    const recordBtn = event.currentTarget;

    if (!isRecording) {
        try {
            const stream = await navigator.mediaDevices.getUserMedia({ audio: true });
            mediaRecorder = new MediaRecorder(stream);
            audioChunks = [];

            mediaRecorder.ondataavailable = (event) => {
                audioChunks.push(event.data);
            };

            mediaRecorder.onstop = () => {
                const audioBlob = new Blob(audioChunks, { type: 'audio/wav' });
                recordedAudioUrl = URL.createObjectURL(audioBlob);

                // Add a small playback button if it doesn't exist
                let preview = document.getElementById('audioPreview');
                if (!preview) {
                    preview = document.createElement('div');
                    preview.id = 'audioPreview';
                    preview.style.marginTop = '10px';
                    recordBtn.parentNode.appendChild(preview);
                }
                preview.innerHTML = `
                    <button class="btn btn-outline" onclick="playRecordedAudio()">
                        <i class="fas fa-play"></i> Playback Recording
                    </button>
                `;
            };

            // Start Speech Recognition
            currentTranscript = "";
            if (recognition) {
                let feedback = document.getElementById('speechFeedback');
                if (!feedback) {
                    feedback = document.createElement('div');
                    feedback.id = 'speechFeedback';
                    feedback.className = 'alert alert-info';
                    feedback.style.marginTop = '15px';
                    recordBtn.parentNode.appendChild(feedback);
                }
                feedback.innerHTML = "<em>Listening...</em>";
                recognition.start();
            }

            mediaRecorder.start();
            isRecording = true;
            recordBtn.innerHTML = '<i class="fas fa-stop"></i> Stop Recording';
            recordBtn.classList.add('recording-active');
            recordBtn.style.animation = 'pulse 1.5s infinite';
        } catch (err) {
            console.error("Error accessing microphone:", err);
            alert("Microphone access denied or not available.");
        }
    } else {
        if (mediaRecorder) mediaRecorder.stop();
        if (recognition) recognition.stop();

        isRecording = false;
        recordBtn.innerHTML = '<i class="fas fa-microphone"></i> Record Again';
        recordBtn.classList.remove('recording-active');
        recordBtn.style.animation = 'none';

        if (mediaRecorder && mediaRecorder.stream) {
            mediaRecorder.stream.getTracks().forEach(track => track.stop());
        }
    }
}

function playRecordedAudio() {
    if (recordedAudioUrl) {
        const audio = new Audio(recordedAudioUrl);
        audio.play();
    }
}

function highlightWords() {
    const words = document.querySelectorAll('.reading-word');
    if (wordHighlightIndex < words.length) {
        words[wordHighlightIndex].classList.add('highlight');
        wordHighlightIndex++;
    }
}

function finishReading() {
    if (window.currentTimer) {
        clearInterval(window.currentTimer);
    }

    // If we were recording speech, stop it
    if (isRecording && recognition) recognition.stop();

    const readingTime = Math.floor((Date.now() - readingStartTime) / 1000);

    const task = getAssessmentData()[currentSection].tasks[currentTaskIndex];
    const target = task.passage || "";
    const accuracy = target ? calculateSimilarity(currentTranscript, target) : 1;

    recordResponse({
        readingTime,
        wordsHighlighted: wordHighlightIndex,
        hasAudioRecording: !!recordedAudioUrl,
        transcript: currentTranscript,
        speechAccuracy: accuracy
    });

    // Reset state
    if (recordedAudioUrl) {
        URL.revokeObjectURL(recordedAudioUrl);
        recordedAudioUrl = null;
    }
    currentTranscript = "";
    wordHighlightIndex = 0;
    nextTask();
}

function playDictation() {
    if (!window.speechSynthesis) {
        console.error("Speech synthesis not supported");
        return;
    }

    speechSynthesis.cancel();
    if (speechSynthesis.paused) {
        speechSynthesis.resume();
    }

    setTimeout(() => {
        const data = getAssessmentData();
        const section = data[currentSection];
        if (!section || !section.tasks) return;

        const task = section.tasks[currentTaskIndex];
        if (!task || !task.word) return;

        const utterance = new SpeechSynthesisUtterance(task.word);
        const profile = JSON.parse(sessionStorage.getItem('studentProfile') || '{}');

        if (profile.language === 'ta') {
            utterance.lang = 'ta-IN';
        } else {
            utterance.lang = 'en-US';
        }

        utterance.rate = 0.75; // Slower for spelling tasks
        speechSynthesis.speak(utterance);
    }, 100);
}

function submitDictation() {
    const input = document.getElementById('dictationInput').value;
    recordResponse({ answer: input });
    nextTask();
}

function submitCopy() {
    const input = document.getElementById('copyInput').value;
    recordResponse({ answer: input });
    nextTask();
}

function submitSequence() {
    const input = document.getElementById('sequenceInput').value;
    recordResponse({ answer: input });
    nextTask();
}

function selectShape(shape) {
    shapeSequence.push(shape);
    event.target.style.opacity = '0.5';
    event.target.style.pointerEvents = 'none';
}

function submitShapeSequence() {
    recordResponse({ sequence: shapeSequence });
    shapeSequence = [];
    nextTask();
}

// Record Response
function recordResponse(data) {
    const taskKey = `${currentSection}_${currentTaskIndex}`;
    const responseTime = Date.now() - startTimes[taskKey];

    if (!responses.sections[currentSection]) {
        responses.sections[currentSection] = [];
    }

    responses.sections[currentSection].push({
        taskIndex: currentTaskIndex,
        ...data,
        responseTime
    });
}

// Navigate to Next Task
function nextTask() {
    completedTasks++;
    currentTaskIndex++;

    const section = getAssessmentData()[currentSection];

    if (currentTaskIndex >= section.tasks.length) {
        // Move to next section
        const currentSectionIndex = sectionOrder.indexOf(currentSection);

        if (currentSectionIndex < sectionOrder.length - 1) {
            currentSection = sectionOrder[currentSectionIndex + 1];
            currentTaskIndex = 0;
            loadTask();
        } else {
            // Assessment complete
            completeAssessment();
        }
    } else {
        loadTask();
    }
}

// Complete Assessment
async function completeAssessment() {
    // Calculate risk scores
    const results = calculateResults(responses);

    // Store results
    sessionStorage.setItem('screeningResults', JSON.stringify(results));

    // Send to Backend
    const user = JSON.parse(sessionStorage.getItem('user'));
    const token = sessionStorage.getItem('authToken');

    if (user && token) {
        try {
            const payload = {
                studentId: user.id,
                responses: results.responses,
                indicators: results.indicators,
                riskLevel: results.riskLevel,
                recommendedTrack: results.recommendedTrack
            };

            const response = await fetch('http://localhost:8080/api/screening/submit', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });

            if (response.ok) {
                console.log("Assessment saved to backend");
            }
        } catch (e) {
            console.error("Failed to save result", e);
        }
    }

    // Redirect to results page
    window.location.href = 'screening-results.html';
}

// Calculate Results (Simplified)
function calculateResults(responses) {
    // This is a simplified version. Full implementation would use complex algorithms
    let indicators = {
        phonetic: 0,
        visual: 0,
        memory: 0,
        fluency: 0
    };

    const data = getAssessmentData();

    // Analyze Section A (Letter Recognition)
    if (responses.sections.sectionA) {
        const errors = responses.sections.sectionA.filter((r, i) => {
            const task = data.sectionA.tasks[i];
            return r.answer !== task.correct;
        }).length;
        indicators.visual = errors / data.sectionA.tasks.length;
    }

    // Analyze Section B (Phonological)
    if (responses.sections.sectionB) {
        const errors = responses.sections.sectionB.filter((r, i) => {
            const task = data.sectionB.tasks[i];
            return task.correct && r.answer !== task.correct;
        }).length;
        indicators.phonetic = errors / 2; // Normalize
    }

    // Analyze Section E (Memory)
    if (responses.sections.sectionE) {
        const errors = responses.sections.sectionE.filter((r, i) => {
            const task = data.sectionE.tasks[i];
            return task.sequence && r.answer !== task.sequence;
        }).length;
        indicators.memory = errors / data.sectionE.tasks.length;
    }

    // Calculate overall risk level
    const avgIndicator = (indicators.phonetic + indicators.visual + indicators.memory) / 3;

    let riskLevel = 'Low';
    if (avgIndicator >= 0.7) riskLevel = 'High';
    else if (avgIndicator >= 0.4) riskLevel = 'Moderate';

    return {
        indicators,
        riskLevel,
        recommendedTrack: determineTrack(indicators),
        timestamp: new Date().toISOString(),
        responses
    };
}

// Determine Learning Track
function determineTrack(indicators) {
    if (indicators.phonetic > 0.35) {
        return 'Audio-First Learning';
    } else if (indicators.visual > 0.25) {
        return 'Visual Tracing Support';
    } else if (indicators.memory > 0.3) {
        return 'Repetition-Based Learning';
    } else {
        return 'Standard Learning Track';
    }
}

// Initialize on page load
window.addEventListener('DOMContentLoaded', initAssessment);

