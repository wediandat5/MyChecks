package edu.wsu.mutation;

import org.junit.Test;
import static org.junit.Assert.*;

public class CharacterSearchTest {

    private final CharacterSearch search =
        new CharacterSearch();

    @Test
    public void testCharacterExists() {
        assertTrue(search.containsCharacter("Booke", 'e'));
    }

    @Test
    public void testCharacterDoesNotExist() {
        assertFalse(search.containsCharacter("Booke", 'z'));
    }

    @Test
    public void testFirstCharacter() {
        assertTrue(search.containsCharacter("Booke", 'B'));
    }

    @Test
    public void testMiddleCharacter() {
        assertTrue(search.containsCharacter("Booke", 'o'));
    }

    @Test
    public void testLastCharacter() {
        assertTrue(search.containsCharacter("Booke", 'e'));
    }

    @Test
    public void testEmptyString() {
        assertFalse(search.containsCharacter("", 'a'));
    }

    @Test
    public void testNullString() {
        assertFalse(search.containsCharacter(null, 'a'));
    }

    @Test
    public void testSingleMatchingCharacter() {
        assertTrue(search.containsCharacter("a", 'a'));
    }

    @Test
    public void testSingleNonMatchingCharacter() {
        assertFalse(search.containsCharacter("a", 'b'));
    }

    @Test
    public void testCaseSensitivity() {
        assertFalse(search.containsCharacter("Booke", 'b'));
    }
}
