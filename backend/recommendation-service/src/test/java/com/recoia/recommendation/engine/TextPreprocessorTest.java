package com.recoia.recommendation.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextPreprocessorTest {

    private final TextPreprocessor preprocessor = new TextPreprocessor();

    private List<String> terms(String text) {
        return preprocessor.tokenize(text).stream().map(TextPreprocessor.Token::term).toList();
    }

    @Test
    void removesAccentsStopWordsAndPlurals() {
        assertEquals(List.of("securite", "reseau"), terms("La sécurité des réseaux"));
    }

    @Test
    void groupsSynonymExpressions() {
        assertEquals(terms("Intelligence artificielle"), terms("IA"));
        assertEquals(terms("Machine Learning"), terms("apprentissage automatique"));
    }

    @Test
    void keepsProgrammingLanguageNames() {
        assertEquals(List.of("c++", "c#", "r", "c"), terms("C++, C#, R et C"));
    }

    @Test
    void keepsAccentedFormForDisplay() {
        assertEquals("sécurité", preprocessor.tokenize("Sécurité").get(0).surface());
    }

    @Test
    void emptyTextGivesNoTerm() {
        assertTrue(terms("   ").isEmpty());
        assertTrue(terms(null).isEmpty());
    }
}
