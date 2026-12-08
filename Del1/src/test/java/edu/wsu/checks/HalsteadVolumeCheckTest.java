
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class HalsteadVolumeCheckTest {

    private HalsteadVolumeCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new HalsteadVolumeCheck());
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
        assertEquals(0.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testSingleOperator() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));

        assertEquals(0.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testSingleOperand() {
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(0.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testTwoDistinctTokens() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(2.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testFourDistinctTokens() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.MINUS, "-"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "10"));

        assertEquals(8.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testRepeatedTokens() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        assertEquals(4.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testResetVolume() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        check.beginTree(null);

        assertEquals(0.0, check.getHalsteadVolume(), 0.001);
    }

    @Test
    void testFinishTree() {
        check.visitToken(createToken(TokenTypes.PLUS, "+"));
        check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

        doNothing().when(check)
                .log(1, "halstead.volume", "2.00");

        check.finishTree(null);

        verify(check).log(1, "halstead.volume", "2.00");

        verify(check, never())
                .log(eq(1), eq("halstead.length"), anyInt());
    }
}
