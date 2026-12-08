
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class DistinctOperandCountCheckTest {

    private DistinctOperandCountCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new DistinctOperandCountCheck());
        check.beginTree(null);
    }

    private DetailAST createOperand(int type, String text) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        when(ast.getText()).thenReturn(text);
        return ast;
    }

    @Test
    void testNoOperands() {
        assertEquals(0, check.getDistinctOperandCount());
    }

    @Test
    void testSingleOperand() {
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));

        assertEquals(1, check.getDistinctOperandCount());
    }

    @Test
    void testRepeatedOperand() {
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));

        assertEquals(1, check.getDistinctOperandCount());
    }

    @Test
    void testDifferentOperands() {
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "10"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "20"));

        assertEquals(3, check.getDistinctOperandCount());
    }

    @Test
    void testResetCount() {
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));

        check.beginTree(null);

        assertEquals(0, check.getDistinctOperandCount());
    }

    @Test
    void testFinishTree() {
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "10"));
        check.visitToken(createOperand(TokenTypes.NUM_INT, "5"));

        doNothing().when(check)
                .log(1, "distinct.operand.count", 2);

        check.finishTree(null);

        verify(check).log(1, "distinct.operand.count", 2);

        verify(check, never())
                .log(eq(1), eq("operand.count"), anyInt());
    }
}
