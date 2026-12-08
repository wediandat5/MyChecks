
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class HalsteadLengthCheckTest {

    private HalsteadLengthCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new HalsteadLengthCheck());
        check.beginTree(null);
    }

    private DetailAST createToken(int type, String text) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);
        return ast;
    }

    @Test
    void testNoTokens() {
        assertEquals(0, check.getHalsteadLength());
    }

    @Test
    void testOperatorsOnly() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.MINUS, "-"));

        assertEquals(2, check.getHalsteadLength());
    }

    @Test
    void testOperandsOnly() {
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "10"));

        assertEquals(2, check.getHalsteadLength());
    }

    @Test
    void testMixedTokens() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.MINUS, "-"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "10"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "20"));

        assertEquals(5, check.getHalsteadLength());
    }

    @Test
    void testRepeatedTokens() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(4, check.getHalsteadLength());
    }

    @Test
    void testResetLength() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        check.beginTree(null);

        assertEquals(0, check.getHalsteadLength());
    }

    @Test
    void testFinishTree() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "10"));

        doNothing().when(check)
                .log(1, "halstead.length", 3);

        check.finishTree(null);

        verify(check).log(1, "halstead.length", 3);

        verify(check, never())
                .log(eq(1), eq("halstead.volume"), anyString());
    }
}
