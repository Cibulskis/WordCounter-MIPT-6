package com.example.counterv202610191030;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class TextAnalyzerTest {

    private final TextAnalyzer analyzer = new TextAnalyzer();

    @Test
    public void sentences_textWithoutTerminatorIsOneSentence() {
        assertEquals(1, analyzer.countSentences("Labas rytas"));
    }

    @Test
    public void sentences_periodSplitsIntoTwoSentences() {
        assertEquals(2, analyzer.countSentences("Rugsėjo 1 prasidėjo karas. Liūdna"));
    }

    @Test
    public void sentences_questionAndExclamationAreTerminators() {
        assertEquals(2, analyzer.countSentences("Kas čia? Taip!"));
    }

    @Test
    public void sentences_repeatedMarksCountAsOneBoundary() {
        assertEquals(1, analyzer.countSentences("Sveiki!!!"));
    }

    @Test
    public void sentences_punctuationOnlyIsZero() {
        assertEquals(0, analyzer.countSentences("!!!"));
        assertEquals(0, analyzer.countSentences("."));
    }

    @Test
    public void sentences_blankFragmentBetweenTerminatorsIsSkipped() {
        assertEquals(1, analyzer.countSentences(".Labas"));
        assertEquals(2, analyzer.countSentences("A. .B"));
        assertEquals(0, analyzer.countSentences(" . "));
    }

    @Test
    public void words_twoPlainWords() {
        assertEquals(2, analyzer.countWords("Labas rytas"));
    }

    @Test
    public void words_numberTokenIsNotAWord() {
        assertEquals(4, analyzer.countWords("Rugsėjo 1 prasidėjo karas. Liūdna"));
    }

    @Test
    public void words_extraWhitespaceDoesNotCreateWords() {
        assertEquals(2, analyzer.countWords("  Labas   rytas  "));
    }

    @Test
    public void words_punctuationStaysWithTheWord() {
        assertEquals(1, analyzer.countWords("karas."));
    }

    @Test
    public void words_hyphenatedTokenIsOneWord() {
        assertEquals(1, analyzer.countWords("labas-rytas"));
    }

    @Test
    public void words_lithuanianLettersCountAsLetters() {
        assertEquals(2, analyzer.countWords("Ąžuolas auga."));
    }

    @Test
    public void characters_includeSpacesLettersAndMarks() {
        assertEquals(11, analyzer.countCharacters("Labas rytas"));
        assertEquals(33, analyzer.countCharacters("Rugsėjo 1 prasidėjo karas. Liūdna"));
    }

    @Test
    public void characters_officialExamplesExcludeSurroundingQuotes() {
        assertEquals(11, analyzer.countCharacters("Labas rytas"));
        assertEquals(33, analyzer.countCharacters("Rugsėjo 1 prasidėjo karas. Liūdna"));
        assertEquals(13, analyzer.countCharacters("„Labas rytas“"));
        assertEquals(35, analyzer.countCharacters("„Rugsėjo 1 prasidėjo karas. Liūdna“"));
    }

    @Test
    public void singleLine_keepsTheSameCharacterCount() {
        String unix = "Labas\nrytas";
        String windows = "Labas\r\nrytas";
        String classic = "Labas\rrytas";
        assertEquals("Labas rytas", analyzer.toSingleLine(unix));
        assertEquals("Labas  rytas", analyzer.toSingleLine(windows));
        assertEquals("Labas rytas", analyzer.toSingleLine(classic));
        assertEquals(analyzer.countCharacters(unix), analyzer.countCharacters(analyzer.toSingleLine(unix)));
        assertEquals(analyzer.countCharacters(windows), analyzer.countCharacters(analyzer.toSingleLine(windows)));
        assertEquals(analyzer.countCharacters(classic), analyzer.countCharacters(analyzer.toSingleLine(classic)));
        assertEquals("", analyzer.toSingleLine(null));
    }

    @Test
    public void characters_spacesAreCounted() {
        assertEquals(17, analyzer.countCharacters("  Labas   rytas  "));
    }

    @Test
    public void characters_emojiIsOneSymbol() {
        assertEquals(2, analyzer.countCharacters("A😀"));
    }

    @Test
    public void numbers_singleDigit() {
        assertEquals(1, analyzer.countNumbers("Rugsėjo 1 prasidėjo karas. Liūdna"));
    }

    @Test
    public void numbers_digitSequenceIsOneNumber() {
        assertEquals(1, analyzer.countNumbers("2026"));
        assertEquals(2, analyzer.countNumbers("1 ir 2"));
    }

    @Test
    public void numbers_digitsInsideWordStillCount() {
        assertEquals(1, analyzer.countNumbers("15min"));
        assertEquals(1, analyzer.countWords("15min"));
    }

    @Test
    public void numbers_noneInPlainText() {
        assertEquals(0, analyzer.countNumbers("Labas rytas"));
    }

    @Test
    public void officialExample_labasRytas() {
        assertMetrics("Labas rytas", 1, 2, 11, 0);
    }

    @Test
    public void officialExample_rugsejo() {
        assertMetrics("Rugsėjo 1 prasidėjo karas. Liūdna", 2, 4, 33, 1);
    }

    @Test
    public void edge_nullAndEmpty() {
        assertMetrics(null, 0, 0, 0, 0);
        assertMetrics("", 0, 0, 0, 0);
    }

    @Test
    public void edge_whitespaceOnlyKeepsCharacterCount() {
        assertMetrics("   ", 0, 0, 3, 0);
    }

    @Test
    public void edge_decimalPointSplitsSentencesAndNumbers() {
        assertMetrics("1.5", 2, 0, 3, 2);
    }

    @Test
    public void edge_yearAndAge() {
        assertMetrics("2026 m. sukanka 12 metų.", 2, 3, 24, 2);
    }

    @Test
    public void edge_newlinesAreWhitespaceBetweenWords() {
        assertMetrics("Labas\nrytas", 1, 2, 11, 0);
    }

    @Test
    public void singleLine_emptyTextStaysEmpty() {
        assertEquals("", analyzer.toSingleLine(""));
        assertEquals(" ", analyzer.toSingleLine("\n"));
        assertEquals(" ", analyzer.toSingleLine("\r"));
    }

    @Test
    public void words_symbolsAndEmojiAreNotWords() {
        assertEquals(0, analyzer.countWords("!!!"));
        assertEquals(0, analyzer.countWords("😀"));
        assertEquals(1, analyzer.countWords("1😀a"));
        assertEquals(2, analyzer.countNumbers("12😀3"));
    }

    @Test
    public void letters_emptyTokenAndSupplementaryCharacters() throws Exception {
        java.lang.reflect.Method containsLetter = TextAnalyzer.class.getDeclaredMethod("containsLetter", String.class);
        containsLetter.setAccessible(true);
        assertEquals(false, containsLetter.invoke(analyzer, ""));
        assertEquals(false, containsLetter.invoke(analyzer, "😀"));
        assertEquals(true, containsLetter.invoke(analyzer, "ą"));
        assertEquals(true, containsLetter.invoke(analyzer, "1a"));
    }

    private void assertMetrics(String text, int sentences, int words, int characters, int numbers) {
        TextAnalyzer.Result result = analyzer.analyze(text);
        assertEquals(sentences, result.sentences);
        assertEquals(words, result.words);
        assertEquals(characters, result.characters);
        assertEquals(numbers, result.numbers);
        assertEquals(sentences, analyzer.countSentences(text));
        assertEquals(words, analyzer.countWords(text));
        assertEquals(characters, analyzer.countCharacters(text));
        assertEquals(numbers, analyzer.countNumbers(text));
    }
}
