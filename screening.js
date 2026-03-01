// BrightBud - Screening Assessment Logic
// Comprehensive dyslexia screening with backend integration

// Assessment Data Structure - Now functions as a template/fallback
// API Integration State
let currentSessionId = null;
let currentStudentProfileId = null;
// We'll fetch student ID from storage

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
            // User requested comprehension question here as "Checking Understanding"
            // Usually fits in Reading/Decoding, moving specific question there.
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
            }
        ]
    },
    sectionC: {
        name: 'Reading & Decoding',
        tasks: [
            {
                type: 'comprehension',
                question: 'What did the dog do?',
                passage: 'The dog ran to the park. It played with a ball.',
                options: ['Ran to the park', 'Went home', 'Ate food', 'Slept'],
                correct: 'Ran to the park'
            },
            {
                type: 'timedReading',
                passage: 'The cat sat on the mat. It was a sunny day. The cat liked to play with a ball.'
            }
        ]
    },
    sectionD: {
        name: 'Writing & Spelling',
        tasks: [
            { type: 'dictation', word: 'elephant', audio: 'elephant' },
            { type: 'dictation', word: 'beautiful', audio: 'beautiful' },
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
let completedTasks = 0;
let totalTasks = 0;
let sectionOrder = ['sectionA', 'sectionB', 'sectionC', 'sectionD', 'sectionE'];

async function initAssessment() {
    console.log("Checking session status...");
    const userJson = sessionStorage.getItem('user');
    const profileJson = sessionStorage.getItem('studentProfile');
    const token = sessionStorage.getItem('authToken');

    if ((!userJson && !profileJson) || !token) {
        console.warn("Session missing:", { user: !!userJson, profile: !!profileJson, token: !!token });
        alert("Please login to start assessment. (Session not found)");
        window.location.href = 'login.html';
        return;
    }

    const user = userJson ? JSON.parse(userJson) : null;
    const profile = profileJson ? JSON.parse(profileJson) : null;

    // Use profile ID if available, otherwise user ID
    currentStudentProfileId = profile ? profile.id : (user ? user.id : null);

    console.log("Assessment initialized for student profile:", currentStudentProfileId);

    // Reset total tasks in case of re-init
    totalTasks = 0;
    Object.keys(assessmentData).forEach(section => {
        totalTasks += assessmentData[section].tasks.length;
    });

    try {
        const fetchToken = token; // use session token
        const response = await fetch('http://localhost:8080/api/v1/assessments/sessions/start', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${fetchToken}`
            },
            body: JSON.stringify({
                studentProfileId: currentStudentProfileId,
                testNumber: 1,
                sessionNumber: 1
            })
        });

        if (response.ok) {
            const session = await response.json();
            currentSessionId = session.id;
            console.log("Session Started:", currentSessionId);
        }
    } catch (e) {
        console.error("Connection error starting session", e);
    }

    loadTask();
}

// Run Initialization
if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', initAssessment);
} else {
    initAssessment();
}

function loadTask() {
    const section = assessmentData[currentSection];
    const task = section.tasks[currentTaskIndex];

    // Update Header
    document.getElementById('sectionName').innerText = `Section ${currentSection.slice(-1)}: ${section.name}`;
    document.getElementById('taskCounter').innerText = `Task ${completedTasks + 1} of ${totalTasks}`;

    // Update Progress
    const progress = (completedTasks / totalTasks) * 100;
    document.getElementById('progressFill').style.width = `${progress}%`;

    // Render
    const container = document.getElementById('taskContainer');
    container.innerHTML = renderTask(task);

    attachTaskListeners(task);
}

// Global state for complex tasks
let sequenceTimer = null;
let shapeSequence = [];

function attachTaskListeners(task) {
    if (sequenceTimer) clearTimeout(sequenceTimer);

    if (task.type === 'sequenceRecall') {
        const display = document.getElementById('sequenceDisplay');
        const input = document.getElementById('sequenceInputArea');
        sequenceTimer = setTimeout(() => {
            if (display) display.style.display = 'none';
            if (input) input.style.display = 'block';
        }, 3000); // Show for 3 seconds
    }
}

function renderTask(task) {
    // Icons
    const ICON_MIC = '<i class="fas fa-microphone fa-2x"></i>';
    const ICON_TICK = '<i class="fas fa-check fa-2x"></i>';
    const ICON_PLAY = '<i class="fas fa-play fa-2x"></i>';
    const ICON_NEXT = '<i class="fas fa-arrow-right fa-2x"></i>';

    switch (task.type) {
        case 'letterPair':
            return `
                <div class="task-header"><h2>Letter Identification</h2></div>
                <div class="task-instruction"><p>Are these letters the same or different?</p></div>
                <div class="letter-pair">
                    <div class="letter-display">${task.letters[0]}</div>
                    <div class="letter-display">${task.letters[1]}</div>
                </div>
                <div class="answer-buttons">
                    <button class="btn btn-primary btn-large answer-btn" onclick="submitAnswer('same')" title="Same">
                        <i class="fas fa-equals fa-2x"></i>
                    </button>
                    <button class="btn btn-secondary btn-large answer-btn" onclick="submitAnswer('different')" title="Different">
                        <i class="fas fa-not-equal fa-2x"></i>
                    </button>
                </div>
            `;

        case 'comprehension':
            return `
                <div class="task-header"><h2>Checking Understanding</h2></div>
                <div class="task-instruction"><p>${task.question}</p></div>
                <div class="reading-passage" style="margin-bottom: 2rem;">
                    ${task.passage}
                </div>
                <div class="word-options" style="display: flex; flex-direction: column; align-items: flex-start; gap: 1rem;">
                    ${task.options.map(opt => `
                        <label class="checkbox-option" style="font-size: 1.2rem; cursor: pointer; display: flex; align-items: center; gap: 10px;">
                            <input type="checkbox" name="compOption" value="${opt}" onclick="selectSingleCheckbox(this)">
                            ${opt}
                        </label>
                    `).join('')}
                </div>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitComprehension()">
                        ${ICON_TICK}
                    </button>
                </div>
            `;

        case 'soundMatching':
            return `
                <div class="task-header"><h2>Sound Matching</h2></div>
                <div class="task-instruction"><p>${task.question}</p></div>
                <div class="word-options">
                    ${task.options.map(opt => `
                        <div class="word-option" onclick="submitAnswer('${opt}')">
                            ${opt}
                        </div>
                    `).join('')}
                </div>
            `;

        case 'dictation':
            return `
                 <div class="task-header"><h2>Spelling</h2></div>
                 <div class="task-instruction"><p>Listen and type.</p></div>
                 <div class="audio-player">
                    <button class="play-button" onclick="playDictation('${task.word}')">${ICON_PLAY}</button>
                 </div>
                 <input type="text" class="dictation-input" id="dictationInput" placeholder="..." autocomplete="off">
                 <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitDictation()">
                        ${ICON_TICK}
                    </button>
                 </div>
            `;

        case 'timedReading':
            return `
                <div class="task-header"><h2>Reading</h2></div>
                <div class="task-instruction"><p>Read aloud.</p></div>
                <div class="reading-passage" id="readingPassage">${task.passage}</div>
                <div class="task-actions">
                    <button class="btn btn-outline btn-large" onclick="recordAudio()" id="recordBtn">
                        ${ICON_MIC}
                    </button>
                    <button class="btn btn-primary btn-large" onclick="finishReading()">
                        ${ICON_TICK}
                    </button>
                </div>
                 <div id="speechFeedback" style="text-align:center; color:#666; margin-top:10px;"></div>
            `;

        case 'sentenceCopy':
            return `
                <div class="task-header"><h2>Sentence Writing</h2></div>
                <div class="task-instruction"><p>Type the sentence exactly as you see it.</p></div>
                <div class="reading-passage" style="font-style: italic; margin-bottom: 2rem;">
                    "${task.sentence}"
                </div>
                <input type="text" class="dictation-input" id="sentenceInput" placeholder="Type here..." autocomplete="off">
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitSentenceCopy()">
                        ${ICON_TICK}
                    </button>
                </div>
            `;

        case 'sequenceRecall':
            return `
                <div class="task-header"><h2>Memory Challenge</h2></div>
                <div class="task-instruction"><p>Remember the sequence, then type it.</p></div>
                <div id="sequenceDisplay" class="sequence-display">
                    ${task.sequence}
                </div>
                <div id="sequenceInputArea" style="display:none;">
                    <input type="text" class="sequence-input" id="sequenceInput" placeholder="? ? ? ?" autocomplete="off">
                    <div class="task-actions">
                        <button class="btn btn-primary btn-large" onclick="submitSequenceRecall()">
                            ${ICON_TICK}
                        </button>
                    </div>
                </div>
            `;

        case 'instructionMemory':
            shapeSequence = [];
            return `
                <div class="task-header"><h2>Memory & Shapes</h2></div>
                <div class="task-instruction"><p>${task.instruction}</p></div>
                <div class="word-options" style="grid-template-columns: repeat(4, 1fr);">
                    ${task.shapes.map(shape => `
                        <div class="word-option" onclick="selectShape('${shape}', this)">
                            <i class="fas fa-${shape === 'square' ? 'stop' : shape} fa-2x"></i>
                            <p style="text-transform: capitalize; margin-top: 5px;">${shape}</p>
                        </div>
                    `).join('')}
                </div>
                <div class="task-actions">
                    <button class="btn btn-primary btn-large" onclick="submitInstructionMemory()">
                        ${ICON_TICK}
                    </button>
                </div>
            `;

        default:
            return `<div class="text-center">Task type ${task.type} not fully implemented in demo overhaul. <button onclick="nextTask()">Skip</button></div>`;
    }
}

// Logic for Checkboxes (Single Selection)
function selectSingleCheckbox(checkbox) {
    const checkboxes = document.getElementsByName('compOption');
    checkboxes.forEach((item) => {
        if (item !== checkbox) item.checked = false;
    });
}

// Submission Handler
async function submitToBackend(data) {
    const token = sessionStorage.getItem('authToken');
    /* 
      Adjust request structure to match SubmitAnswerRequest:
       Integer questionNumber,
       String questionType,
       String questionText,
       String audioUrl,
       Map<String, Object> options,
       String correctAnswer,
       String studentAnswer
    */

    const section = assessmentData[currentSection];
    const task = section.tasks[currentTaskIndex];

    const payload = {
        questionNumber: completedTasks + 1,
        questionType: task.type,
        questionText: task.question || task.passage || "Task",
        audioUrl: null, // Would be STT url if implemented
        options: task.options ? { choices: task.options } : null,
        correctAnswer: task.correct || task.word || task.passage || "",
        studentAnswer: data.answer || data.transcript || ""
    };

    try {
        if (currentSessionId) {
            const res = await fetch(`http://localhost:8080/api/v1/assessments/sessions/${currentSessionId}/submit-answer`, {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify(payload)
            });
        }
    } catch (e) { console.error("Submit error", e); }
}

async function submitAnswer(answer) {
    await submitToBackend({ answer });
    nextTask();
}

async function submitComprehension() {
    const checkboxes = document.getElementsByName('compOption');
    let selected = null;
    checkboxes.forEach(cb => { if (cb.checked) selected = cb.value; });

    if (selected) {
        await submitToBackend({ answer: selected });
        nextTask();
    } else {
        alert("Please select an option.");
    }
}

async function submitDictation() {
    const val = document.getElementById('dictationInput').value;
    await submitToBackend({ answer: val });
    nextTask();
}

async function submitSentenceCopy() {
    const val = document.getElementById('sentenceInput').value;
    await submitToBackend({ answer: val });
    nextTask();
}

async function submitSequenceRecall() {
    const val = document.getElementById('sequenceInput').value;
    await submitToBackend({ answer: val });
    nextTask();
}

function selectShape(shape, element) {
    shapeSequence.push(shape);
    element.classList.add('selected');
}

async function submitInstructionMemory() {
    await submitToBackend({ answer: shapeSequence.join(', ') });
    shapeSequence = [];
    nextTask();
}

// STT & TTS Stubs
function playDictation(word) {
    const u = new SpeechSynthesisUtterance(word);
    window.speechSynthesis.speak(u);
}

// Basic STT logic for timedReading
let recognition;
let finalTranscript = '';

function recordAudio() {
    const btn = document.getElementById('recordBtn');
    if (!('webkitSpeechRecognition' in window)) {
        alert("Speech Recognition Not Supported");
        return;
    }

    if (recognition && recognition.started) {
        recognition.stop();
        return;
    }

    recognition = new webkitSpeechRecognition();
    recognition.continuous = true;
    recognition.interimResults = true;
    recognition.started = true; // flag

    recognition.onstart = () => {
        btn.classList.add('recording'); // Add css class for pulse
        btn.innerHTML = '<i class="fas fa-stop fa-2x" style="color:red;"></i>';
    };

    recognition.onresult = (event) => {
        let interim = '';
        for (let i = event.resultIndex; i < event.results.length; ++i) {
            if (event.results[i].isFinal) {
                finalTranscript += event.results[i][0].transcript;
            } else {
                interim += event.results[i][0].transcript;
            }
        }
        document.getElementById('speechFeedback').innerText = interim || finalTranscript;
    };

    recognition.onend = () => {
        btn.classList.remove('recording');
        btn.innerHTML = '<i class="fas fa-microphone fa-2x"></i>';
        recognition.started = false;
    };

    recognition.start();
}

async function finishReading() {
    if (recognition) recognition.stop();
    // Send transcript to backend for comparison
    await submitToBackend({ transcript: finalTranscript });
    finalTranscript = ''; // Reset
    nextTask();
}

function nextTask() {
    completedTasks++;
    currentTaskIndex++;

    const section = assessmentData[currentSection];
    if (currentTaskIndex >= section.tasks.length) {
        // Next Section
        const nextSectionIndex = sectionOrder.indexOf(currentSection) + 1;
        if (nextSectionIndex < sectionOrder.length) {
            currentSection = sectionOrder[nextSectionIndex];
            currentTaskIndex = 0;
            loadTask();
        } else {
            finishAssessment();
        }
    } else {
        loadTask();
    }
}

// Finalize Assessment
async function finishAssessment() {
    const token = sessionStorage.getItem('authToken');
    try {
        const response = await fetch('http://localhost:8080/api/v1/assessments/finalize', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
                'Authorization': `Bearer ${token}`
            },
            body: JSON.stringify({
                studentProfileId: currentStudentProfileId,
                isInitial: true
            })
        });

        if (response.ok) {
            const result = await response.json();
            // Store result to pass to results page (optional) or just IDs
            sessionStorage.setItem('lastResult', JSON.stringify(result));
            window.location.href = 'screening-results.html';
        } else {
            console.error("Failed to finalize assessment");
            window.location.href = 'screening-results.html'; // Fallback
        }
    } catch (e) {
        console.error("Finalize error", e);
        window.location.href = 'screening-results.html'; // Fallback
    }
}

// Initialize on page load handled via DOMContentLoaded at top

