package com.recoia.recommendation.engine;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Transforme un texte libre (français ou anglais) en liste de termes comparables :
 * minuscules, suppression des accents, regroupement des expressions composées,
 * retrait des mots vides et racinisation légère des pluriels.
 */
public class TextPreprocessor {

    /** Expressions à traiter comme un seul terme, synonymes compris. L'ordre compte. */
    private static final Map<String, String> PHRASES = new LinkedHashMap<>();

    static {
        PHRASES.put("intelligence artificielle", "ia");
        PHRASES.put("artificial intelligence", "ia");
        PHRASES.put("apprentissage automatique", "machine_learning");
        PHRASES.put("machine learning", "machine_learning");
        PHRASES.put("apprentissage profond", "deep_learning");
        PHRASES.put("deep learning", "deep_learning");
        PHRASES.put("reseaux de neurones", "deep_learning");
        PHRASES.put("science des donnees", "data_science");
        PHRASES.put("data science", "data_science");
        PHRASES.put("analyse de donnees", "analyse_donnees");
        PHRASES.put("data analysis", "analyse_donnees");
        PHRASES.put("bases de donnees", "base_donnees");
        PHRASES.put("base de donnees", "base_donnees");
        PHRASES.put("developpement web", "developpement_web");
        PHRASES.put("web development", "developpement_web");
        PHRASES.put("developpement mobile", "developpement_mobile");
        PHRASES.put("cyber securite", "cybersecurite");
        PHRASES.put("securite informatique", "cybersecurite");
        PHRASES.put("cybersecurity", "cybersecurite");
        PHRASES.put("spring boot", "spring_boot");
        PHRASES.put("genie logiciel", "genie_logiciel");
        PHRASES.put("experience utilisateur", "ux");
        PHRASES.put("marketing digital", "marketing_digital");
        PHRASES.put("node.js", "nodejs");
        PHRASES.put("power bi", "power_bi");
    }

    private static final Set<String> STOP_WORDS = Set.of(
            // français
            "le", "la", "les", "un", "une", "des", "du", "de", "et", "ou", "en", "dans", "pour", "par",
            "sur", "sous", "avec", "sans", "au", "aux", "ce", "ces", "cette", "son", "sa", "ses", "leur",
            "leurs", "vos", "votre", "nos", "notre", "mes", "mon", "ma", "je", "tu", "il", "elle", "nous",
            "vous", "ils", "elles", "qui", "que", "quoi", "dont", "est", "sont", "etre", "avoir", "plus",
            "moins", "tres", "bien", "comme", "ainsi", "afin", "chez", "entre", "vers", "depuis", "tout",
            "tous", "toute", "toutes", "pas", "ne", "se", "si", "mais", "donc", "car", "aussi", "puis",
            "jusqu", "grace", "veux", "souhaite", "devenir", "travailler",
            // anglais
            "the", "and", "of", "to", "in", "for", "with", "on", "an", "is", "are", "be", "by", "or",
            "from", "your", "you", "my",
            // mots génériques du domaine : présents partout, donc peu discriminants
            "formation", "cours", "module", "apprendre", "apprentissage", "maitriser", "decouvrir",
            "introduction", "objectif", "informatique", "systeme", "numerique", "pratique", "projet", "niveau", "etudiant", "concept",
            "notion", "base", "avance", "debutant", "intermediaire", "mettre", "oeuvre", "savoir",
            "creer", "utiliser", "comprendre", "construire", "concevoir", "partir");

    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern ELISION = Pattern.compile("\\b(l|d|j|c|qu|n|s|m|t)['’]");
    private static final Pattern SEPARATORS = Pattern.compile("[^a-z0-9+#_.]+");
    private static final Pattern EDGE_DOTS = Pattern.compile("^\\.+|\\.+$");

    /** Libellés lisibles des expressions regroupées. */
    private static final Map<String, String> LABELS = Map.of(
            "ia", "intelligence artificielle",
            "base_donnees", "bases de données",
            "analyse_donnees", "analyse de données",
            "developpement_web", "développement web",
            "developpement_mobile", "développement mobile",
            "genie_logiciel", "génie logiciel",
            "marketing_digital", "marketing digital",
            "ux", "UX");

    private static final Pattern WORDS = Pattern.compile("[^\\p{L}\\p{N}]+");

    /** Un terme normalisé et la forme lisible dont il provient. */
    public record Token(String term, String surface) {
    }

    public List<Token> tokenize(String text) {
        List<Token> tokens = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return tokens;
        }
        String normalized = ELISION.matcher(text.toLowerCase(Locale.FRENCH)).replaceAll(" ");
        Map<String, String> accented = accentedForms(normalized);
        normalized = stripAccents(normalized).replace('-', ' ');
        for (Map.Entry<String, String> phrase : PHRASES.entrySet()) {
            normalized = normalized.replace(phrase.getKey(), phrase.getValue());
        }
        for (String raw : SEPARATORS.split(normalized)) {
            String word = EDGE_DOTS.matcher(raw).replaceAll("");
            if (!isMeaningful(word)) {
                continue;
            }
            String stem = stem(word);
            if (!STOP_WORDS.contains(stem)) {
                tokens.add(new Token(stem, label(word, accented)));
            }
        }
        return tokens;
    }

    /** Mémorise l'écriture accentuée de chaque mot pour un affichage correct. */
    private static Map<String, String> accentedForms(String text) {
        Map<String, String> forms = new HashMap<>();
        for (String word : WORDS.split(text)) {
            forms.putIfAbsent(stripAccents(word), word);
        }
        return forms;
    }

    private static String label(String word, Map<String, String> accented) {
        String fixed = LABELS.get(word);
        if (fixed != null) {
            return fixed;
        }
        return Arrays.stream(word.split("_"))
                .map(part -> accented.getOrDefault(part, part))
                .collect(Collectors.joining(" "));
    }

    private static boolean isMeaningful(String word) {
        if (word.isEmpty() || STOP_WORDS.contains(word)) {
            return false;
        }
        // « C » et « R » sont des langages : ce sont les seuls termes d'une lettre conservés.
        if (word.length() == 1) {
            return word.equals("c") || word.equals("r");
        }
        return !word.chars().allMatch(Character::isDigit);
    }

    /** Racinisation volontairement simple : retire la marque du pluriel. */
    private static String stem(String word) {
        boolean plural = word.length() > 3
                && (word.endsWith("s") || word.endsWith("x"))
                && !word.endsWith("ss");
        return plural ? word.substring(0, word.length() - 1) : word;
    }

    static String stripAccents(String text) {
        return DIACRITICS.matcher(Normalizer.normalize(text, Normalizer.Form.NFD)).replaceAll("");
    }
}
