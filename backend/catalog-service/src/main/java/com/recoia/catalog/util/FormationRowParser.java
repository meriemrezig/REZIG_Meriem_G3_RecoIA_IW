package com.recoia.catalog.util;

import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;
import java.text.Normalizer;
import java.util.Arrays;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/** Valide une ligne importée (CSV ou JSON) et la convertit en données typées. */
public final class FormationRowParser {

    public record Row(String title, String description, String category, Level level, Modality modality,
                      int durationHours, String provider, String language, Set<String> keywords,
                      String imageUrl, String videoUrl) {
    }

    private static final String URL = "^(/[^/].*|https?://.+)$";

    private FormationRowParser() {
    }

    /** @throws IllegalArgumentException avec un message compréhensible si la ligne est invalide */
    public static Row parse(Map<String, Object> values) {
        return new Row(
                required(values, "title", 200),
                required(values, "description", 4000),
                required(values, "category", 100),
                parseEnum(Level.class, required(values, "level", 30), "niveau"),
                parseEnum(Modality.class, required(values, "modality", 30), "modalité"),
                duration(required(values, "durationHours", 10)),
                required(values, "provider", 160),
                optional(values, "language", 40, "Français"),
                keywords(values.get("keywords")),
                url(values, "imageUrl"),
                url(values, "videoUrl"));
    }

    private static String required(Map<String, Object> values, String key, int maxLength) {
        String value = optional(values, key, maxLength, null);
        if (value == null) {
            throw new IllegalArgumentException("champ « " + key + " » obligatoire");
        }
        return value;
    }

    private static String optional(Map<String, Object> values, String key, int maxLength, String fallback) {
        Object raw = values.get(key);
        String value = raw == null ? "" : raw.toString().trim();
        if (value.isEmpty()) {
            return fallback;
        }
        if (value.length() > maxLength) {
            throw new IllegalArgumentException("champ « " + key + " » trop long (" + maxLength + " max.)");
        }
        return value;
    }

    private static String url(Map<String, Object> values, String key) {
        String value = optional(values, key, 500, null);
        if (value != null && !value.matches(URL)) {
            throw new IllegalArgumentException("champ « " + key + " » : adresse invalide");
        }
        return value;
    }

    /** Accepte « Débutant », « DEBUTANT », « En ligne », « en_ligne »... */
    static <E extends Enum<E>> E parseEnum(Class<E> type, String value, String label) {
        String normalized = Normalizer.normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "")
                .trim().toUpperCase(Locale.ROOT).replaceAll("[\\s-]+", "_");
        return Arrays.stream(type.getEnumConstants())
                .filter(constant -> constant.name().equals(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(label + " invalide : « " + value + " »"));
    }

    private static int duration(String value) {
        try {
            int hours = Integer.parseInt(value);
            if (hours >= 1 && hours <= 2000) {
                return hours;
            }
        } catch (NumberFormatException ignored) {
            // traité par le message commun ci-dessous
        }
        throw new IllegalArgumentException("durée invalide : « " + value + " » (entier de 1 à 2000)");
    }

    /** Liste JSON, ou texte séparé par « | » dans un CSV. */
    private static Set<String> keywords(Object raw) {
        if (raw == null) {
            return Set.of();
        }
        Collection<?> items = raw instanceof Collection<?> list ? list : Arrays.asList(raw.toString().split("\\|"));
        Set<String> result = items.stream().map(item -> String.valueOf(item).trim())
                .filter(item -> !item.isEmpty())
                .collect(Collectors.toCollection(LinkedHashSet::new));
        if (result.size() > 20 || result.stream().anyMatch(k -> k.length() > 80)) {
            throw new IllegalArgumentException("mots-clés : 20 maximum, 80 caractères chacun");
        }
        return result;
    }
}
