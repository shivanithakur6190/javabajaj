package com.chitkara.bfhl.service;

import com.chitkara.bfhl.dto.BfhlRequest;
import com.chitkara.bfhl.dto.BfhlResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementation of BfhlService.
 *
 * Business rules:
 * - Numbers (numeric strings) are split into odd and even lists (returned as strings).
 * - Alphabetic strings (single or multi-char) are returned in UPPERCASE.
 * - Special characters (non-alphanumeric) are kept as-is.
 * - sum = total sum of all numeric values across all numeric tokens.
 * - concat_string = all alphabetical chars from the input (flattened),
 *   collected in order, then REVERSED, then alternating caps applied
 *   (index 0 → uppercase, index 1 → lowercase, index 2 → uppercase, …).
 */
@Service
public class BfhlServiceImpl implements BfhlService {

    @Value("${app.user.full-name}")
    private String fullName;

    @Value("${app.user.dob}")
    private String dob;

    @Value("${app.user.email}")
    private String email;

    @Value("${app.user.roll-number}")
    private String rollNumber;

    @Override
    public BfhlResponse processData(BfhlRequest request) {

        List<String> data = request.getData();

        List<String> oddNumbers       = new ArrayList<>();
        List<String> evenNumbers      = new ArrayList<>();
        List<String> alphabets        = new ArrayList<>();
        List<String> specialCharacters = new ArrayList<>();

        long totalSum = 0;

        // Collect all individual alphabet characters (in input order) for concat logic
        StringBuilder allAlphaChars = new StringBuilder();

        for (String token : data) {

            if (isNumeric(token)) {
                // ---------- number token ----------
                long value = Long.parseLong(token);
                totalSum += value;

                if (value % 2 == 0) {
                    evenNumbers.add(token);
                } else {
                    oddNumbers.add(token);
                }

            } else if (isAllAlphabetic(token)) {
                // ---------- alphabet token ----------
                alphabets.add(token.toUpperCase());

                // Collect every character for concat_string computation
                for (char c : token.toCharArray()) {
                    allAlphaChars.append(c);
                }

            } else {
                // ---------- special character token ----------
                // A token may be a mix or purely special; treat whole token as special
                specialCharacters.add(token);
            }
        }

        // Build concat_string:
        // 1. Take all collected alpha chars (in original order)
        // 2. Reverse the sequence
        // 3. Apply alternating caps: index 0 → UPPER, index 1 → lower, …
        String concatString = buildConcatString(allAlphaChars.toString());

        // Build user_id: full_name_ddmmyyyy (all lowercase, spaces/hyphens → _)
        String userId = buildUserId();

        return BfhlResponse.builder()
                .isSuccess(true)
                .userId(userId)
                .email(email)
                .rollNumber(rollNumber)
                .oddNumbers(oddNumbers)
                .evenNumbers(evenNumbers)
                .alphabets(alphabets)
                .specialCharacters(specialCharacters)
                .sum(String.valueOf(totalSum))
                .concatString(concatString)
                .build();
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    /**
     * Returns true if the entire token represents an integer number.
     * Handles optional leading minus sign for safety.
     */
    private boolean isNumeric(String token) {
        if (token == null || token.isEmpty()) return false;
        int start = 0;
        if (token.charAt(0) == '-') {
            if (token.length() == 1) return false;
            start = 1;
        }
        for (int i = start; i < token.length(); i++) {
            if (!Character.isDigit(token.charAt(i))) return false;
        }
        return true;
    }

    /**
     * Returns true if every character in the token is an ASCII letter.
     */
    private boolean isAllAlphabetic(String token) {
        if (token == null || token.isEmpty()) return false;
        for (char c : token.toCharArray()) {
            if (!Character.isLetter(c)) return false;
        }
        return true;
    }

    /**
     * Builds the concat_string:
     *   - Reverse the collected character sequence
     *   - Alternate case starting with UPPERCASE at index 0
     *
     * Example A: input chars = [a, R]  → reversed = [R, a]
     *            alternating  = [R(upper), a(lower)] → "Ra"
     *
     * Example B: input chars = [a, y, b] → reversed = [b, y, a]
     *            alternating  = [B, y, A] → "ByA"
     *
     * Example C: input chars = [A,B,C,D, D,O,E] (from "ABCD","DOE")
     *            reversed = [E,O,D,D,C,B,A]  → no wait:
     *            original order as traversed: A B C D D O E
     *            reversed: E O D D C B A
     *            alternating: E(upper) o(lower) D(upper) d(lower) C(upper) b(lower) A(upper)
     *            → "EoDdCbAa"   ← matches expected output
     */
    private String buildConcatString(String allChars) {
        if (allChars.isEmpty()) return "";

        // Reverse
        String reversed = new StringBuilder(allChars).reverse().toString();

        // Alternating caps
        StringBuilder result = new StringBuilder();
        for (int i = 0; i < reversed.length(); i++) {
            char c = reversed.charAt(i);
            if (i % 2 == 0) {
                result.append(Character.toUpperCase(c));
            } else {
                result.append(Character.toLowerCase(c));
            }
        }
        return result.toString();
    }

    /**
     * Builds user_id in format: full_name_ddmmyyyy (all lowercase).
     * Replaces spaces and hyphens with underscores.
     */
    private String buildUserId() {
        String normalised = fullName.toLowerCase()
                .replaceAll("[\\s\\-]+", "_");
        return normalised + "_" + dob;
    }
}
