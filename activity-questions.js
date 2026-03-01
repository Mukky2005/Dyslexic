// BrightBud - Activity Question Database
// Comprehensive question sets for all learning activities

const activityQuestions = {
    // ==================== READING PRACTICE ====================
    reading: {
        en: [
            {
                type: 'reading',
                title: 'Phonetic Reading Practice',
                content: 'The cat sat on the mat. The cat was happy and purred softly.',
                instruction: 'Read this passage out loud. Take your time with each word!',
                hint: 'Try reading one word at a time. Focus on the sounds.',
                questionType: 'fluency',
                difficulty: 'easy'
            },
            {
                type: 'comprehension',
                title: 'Story Understanding',
                content: 'Sarah went to the library. She borrowed three books about animals. Her favorite book was about dolphins.',
                instruction: 'What was Sarah\'s favorite book about?',
                options: ['Dolphins', 'Cats', 'Birds', 'Dogs'],
                correct: 'Dolphins',
                hint: 'Look at the last sentence carefully.',
                questionType: 'comprehension',
                difficulty: 'medium'
            },
            {
                type: 'reading',
                title: 'Sentence Fluency',
                content: 'The sun shines bright. Birds fly high in the sky. Children play in the park.',
                instruction: 'Read these sentences smoothly. Try to read them like you\'re telling a story!',
                hint: 'Pause at the periods. Take a breath between sentences.',
                questionType: 'fluency',
                difficulty: 'easy'
            }
        ],
        ta: [
            {
                type: 'reading',
                title: 'ஒலியியல் வாசிப்பு பயிற்சி',
                content: 'பூனை பாயில் அமர்ந்தது. பூனை மகிழ்ச்சியாக இருந்தது.',
                instruction: 'இந்த பத்தியை சத்தமாக வாசிக்கவும். ஒவ்வொரு வார்த்தையையும் கவனமாக வாசியுங்கள்!',
                hint: 'ஒரு நேரத்தில் ஒரு வார்த்தையை வாசிக்க முயற்சிக்கவும்.',
                questionType: 'fluency',
                difficulty: 'easy'
            },
            {
                type: 'comprehension',
                title: 'கதை புரிதல்',
                content: 'ராஜா பூங்காவிற்கு சென்றான். அவன் பூக்களை பார்த்தான். சிவப்பு ரோஜா அவனுக்கு மிகவும் பிடித்தது.',
                instruction: 'ராஜாவுக்கு எந்த பூ பிடித்தது?',
                options: ['சிவப்பு ரோஜா', 'வெள்ளை ரோஜா', 'மல்லிகை', 'செம்பருத்தி'],
                correct: 'சிவப்பு ரோஜா',
                hint: 'கடைசி வாக்கியத்தைப் பாருங்கள்.',
                questionType: 'comprehension',
                difficulty: 'medium'
            },
            {
                type: 'reading',
                title: 'வாக்கிய சரளம்',
                content: 'சூரியன் பிரகாசமாக ஒளிர்கிறது. பறவைகள் வானில் பறக்கின்றன. குழந்தைகள் விளையாடுகிறார்கள்.',
                instruction: 'இந்த வாக்கியங்களை சரளமாக வாசிக்கவும்!',
                hint: 'புள்ளியில் இடைநிறுத்தம் செய்யுங்கள்.',
                questionType: 'fluency',
                difficulty: 'easy'
            }
        ]
    },

    // ==================== SPELLING GAMES ====================
    spelling: {
        en: [
            {
                type: 'spelling',
                title: 'Common Words Spelling',
                content: 'friend',
                instruction: 'Listen to the word and spell it correctly.',
                hint: 'Remember: "I before E except after C" doesn\'t always work! This word ends with "end".',
                questionType: 'dictation',
                difficulty: 'medium'
            },
            {
                type: 'spelling',
                title: 'Sentence Dictation',
                content: 'The dog ran fast.',
                instruction: 'Listen to the sentence and write it exactly as you hear it.',
                hint: 'Listen for each word. Don\'t forget the period at the end!',
                questionType: 'sentence',
                difficulty: 'easy'
            },
            {
                type: 'spelling',
                title: 'Word Patterns',
                content: 'beautiful',
                instruction: 'Spell this word. Listen carefully to all the sounds.',
                hint: 'Break it into parts: beau-ti-ful',
                questionType: 'dictation',
                difficulty: 'hard'
            },
            {
                type: 'spelling',
                title: 'Homophones Challenge',
                content: 'their',
                instruction: 'Spell the word that means "belonging to them".',
                hint: 'Not "there" (place) or "they\'re" (they are). This one shows possession.',
                questionType: 'homophone',
                difficulty: 'medium'
            },
            {
                type: 'spelling',
                title: 'Sight Words',
                content: 'because',
                instruction: 'Spell this common word. You see it all the time!',
                hint: 'Think: be-cause. It has the word "cause" in it.',
                questionType: 'sight-word',
                difficulty: 'medium'
            }
        ],
        ta: [
            {
                type: 'spelling',
                title: 'பொதுவான சொற்கள்',
                content: 'வணக்கம்',
                instruction: 'வார்த்தையைக் கேட்டு சரியாக எழுதவும்.',
                hint: 'ஒவ்வொரு எழுத்தையும் கவனமாக எழுதுங்கள்.',
                questionType: 'dictation',
                difficulty: 'medium'
            },
            {
                type: 'spelling',
                title: 'வாக்கிய எழுத்து',
                content: 'நான் பள்ளிக்கு செல்கிறேன்.',
                instruction: 'வாக்கியத்தைக் கேட்டு எழுதவும்.',
                hint: 'ஒவ்வொரு வார்த்தையையும் கவனியுங்கள்.',
                questionType: 'sentence',
                difficulty: 'easy'
            },
            {
                type: 'spelling',
                title: 'கடினமான சொற்கள்',
                content: 'நன்றி',
                instruction: 'இந்த வார்த்தையை எழுதவும்.',
                hint: 'நன்-றி என பிரித்து எழுதுங்கள்.',
                questionType: 'dictation',
                difficulty: 'medium'
            },
            {
                type: 'spelling',
                title: 'அடிக்கடி பயன்படும் சொற்கள்',
                content: 'எப்படி',
                instruction: 'இந்த கேள்வி சொல்லை எழுதவும்.',
                hint: 'எப்-படி என இரண்டு பகுதிகள்.',
                questionType: 'sight-word',
                difficulty: 'easy'
            },
            {
                type: 'spelling',
                title: 'நீண்ட சொற்கள்',
                content: 'கல்வி',
                instruction: 'இந்த முக்கியமான சொல்லை எழுதவும்.',
                hint: 'கல்-வி என பிரிக்கலாம்.',
                questionType: 'dictation',
                difficulty: 'medium'
            }
        ]
    },

    // ==================== LISTENING EXERCISES ====================
    listening: {
        en: [
            {
                type: 'listening',
                title: 'Audio Comprehension',
                content: 'Listen carefully: A rabbit hopped through the garden. It found a carrot and ate it happily.',
                instruction: 'What did the rabbit find?',
                options: ['A carrot', 'A lettuce', 'A flower', 'A stone'],
                correct: 'A carrot',
                hint: 'Listen for what the rabbit found in the garden.',
                questionType: 'comprehension',
                difficulty: 'easy'
            },
            {
                type: 'soundMatching',
                title: 'Sound Matching',
                content: 'cat',
                instruction: 'Which word starts with the same sound as "cat"?',
                options: ['car', 'bat', 'sat', 'mat'],
                correct: 'car',
                hint: 'Listen to the first sound: /k/. Which word also starts with /k/?',
                questionType: 'phonics',
                difficulty: 'easy'
            }
        ],
        ta: [
            {
                type: 'listening',
                title: 'ஒலி புரிதல்',
                content: 'கவனமாகக் கேளுங்கள்: ஒரு முயல் தோட்டத்தில் குதித்தது. அது ஒரு கேரட்டைக் கண்டுபிடித்து மகிழ்ச்சியாக சாப்பிட்டது.',
                instruction: 'முயல் என்ன கண்டுபிடித்தது?',
                options: ['கேரட்', 'கீரை', 'பூ', 'கல்'],
                correct: 'கேரட்',
                hint: 'முயல் தோட்டத்தில் என்ன கண்டது என்பதைக் கேளுங்கள்.',
                questionType: 'comprehension',
                difficulty: 'easy'
            },
            {
                type: 'soundMatching',
                title: 'ஒலி பொருத்துதல்',
                content: 'அம்மா',
                instruction: '"அம்மா" என்ற சொல்லின் முதல் ஒலியுடன் எந்த சொல் தொடங்குகிறது?',
                options: ['அப்பா', 'இலை', 'உப்பு', 'எலி'],
                correct: 'அப்பா',
                hint: 'முதல் எழுத்தான "அ" ஒலியைக் கவனியுங்கள்.',
                questionType: 'phonics',
                difficulty: 'easy'
            }
        ]
    },

    // ==================== MEMORY GAMES ====================
    memory: {
        en: [
            {
                type: 'sequenceRecall',
                title: 'Number Memory',
                content: '3 7 2 9',
                instruction: 'Remember this sequence. It will disappear in 5 seconds.',
                hint: 'Try grouping the numbers: 3-7 and 2-9',
                questionType: 'number-sequence',
                difficulty: 'easy'
            },
            {
                type: 'sequenceRecall',
                title: 'Word Sequence',
                content: 'apple banana orange grape',
                instruction: 'Remember these words in order. They will disappear soon!',
                hint: 'Think of them as a fruit salad recipe.',
                questionType: 'word-sequence',
                difficulty: 'medium'
            },
            {
                type: 'patternRecognition',
                title: 'Pattern Memory',
                content: '🔴 🔵 🔴 🔵',
                instruction: 'What comes next in this pattern?',
                options: ['🔴', '🔵', '🟢', '🟡'],
                correct: '🔴',
                hint: 'Look at the repeating pattern: red, blue, red, blue...',
                questionType: 'pattern',
                difficulty: 'easy'
            },
            {
                type: 'instructionMemory',
                title: 'Follow Instructions',
                content: 'Click the circle, then square, then triangle',
                instruction: 'Remember and follow these instructions in order.',
                shapes: ['circle', 'square', 'triangle', 'star'],
                correctSequence: ['circle', 'square', 'triangle'],
                hint: 'There are three steps. Do them in the exact order given.',
                questionType: 'instruction',
                difficulty: 'medium'
            }
        ],
        ta: [
            {
                type: 'sequenceRecall',
                title: 'எண் நினைவாற்றல்',
                content: '5 2 8 4',
                instruction: 'இந்த வரிசையை நினைவில் வைத்துக் கொள்ளுங்கள். 5 விநாடிகளில் மறையும்.',
                hint: 'எண்களை இரண்டு குழுக்களாகப் பிரியுங்கள்: 5-2 மற்றும் 8-4',
                questionType: 'number-sequence',
                difficulty: 'easy'
            },
            {
                type: 'sequenceRecall',
                title: 'சொல் வரிசை',
                content: 'மா வாழை ஆரஞ்சு திராட்சை',
                instruction: 'இந்த சொற்களை வரிசையில் நினைவில் வைத்துக் கொள்ளுங்கள்!',
                hint: 'இவை அனைத்தும் பழங்கள்.',
                questionType: 'word-sequence',
                difficulty: 'medium'
            },
            {
                type: 'patternRecognition',
                title: 'வடிவ நினைவு',
                content: '⭐ ⭕ ⭐ ⭕',
                instruction: 'இந்த வடிவத்தில் அடுத்து என்ன வரும்?',
                options: ['⭐', '⭕', '🔺', '🔲'],
                correct: '⭐',
                hint: 'மீண்டும் மீண்டும் வரும் வடிவத்தைப் பாருங்கள்.',
                questionType: 'pattern',
                difficulty: 'easy'
            },
            {
                type: 'instructionMemory',
                title: 'வழிமுறைகளைப் பின்பற்றவும்',
                content: 'வட்டம், சதுரம், பின்னர் முக்கோணத்தை கிளிக் செய்யவும்',
                instruction: 'இந்த வழிமுறைகளை நினைவில் வைத்து வரிசையில் பின்பற்றவும்.',
                shapes: ['circle', 'square', 'triangle', 'star'],
                correctSequence: ['circle', 'square', 'triangle'],
                hint: 'மூன்று படிகள் உள்ளன. சரியான வரிசையில் செய்யுங்கள்.',
                questionType: 'instruction',
                difficulty: 'medium'
            }
        ]
    }
};

// Helper function to get questions for a specific activity and language
function getActivityQuestions(activityType, language = 'en') {
    const validTypes = ['reading', 'spelling', 'listening', 'memory'];
    const validLanguages = ['en', 'ta'];

    if (!validTypes.includes(activityType)) {
        console.error(`Invalid activity type: ${activityType}`);
        return [];
    }

    if (!validLanguages.includes(language)) {
        console.warn(`Invalid language: ${language}, defaulting to English`);
        language = 'en';
    }

    return activityQuestions[activityType][language] || [];
}

// Export for use in other files
if (typeof module !== 'undefined' && module.exports) {
    module.exports = { activityQuestions, getActivityQuestions };
}
