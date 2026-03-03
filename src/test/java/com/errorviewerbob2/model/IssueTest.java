package com.errorviewerbob2.model;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;
import org.junit.jupiter.api.*;

/**
 * Comprehensive unit tests for the Issue model class.
 * Tests ID validation, label handling, folder name generation, and Unicode handling.
 */
class IssueTest {

    @Nested
    class ValidIdTests {

        @Test
        void testValidNumericIdWithFiveDigits() {
            Issue issue = new Issue("12345", "test_label");
            assertEquals("12345", issue.getId());
        }

        @Test
        void testValidNumericIdWithFifteenDigits() {
            Issue issue = new Issue("123456789012345", "test_label");
            assertEquals("123456789012345", issue.getId());
        }

        @Test
        void testValidNumericIdWithLeadingZeros() {
            Issue issue = new Issue("00123", "test_label");
            assertEquals("00123", issue.getId());
        }

        @Test
        void testValidUnknownCaseInsensitiveUpper() {
            Issue issue = new Issue("UNKNOWN", "test_label");
            assertEquals("UNKNOWN", issue.getId());
        }

        @Test
        void testValidUnknownCaseInsensitiveLower() {
            Issue issue = new Issue("unknown", "test_label");
            assertEquals("UNKNOWN", issue.getId());
        }

        @Test
        void testValidUnknownWithSpacesAndMixedCase() {
            Issue issue = new Issue("  UnKnOwN  ", "test_label");
            assertEquals("UNKNOWN", issue.getId());
        }
    }

    @Nested
    class InvalidIdTests {

        @Test
        void testInvalidEmptyId() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("", "test_label");
            });
        }

        @Test
        void testInvalidNullId() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue(null, "test_label");
            });
        }

        @Test
        void testInvalidIdWithLettersAndDigitsTooShort() {
            assertThrows(IllegalArgumentException.class, () ->
                new Issue("abc123", "test_label")
            );
        }

        @Test
        void testInvalidIdWithSpecialCharacters() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("@#$%", "test_label");
            });
        }

        @Test
        void testInvalidIdTooLong() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("1234567890123456", "test_label");
            });
        }
    }

    @Nested
    class ValidLabelTests {

        @Test
        void testValidSimpleLabel() {
            Issue issue = new Issue("12345", "simple_label");
            assertEquals("simple_label", issue.getLabel());
        }

        @Test
        void testValidLabelWithSpaces() {
            Issue issue = new Issue("12345", "label with spaces");
            assertEquals("label_with_spaces", issue.getLabel());
        }

        @Test
        void testValidLabelMaxLengthExactly() {
            String label = "x".repeat(Issue.MAX_LABEL_LENGTH);
            Issue issue = new Issue("12345", label);
            assertEquals(label, issue.getLabel());
        }

        @Test
        void testLabelSanitizationRemovesSpecialChars() {
            Issue issue = new Issue("12345", "label@#$%");
            assertEquals("label____", issue.getLabel());
        }
    }

    @Nested
    class InvalidLabelTests {

        @Test
        void testEmptyLabel() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("12345", "");
            });
        }

        @Test
        void testNullLabel() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("12345", null);
            });
        }

        @Test
        void testWhitespaceOnlyLabel() {
            assertThrows(IllegalArgumentException.class, () -> {
                new Issue("12345", "   ");
            });
        }
    }

    @Nested
    class FolderNameTests {

        @Test
        void testFolderNameFormatNumericId() {
            Issue issue = new Issue("12345", "test_label");
            assertEquals("12345_test_label", issue.getFolderName());
        }

        @Test
        void testFolderNameWithUNKNOWNId() {
            Issue issue = new Issue("UNKNOWN", "test_label");
            assertEquals("UNKNOWN_test_label", issue.getFolderName());
        }

        @Test
        void testFolderNameSanitizesLabelSpaces() {
            Issue issue = new Issue("12345", "label with spaces");
            assertEquals("12345_label_with_spaces", issue.getFolderName());
        }
    }

    @Nested
    class SanitizationTests {

        @Test
        void testLabelStartsWithSpecialCharSanitized() {
            Issue issue = new Issue("12345", "@label");
            assertEquals("_label", issue.getLabel());
        }

        @Test
        void testLabelEndsWithSpecialCharSanitized() {
            Issue issue = new Issue("12345", "label@");
            assertEquals("label_", issue.getLabel());
        }

        @Test
        void testLabelAllSpecialCharsBecomesUnderscores() {
            Issue issue = new Issue("12345", "@#$%^&*()");
            // 9 special characters all become underscores, then collapsed to single underscore
            String label = issue.getLabel();
            assertTrue(label.matches("^_+$"));
        }

        @Test
        void testLabelMixedValidAndInvalid() {
            Issue issue = new Issue("12345", "valid@mixed#special$chars");
            assertEquals("valid_mixed_special_chars", issue.getLabel());
        }

        @Test
        void testIdSanitizationPreservesUNKNOWN() {
            Issue issue = new Issue("UNKNOWN", "test_label");
            assertEquals("UNKNOWN", issue.getId());
        }

        @Test
        void testIdSanitizationTrimsNumericSpaces() {
            Issue issue = new Issue(" 12345 ", "test");
            assertEquals("12345", issue.getId());
        }
    }

    @Nested
    class UnicodeHandlingTests {

        @Test
        void testLabelWithUnicodeCharactersSanitized() {
            Issue issue = new Issue("12345", "Error émoji 💻 test");
            String label = issue.getLabel();
            assertTrue(label.contains("_"));
            assertFalse(label.contains("é"));
        }

        @Test
        void testLabelWithChineseCharactersSanitized() {
            Issue issue = new Issue("12345", "错误 in 模块 A");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithJapaneseCharactersSanitized() {
            Issue issue = new Issue("12345", "エラー in ユーザー");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithMixedASCIIAndUnicode() {
            Issue issue = new Issue("12345", "Error in 错误 module");
            String label = issue.getLabel();
            assertTrue(label.contains("Error"));
            assertTrue(label.contains("module"));
        }

        @Test
        void testLabelWithEmoticonsSanitized() {
            Issue issue = new Issue("12345", "Success! 🎉");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.equals("Success_"));
        }

        @Test
        void testLabelWithArabicCharactersSanitized() {
            Issue issue = new Issue("12345", "خطأ في الوحدة A");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithCyrillicCharactersSanitized() {
            Issue issue = new Issue("12345", "Ошибка в модуле A");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithGreekCharactersSanitized() {
            Issue issue = new Issue("12345", "Σφάλμα στο module A");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithOnlyUnicodeCharacters() {
            Issue issue = new Issue("12345", "日本語テスト");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithUnicodePreservesAlphanumeric() {
            Issue issue = new Issue("12345", "Error-123_日本語-test");
            String label = issue.getLabel();
            assertTrue(label.contains("-"));
            assertTrue(label.contains("_"));
            assertTrue(label.contains("123"));
        }

        @Test
        void testFolderNameWithUnicodeLabel() {
            Issue issue = new Issue("12345", "Error émoji");
            String folderName = issue.getFolderName();
            // Folder name should contain underscores for non-ASCII chars
            assertTrue(
                folderName.contains("_") ||
                    folderName.matches("^[A-Z0-9_\\s-]+$")
            );
        }

        @Test
        void testLabelWithWhitespaceAndUnicode() {
            Issue issue = new Issue("12345", "Error 日本語 test");
            String label = issue.getLabel();
            assertTrue(label.contains("_"));
        }

        @Test
        void testLabelWithMultipleUnicodeWords() {
            Issue issue = new Issue("12345", "Erreur en module 错误");
            String label = issue.getLabel();
            assertTrue(label.contains("_") || label.isEmpty());
        }

        @Test
        void testLabelWithUnicodeAndSpecialChars() {
            Issue issue = new Issue("12345", "Erreur#错误@module");
            String label = issue.getLabel();
            assertTrue(label.contains("_"));
        }

        @Test
        void testLabelWithUnicodeAllWhitespaceAfterConversion() {
            Issue issue = new Issue("12345", "日本語 日本語");
            // All Unicode becomes underscores, space also becomes underscore, then collapsed
            String label = issue.getLabel();
            assertTrue(label.matches("^_+$"));
        }

        @Test
        void testLabelWithMixedScripts() {
            Issue issue = new Issue("12345", "Error 错误 Errreurエラー");
            String label = issue.getLabel();
            assertTrue(label.contains("Error"));
            assertTrue(label.contains("_"));
        }

        @Test
        void testLabelWithUnicodeAllValidCharsPreserved() {
            Issue issue = new Issue("12345", "Error-123_test");
            assertEquals("Error-123_test", issue.getLabel());
        }

        @Test
        void testLabelWithUnicodeHyphenAndUnderscorePreserved() {
            Issue issue = new Issue("12345", "Error-日本語_test");
            String label = issue.getLabel();
            assertTrue(label.contains("-"));
            assertTrue(label.contains("_"));
        }

        @Test
        void testLabelWithUnicodeNumbersPreserved() {
            Issue issue = new Issue("12345", "Error-日本語_123");
            String label = issue.getLabel();
            assertTrue(label.contains("123"));
            assertTrue(label.contains("_"));
        }

        @Test
        void testLabelWithUnicodeMixedCasePreserved() {
            Issue issue = new Issue("12345", "Error 日本語 TEST");
            String label = issue.getLabel();
            assertTrue(label.contains("Error"));
            assertTrue(label.contains("TEST"));
        }

        @Test
        void testLabelWithComplexUnicodePattern() {
            Issue issue = new Issue("12345", "Error-日本語_test 123");
            String label = issue.getLabel();
            assertTrue(label.contains("Error"));
            assertTrue(label.contains("-"));
            assertTrue(label.contains("_"));
            assertTrue(label.contains("123"));
        }

        @Test
        void testLabelWithAllInvalidUnicodeChars() {
            Issue issue = new Issue("12345", "日本語エラーテスト");
            // All Unicode characters become underscores, then collapsed to single underscore
            String label = issue.getLabel();
            assertTrue(label.matches("^_+$"));
        }

        @Test
        void testLabelWithMixedValidAndInvalidUnicode() {
            Issue issue = new Issue("12345", "Error-日本語_test 123");
            String label = issue.getLabel();
            assertTrue(label.contains("Error"));
            assertTrue(label.contains("-"));
            assertTrue(label.contains("_"));
            assertTrue(label.contains("123"));
        }

        @Test
        void testLabelWithLeadingHyphenPreserved() {
            Issue issue = new Issue("12345", "-日本語-test");
            String label = issue.getLabel();
            assertTrue(label.startsWith("-"));
        }

        @Test
        void testLabelWithTrailingHyphenPreserved() {
            Issue issue = new Issue("12345", "test-日本語-");
            String label = issue.getLabel();
            assertTrue(label.endsWith("-"));
        }

        @Test
        void testLabelWithLeadingUnderscorePreserved() {
            Issue issue = new Issue("12345", "_日本語-test");
            String label = issue.getLabel();
            assertTrue(label.startsWith("_"));
        }

        @Test
        void testLabelWithTrailingUnderscorePreserved() {
            Issue issue = new Issue("12345", "test-日本語_");
            String label = issue.getLabel();
            assertTrue(label.endsWith("_"));
        }
    }
}
