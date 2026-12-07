package com.recoia.catalog.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.recoia.catalog.entity.Level;
import com.recoia.catalog.entity.Modality;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class FormationRowParserTest {

    private static Map<String, Object> validRow() {
        return new HashMap<>(Map.of(
                "title", "Java", "description", "Cours Java", "category", "Génie logiciel",
                "level", "Débutant", "modality", "En ligne", "durationHours", 12,
                "provider", "Institut", "keywords", "Java|POO"));
    }

    @Test
    void parsesFrenchLabelsAndKeywords() {
        FormationRowParser.Row row = FormationRowParser.parse(validRow());

        assertEquals(Level.DEBUTANT, row.level());
        assertEquals(Modality.EN_LIGNE, row.modality());
        assertEquals(2, row.keywords().size());
        assertEquals("Français", row.language());
    }

    @Test
    void acceptsAJsonKeywordList() {
        Map<String, Object> values = validRow();
        values.put("keywords", List.of("a", "b", "c"));

        assertEquals(3, FormationRowParser.parse(values).keywords().size());
    }

    @Test
    void reportsMissingTitle() {
        Map<String, Object> values = validRow();
        values.remove("title");

        var error = assertThrows(IllegalArgumentException.class, () -> FormationRowParser.parse(values));
        assertTrue(error.getMessage().contains("title"));
    }

    @Test
    void rejectsInvalidDurationLevelAndUrl() {
        for (var invalid : Map.of("durationHours", "zéro", "level", "expert",
                "imageUrl", "javascript:alert(1)").entrySet()) {
            Map<String, Object> values = validRow();
            values.put(invalid.getKey(), invalid.getValue());

            assertThrows(IllegalArgumentException.class, () -> FormationRowParser.parse(values));
        }
    }
}
