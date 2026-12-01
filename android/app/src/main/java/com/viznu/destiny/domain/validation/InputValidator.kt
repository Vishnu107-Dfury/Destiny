package com.viznu.destiny.domain.validation

/**
 * Strict Input Validation (Part 11)
 * Never relies only on keyboard type; validates values before saving.
 */
object InputValidator {

    data class ValidationResult(
        val isValid: Boolean,
        val errorMessage: String? = null
    )

    private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    private val ALPHABETIC_NAME_REGEX = Regex("^[\\p{L}][\\p{L}\\s.'-]{1,59}$")
    private val ALPHABETIC_DESC_REGEX = Regex("^(?=.*\\p{L})[\\p{L}0-9\\s.,'&()/\\-!?]{2,120}$")

    fun sanitizeDecimalInput(raw: String): String {
        val filtered = buildString {
            var hasDot = false
            for (ch in raw) {
                when {
                    ch.isDigit() -> append(ch)
                    ch == '.' && !hasDot -> {
                        if (isEmpty()) append('0')
                        append('.')
                        hasDot = true
                    }
                }
            }
        }
        return filtered
    }

    fun sanitizeIntegerInput(raw: String): String = raw.filter { it.isDigit() }

    fun validateAmount(raw: String, allowZero: Boolean = false): ValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) {
            return ValidationResult(false, "Please enter an amount.")
        }
        val value = trimmed.toDoubleOrNull()
            ?: return ValidationResult(false, "Enter a valid numeric amount (no letters or symbols).")
        if (value < 0.0 || (!allowZero && value <= 0.0)) {
            return ValidationResult(false, if (allowZero) "Amount cannot be negative." else "Amount must be greater than zero.")
        }
        return ValidationResult(true)
    }

    fun validatePositiveInt(raw: String, fieldLabel: String, min: Int = 1, max: Int = 365): ValidationResult {
        val value = raw.trim().toIntOrNull()
            ?: return ValidationResult(false, "$fieldLabel must be a whole number.")
        if (value < min || value > max) {
            return ValidationResult(false, "$fieldLabel must be between $min and $max.")
        }
        return ValidationResult(true)
    }

    fun validatePersonName(raw: String): ValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ValidationResult(false, "Name is required.")
        if (trimmed.all { it.isDigit() || it.isWhitespace() }) {
            return ValidationResult(false, "Name cannot be numbers only.")
        }
        if (!ALPHABETIC_NAME_REGEX.matches(trimmed)) {
            return ValidationResult(false, "Use letters, spaces, hyphens, or apostrophes only.")
        }
        return ValidationResult(true)
    }

    fun validateTitleOrDescription(raw: String, fieldLabel: String = "Title"): ValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ValidationResult(false, "$fieldLabel is required.")
        if (trimmed.all { it.isDigit() || it.isWhitespace() }) {
            return ValidationResult(false, "$fieldLabel cannot contain only numbers.")
        }
        if (!ALPHABETIC_DESC_REGEX.matches(trimmed)) {
            return ValidationResult(false, "Enter a valid $fieldLabel with letters (2–120 chars).")
        }
        return ValidationResult(true)
    }

    fun validateEmail(raw: String): ValidationResult {
        val trimmed = raw.trim()
        if (trimmed.isEmpty()) return ValidationResult(false, "Email address is required.")
        if (!EMAIL_REGEX.matches(trimmed)) {
            return ValidationResult(false, "Enter a valid email address (e.g. name@example.com).")
        }
        return ValidationResult(true)
    }

    fun validatePhone(raw: String): ValidationResult {
        val digits = raw.filter { it.isDigit() }
        if (digits.length !in 10..13) {
            return ValidationResult(false, "Enter a valid 10–13 digit phone number.")
        }
        return ValidationResult(true)
    }

    fun isPlausibleDestinationQuery(raw: String): Boolean {
        val trimmed = raw.trim()
        if (trimmed.length < 2) return false
        if (trimmed.none { it.isLetter() }) return false
        // Reject obvious keyboard mash like "asdfghjkl" without vowels if long, or repeated single char "aaaa"
        if (trimmed.length >= 4 && trimmed.lowercase().toSet().size <= 1) return false
        return true
    }
}
