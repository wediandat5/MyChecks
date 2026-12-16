package edu.wsu.mutation;

public class CharacterSearch {

    public boolean containsCharacter(String text, char target) {

        if (text == null) {
            return false;
        }

        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == target) {
                return true;
            }
        }

        return false;
    }
}
