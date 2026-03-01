package com.akuralearn.util;

/**
 * Utility class for calculating string similarity using Levenshtein distance
 * Used for assessment answer comparison
 */
public class SimilarityScorer {

    /**
     * Calculate similarity score between two strings using Levenshtein distance
     * Returns a score between 0.0 (completely different) and 1.0 (identical)
     */
    public static double calculateSimilarity(String s1, String s2) {
        if (s1 == null || s2 == null) {
            return 0.0;
        }

        // Normalize strings (lowercase, trim)
        String str1 = s1.toLowerCase().trim();
        String str2 = s2.toLowerCase().trim();

        if (str1.equals(str2)) {
            return 1.0;
        }

        int maxLength = Math.max(str1.length(), str2.length());
        if (maxLength == 0) {
            return 1.0;
        }

        int distance = levenshteinDistance(str1, str2);
        return 1.0 - ((double) distance / maxLength);
    }

    /**
     * Calculate Levenshtein distance between two strings
     */
    private static int levenshteinDistance(String s1, String s2) {
        int[][] dp = new int[s1.length() + 1][s2.length() + 1];

        for (int i = 0; i <= s1.length(); i++) {
            dp[i][0] = i;
        }

        for (int j = 0; j <= s2.length(); j++) {
            dp[0][j] = j;
        }

        for (int i = 1; i <= s1.length(); i++) {
            for (int j = 1; j <= s2.length(); j++) {
                int cost = (s1.charAt(i - 1) == s2.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                        Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                        dp[i - 1][j - 1] + cost);
            }
        }

        return dp[s1.length()][s2.length()];
    }

    /**
     * Determine if answer is correct based on similarity threshold
     * Threshold: >= 0.8 is considered correct
     */
    public static boolean isCorrect(String correctAnswer, String studentAnswer, double threshold) {
        double similarity = calculateSimilarity(correctAnswer, studentAnswer);
        return similarity >= threshold;
    }

    /**
     * Categorize mistake type based on similarity score and error patterns
     */
    public static String categorizeMistake(String correctAnswer, String studentAnswer, double similarity) {
        if (similarity >= 0.8) {
            return "MINOR_TYPO";
        } else if (similarity >= 0.6) {
            return "LETTER_REVERSAL"; // Common in dyslexia (b/d, p/q)
        } else if (similarity >= 0.4) {
            return "WORD_CONFUSION"; // Similar words confused
        } else if (similarity >= 0.2) {
            return "PHONETIC_ERROR"; // Sound-based error
        } else {
            return "COMPLETE_MISMATCH";
        }
    }
}
