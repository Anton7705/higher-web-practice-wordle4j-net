package ru.yandex.practicum;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WordNormalizerTest {

    @Test
    @DisplayName("Нормализация: нижний регистр, trim, ё→е")
    void testNormalize() {
        assertEquals("ежик", WordNormalizer.normalize("Ёжик"));
        assertEquals("ежик", WordNormalizer.normalize("  Ёжик  "));
        assertEquals("слово", WordNormalizer.normalize("Слово"));
        assertEquals("", WordNormalizer.normalize(null));
        assertEquals("", WordNormalizer.normalize("   "));
    }
}