// BrightBud - Tamil Screening Assessment Logic
// Adaptive assessment for Tamil-speaking students

let currentSessionId = null;
let currentStudentProfileId = null;

const assessmentData = {
    sectionA: {
        name: 'எழுத்து அங்கீகாரம் (Letter Recognition)',
        tasks: [
            { type: 'letterPair', letters: ['க', 'ங'], correct: 'different' },
            { type: 'letterPair', letters: ['ச', 'ஞ'], correct: 'different' },
            { type: 'letterPair', letters: ['ட', 'ண'], correct: 'different' },
            { type: 'letterPair', letters: ['த', 'ந'], correct: 'different' },
            { type: 'letterPair', letters: ['ம', 'ம'], correct: 'same' }
        ]
    },
    sectionB: {
        name: 'ஒலியியல் விழிப்புணர்வு (Phonological Awareness)',
        tasks: [
            {
                type: 'soundMatching',
                question: '"அம்மா" என்ற சொல் எந்த ஒலியில் தொடங்குகிறது?',
                options: ['அ', 'இ', 'உ', 'எ'],
                correct: 'அ'
            },
            {
                type: 'soundMatching',
                question: 'கீழே உள்ளவற்றில் எது "படம்" என்ற சொல்லுடன் எது எதுகை (rhyme) செய்கிறது?',
                options: ['மடம்', 'கல்', 'பந்து', 'வீடு'],
                correct: 'மடம்'
            }
        ]
    },
    sectionC: {
        name: 'வாசித்தல் (Reading & Decoding)',
        tasks: [
            {
                type: 'comprehension',
                question: 'நாய் எங்கே ஓடியது?',
                passage: 'நாய் பூங்காவிற்கு ஓடியது. அது பந்துடன் விளையாடியது.',
                options: ['பூங்காவிற்கு', 'வீட்டிற்கு', 'காட்டிற்கு', 'கடற்கரைக்கு'],
                correct: 'பூங்காவிற்கு'
            },
            {
                type: 'timedReading',
                passage: 'பூனை பாயில் அமர்ந்திருந்தது. அது ஒரு வெயில் நாள். பூனை பந்துடன் விளையாட விரும்பியது.'
            }
        ]
    },
    sectionD: {
        name: 'எழுதுதல் மற்றும் எழுத்துப்பிழை (Writing & Spelling)',
        tasks: [
            { type: 'dictation', word: 'யானை', audio: 'யானை' },
            { type: 'dictation', word: 'அழகு', audio: 'அழகு' },
            {
                type: 'sentenceCopy',
                sentence: 'தமிழ் எங்கள் உயிர் போன்றது.'
            }
        ]
    },
    sectionE: {
        name: 'ஞாபகத்திறன் (Memory & Sequencing)',
        tasks: [
            { type: 'sequenceRecall', sequence: '௨ ௭ ௫ ௯' }, // Tamil numbers 2 7 5 9
            {
                type: 'instructionMemory',
                instruction: 'வட்டம், சதுரம், முக்கோணம் ஆகியவற்றை வரிசையாக கிளிக் செய்யவும்',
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
let results = [];

async function initAssessment() {
    console.log("Tamil assessment initialization starting...");
    const userJson = sessionStorage.getItem('user');
    const profileJson = sessionStorage.getItem('studentProfile');
    const token = sessionStorage.getItem('authToken');

    console.log("Session state:", {
        hasUser: !!userJson,
        hasProfile: !!profileJson,
        hasToken: !!token
    });

    if ((!userJson && !profileJson) || !token) {
        console.warn("Session validation failed. Redirecting to login...");
        alert("தயவுசெய்து உள்நுழையவும். (Please login)");
        window.location.href = 'login.html';
        return;
    }

    const profile = profileJson ? JSON.parse(profileJson) : JSON.parse(userJson);
    currentStudentProfileId = profile.id || profile.studentId;

    // Count total tasks
    totalTasks = Object.values(assessmentData).reduce((acc, sec) => acc + sec.tasks.length, 0);

    // Start tracking in backend (Mock)
    console.log("Starting session for student:", currentStudentProfileId);

    renderTask();
}

function renderTask() {
    const section = assessmentData[currentSection];
    const task = section.tasks[currentTaskIndex];
    const container = document.getElementById('taskContainer');

    // Update Progress
    updateProgress();

    // Render based on type
    let html = `
        <div class="task-header">
            <h3>${section.name}</h3>
        </div>
    `;

    switch (task.type) {
        case 'letterPair':
            html += renderLetterPair(task);
            break;
        case 'soundMatching':
            html += renderSoundMatching(task);
            break;
        case 'comprehension':
            html += renderComprehension(task);
            break;
        case 'timedReading':
            html += renderTimedReading(task);
            break;
        case 'dictation':
            html += renderDictation(task);
            break;
        case 'sentenceCopy':
            html += renderSentenceCopy(task);
            break;
        case 'sequenceRecall':
            html += renderSequenceRecall(task);
            break;
        case 'instructionMemory':
            html += renderInstructionMemory(task);
            break;
    }

    container.innerHTML = html;
}

function renderLetterPair(task) {
    return `
        <div class="task-instruction">இந்த இரண்டு எழுத்துக்களும் ஒன்றா அல்லது வேறானவையா?</div>
        <div class="letter-pair">
            <div class="letter-display">${task.letters[0]}</div>
            <div class="letter-display">${task.letters[1]}</div>
        </div>
        <div class="answer-buttons">
            <button class="btn btn-outline answer-btn" onclick="checkAnswer('same', '${task.correct}')">ஒன்று</button>
            <button class="btn btn-outline answer-btn" onclick="checkAnswer('different', '${task.correct}')">வேறு</button>
        </div>
    `;
}

function renderSoundMatching(task) {
    return `
        <div class="task-instruction">${task.question}</div>
        <div class="word-options">
            ${task.options.map(opt => `
                <button class="word-option" onclick="checkAnswer('${opt}', '${task.correct}')">${opt}</button>
            `).join('')}
        </div>
    `;
}

function renderComprehension(task) {
    return `
        <div class="task-instruction">பத்தியைப் படித்து கேள்விக்கு பதிலளிக்கவும்.</div>
        <div class="reading-passage">${task.passage}</div>
        <div class="mb-3"><strong>கேள்வி:</strong> ${task.question}</div>
        <div class="word-options">
            ${task.options.map(opt => `
                <button class="word-option" onclick="checkAnswer('${opt}', '${task.correct}')">${opt}</button>
            `).join('')}
        </div>
    `;
}

function renderTimedReading(task) {
    return `
        <div class="task-instruction">இந்த பத்தியை சத்தமாக வாசிக்கவும்.</div>
        <div class="reading-passage">${task.passage}</div>
        <div class="text-center">
            <button class="btn btn-primary" onclick="nextTask()">வாசித்து முடித்தேன்</button>
        </div>
    `;
}

function renderDictation(task) {
    return `
        <div class="task-instruction">ஒலியைக் கேட்டு வார்த்தையை எழுதவும்.</div>
        <div class="audio-player">
            <button class="play-button" onclick="speakText('${task.word}')">
                <i class="fas fa-play"></i>
            </button>
        </div>
        <div class="form-group">
            <input type="text" class="dictation-input" id="userInput" placeholder="இங்கே எழுதவும்..." autocomplete="off">
        </div>
        <div class="text-center">
            <button class="btn btn-primary" onclick="checkInputAnswer('${task.word}')">சமர்ப்பிக்கவும்</button>
        </div>
    `;
}

function renderSentenceCopy(task) {
    return `
        <div class="task-instruction">கீழே உள்ள வாக்கியத்தை அப்படியே பார்த்து எழுதவும்.</div>
        <div class="reading-passage" style="text-align: center; border: 1px dashed #ccc;">${task.sentence}</div>
        <div class="form-group">
            <input type="text" class="dictation-input" id="userInput" placeholder="இங்கே தட்டச்சு செய்யவும்..." autocomplete="off">
        </div>
        <div class="text-center">
            <button class="btn btn-primary" onclick="nextTask()">அடுத்தது</button>
        </div>
    `;
}

function renderSequenceRecall(task) {
    return `
        <div class="task-instruction">இந்த எண்களை நினைவில் வைத்து தட்டச்சு செய்யவும்.</div>
        <div id="seqDisplay" class="sequence-display">${task.sequence}</div>
        <div id="seqInputArea" style="display:none;">
            <div class="form-group">
                <input type="text" class="sequence-input" id="userInput" placeholder="????" maxlength="7">
            </div>
            <div class="text-center">
                <button class="btn btn-primary" onclick="checkInputAnswer('${task.sequence}')">சரிபார்க்கவும்</button>
            </div>
        </div>
        <div class="text-center" id="readyArea">
            <button class="btn btn-outline" onclick="startRecall()">நான் தயார்</button>
        </div>
    `;
}

function renderInstructionMemory(task) {
    return `
        <div class="task-instruction">${task.instruction}</div>
        <div class="grid grid-4" style="gap: 1rem; margin: 2rem 0;">
            ${task.shapes.map(s => `
                <div class="activity-card" style="padding: 1rem;" onclick="handleShapeClick('${s}')">
                    <i class="fas fa-${s === 'circle' ? 'circle' : (s === 'square' ? 'square' : (s === 'triangle' ? 'play fa-rotate-270' : 'star'))}"></i>
                    <p>${s}</p>
                </div>
            `).join('')}
        </div>
        <div id="shapeFeedback" class="text-center" style="min-height: 24px;"></div>
    `;
}

// Logic functions
function updateProgress() {
    const section = assessmentData[currentSection];
    document.getElementById('sectionName').innerText = section.name;
    document.getElementById('taskCounter').innerText = `பணி ${currentTaskIndex + 1} / ${section.tasks.length}`;

    const progress = (completedTasks / totalTasks) * 100;
    document.getElementById('progressFill').style.width = `${progress}%`;
}

function checkAnswer(answer, correct) {
    const isCorrect = answer === correct;
    results.push({ section: currentSection, taskIndex: currentTaskIndex, correct: isCorrect });
    nextTask();
}

function checkInputAnswer(correct) {
    const val = document.getElementById('userInput').value.trim();
    results.push({ section: currentSection, taskIndex: currentTaskIndex, correct: val === correct });
    nextTask();
}

function nextTask() {
    completedTasks++;
    const currentSectionTasks = assessmentData[currentSection].tasks;

    if (currentTaskIndex < currentSectionTasks.length - 1) {
        currentTaskIndex++;
        renderTask();
    } else {
        // Next Section
        const nextSecIndex = sectionOrder.indexOf(currentSection) + 1;
        if (nextSecIndex < sectionOrder.length) {
            currentSection = sectionOrder[nextSecIndex];
            currentTaskIndex = 0;
            renderTask();
        } else {
            finishAssessment();
        }
    }
}

function startRecall() {
    document.getElementById('seqDisplay').style.display = 'none';
    document.getElementById('readyArea').style.display = 'none';
    document.getElementById('seqInputArea').style.display = 'block';
}

let clickedShapes = [];
function handleShapeClick(shape) {
    clickedShapes.push(shape);
    document.getElementById('shapeFeedback').innerText += ' ●';

    if (clickedShapes.length === 3) {
        // Validating the specific instruction memory task
        const isCorrect = clickedShapes[0] === 'circle' && clickedShapes[1] === 'square' && clickedShapes[2] === 'triangle';
        results.push({ section: currentSection, taskIndex: currentTaskIndex, correct: isCorrect });
        setTimeout(nextTask, 500);
    }
}

function speakText(text) {
    if (typeof speechService !== 'undefined') {
        speechService.speak(text, { language: 'ta-IN' }); // Force Tamil voice
    }
}

function finishAssessment() {
    console.log("Assessment completed:", results);
    sessionStorage.setItem('screeningResults', JSON.stringify(results));
    window.location.href = 'screening-results.html';
}

// Start
document.addEventListener('DOMContentLoaded', initAssessment);
