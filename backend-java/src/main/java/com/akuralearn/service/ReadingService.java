package com.akuralearn.service;

import com.akuralearn.model.entity.*;
import com.akuralearn.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ReadingService {

    private final ReadingPatternRepository readingPatternRepository;
    private final ReadingAttemptRepository readingAttemptRepository;
    private final ReadingMistakeRepository readingMistakeRepository;
    private final UserRepository userRepository;
    private final AIService aiService;

    /**
     * Get AI-suggested reading content for student
     * Note: Language preference can be added back to StudentProfile if needed
     */
    public ReadingPattern getNextReadingPattern(UUID studentId, String difficultyLevel) {
        var student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        // Default language (can be parameterized or stored in StudentProfile later)
        String language = "ta"; // Tamil as default

        // Find existing patterns or create new one
        var patterns = readingPatternRepository.findByDifficultyLevelAndLanguageAndIsActiveTrue(
                difficultyLevel, language);

        if (!patterns.isEmpty()) {
            return patterns.get(new Random().nextInt(patterns.size()));
        }

        // Generate new pattern using AI
        return generateNewPattern(student, difficultyLevel, language);
    }

    private ReadingPattern generateNewPattern(User student, String difficultyLevel, String language) {
        // Use AI to generate appropriate reading content
        String content = generateContentByDifficulty(difficultyLevel, language);

        var pattern = ReadingPattern.builder()
                .student(student)
                .contentText(content)
                .difficultyLevel(difficultyLevel)
                .language(language)
                .aiSuggested(true)
                .wordCount(content.split("\\s+").length)
                .expectedDuration(calculateExpectedDuration(content))
                .isActive(true)
                .build();

        return readingPatternRepository.save(pattern);
    }

    private String generateContentByDifficulty(String level, String language) {
        // Sample content - in production, use AI service
        return switch (level.toUpperCase()) {
            case "BEGINNER" -> language.equals("ta") ? "நான் பள்ளிக்கு செல்கிறேன். எனக்கு புத்தகங்கள் பிடிக்கும்."
                    : "I go to school. I like books.";
            case "INTERMEDIATE" -> language.equals("ta")
                    ? "நான் தினமும் புத்தகங்களை படிக்கிறேன். புதிய விஷயங்களை கற்றுக்கொள்வது எனக்கு மிகவும் பிடிக்கும்."
                    : "I read books every day. I enjoy learning new things.";
            default -> language.equals("ta")
                    ? "கல்வி என்பது வாழ்க்கையில் முன்னேற்றத்திற்கான மிக முக்கியமான கருவியாகும். நாம் தொடர்ந்து கற்றுக்கொள்ள வேண்டும்."
                    : "Education is the most important tool for progress in life. We must continue to learn.";
        };
    }

    private Integer calculateExpectedDuration(String content) {
        // Estimate: ~2 words per second for reading
        int wordCount = content.split("\\s+").length;
        return (wordCount / 2) + 5; // Add 5 seconds buffer
    }

    /**
     * Process reading attempt with speech-to-text comparison
     */
    @Transactional
    public ReadingAttemptResult processReadingAttempt(
            UUID studentId,
            UUID patternId,
            String spokenText,
            Integer durationSeconds) {
        var student = userRepository.findById(studentId)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        var pattern = readingPatternRepository.findById(patternId)
                .orElseThrow(() -> new RuntimeException("Reading pattern not found"));

        // Compare spoken text with expected text
        ComparisonResult comparison = compareTexts(pattern.getContentText(), spokenText);

        // Create reading attempt
        var attempt = ReadingAttempt.builder()
                .readingPattern(pattern)
                .student(student)
                .spokenText(spokenText)
                .accuracyScore(comparison.accuracyScore())
                .matchPercentage(comparison.matchPercentage())
                .durationSeconds(durationSeconds)
                .isPassed(comparison.matchPercentage().compareTo(BigDecimal.valueOf(70)) >= 0)
                .mistakesCount(comparison.mistakes().size())
                .build();

        attempt = readingAttemptRepository.save(attempt);

        // Save individual mistakes
        saveMistakes(attempt, comparison.mistakes());

        return new ReadingAttemptResult(
                attempt.getId(),
                attempt.getIsPassed(),
                attempt.getAccuracyScore(),
                attempt.getMatchPercentage(),
                comparison.mistakes());
    }

    private ComparisonResult compareTexts(String expected, String spoken) {
        String[] expectedWords = expected.toLowerCase().split("\\s+");
        String[] spokenWords = spoken.toLowerCase().split("\\s+");

        List<MistakeInfo> mistakes = new ArrayList<>();
        int correctWords = 0;

        int minLength = Math.min(expectedWords.length, spokenWords.length);

        for (int i = 0; i < minLength; i++) {
            if (expectedWords[i].equals(spokenWords[i])) {
                correctWords++;
            } else {
                mistakes.add(new MistakeInfo(
                        expectedWords[i],
                        spokenWords[i],
                        determineMistakeType(expectedWords[i], spokenWords[i]),
                        i));
            }
        }

        // Handle omissions
        if (spokenWords.length < expectedWords.length) {
            for (int i = minLength; i < expectedWords.length; i++) {
                mistakes.add(new MistakeInfo(
                        expectedWords[i],
                        "",
                        "OMISSION",
                        i));
            }
        }

        BigDecimal matchPercentage = BigDecimal.valueOf(correctWords)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(expectedWords.length), 2, RoundingMode.HALF_UP);

        BigDecimal accuracyScore = matchPercentage;

        return new ComparisonResult(accuracyScore, matchPercentage, mistakes);
    }

    private String determineMistakeType(String expected, String spoken) {
        if (spoken.isEmpty())
            return "OMISSION";
        if (isSimilarSound(expected, spoken))
            return "MISPRONUNCIATION";
        if (isReversal(expected, spoken))
            return "REVERSAL";
        return "SUBSTITUTION";
    }

    private boolean isSimilarSound(String word1, String word2) {
        // Simple phonetic similarity check
        return word1.length() == word2.length() &&
                levenshteinDistance(word1, word2) <= 2;
    }

    private boolean isReversal(String word1, String word2) {
        return word1.equals(new StringBuilder(word2).reverse().toString());
    }

    private int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            for (int j = 0; j <= s2.length(); j++) {
                if (i == 0)
                    dp[i][j] = j;
                else if (j == 0)
                    dp[i][j] = i;
                else {
                    dp[i][j] = Math.min(
                            dp[i - 1][j - 1] + (s1.charAt(i - 1) == s2.charAt(j - 1) ? 0 : 1),
                            Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1));
                }
            }
        }
        return dp[s1.length()][s2.length()];
    }

    private void saveMistakes(ReadingAttempt attempt, List<MistakeInfo> mistakes) {
        for (MistakeInfo mistake : mistakes) {
            var readingMistake = ReadingMistake.builder()
                    .readingAttempt(attempt)
                    .student(attempt.getStudent())
                    .expectedWord(mistake.expectedWord())
                    .spokenWord(mistake.spokenWord())
                    .mistakeType(mistake.mistakeType())
                    .wordPosition(mistake.position())
                    .occurrenceCount(1)
                    .resolved(false)
                    .build();

            readingMistakeRepository.save(readingMistake);
        }
    }

    // DTOs
    public record ReadingAttemptResult(
            UUID attemptId,
            Boolean passed,
            BigDecimal accuracyScore,
            BigDecimal matchPercentage,
            List<MistakeInfo> mistakes) {
    }

    public record ComparisonResult(
            BigDecimal accuracyScore,
            BigDecimal matchPercentage,
            List<MistakeInfo> mistakes) {
    }

    public record MistakeInfo(
            String expectedWord,
            String spokenWord,
            String mistakeType,
            Integer position) {
    }
}
