
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class DistinctOperatorCountCheckTest {

    private DistinctOperatorCountCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new DistinctOperatorCountCheck());
        check.beginTree(null);
    }

    private DetailAST createOperator(int type) {
        DetailAST ast = mock(DetailAST.class);
        when(ast.getType()).thenReturn(type);
        return ast;
    }

    @Test
    void testNoOperators() {
        assertEquals(0, check.getDistinctOperatorCount());
    }

    @Test
    void testSingleOperator() {
        check.visitToken(createOperator(TokenTypes.PLUS));

        assertEquals(1, check.getDistinctOperatorCount());
    }

    @Test
    void testRepeatedOperator() {
        check.visitToken(createOperator(TokenTypes.PLUS));
        check.visitToken(createOperator(TokenTypes.PLUS));
        check.visitToken(createOperator(TokenTypes.PLUS));

        assertEquals(1, check.getDistinctOperatorCount());
    }

    @Test
    void testDifferentOperators() {
        check.visitToken(createOperator(TokenTypes.PLUS));
        check.visitToken(createOperator(TokenTypes.MINUS));
        check.visitToken(createOperator(TokenTypes.DIV));

        assertEquals(3, check.getDistinctOperatorCount());
    }

    @Test
    void testResetCount() {
        check.visitToken(createOperator(TokenTypes.PLUS));

        check.beginTree(null);

        assertEquals(0, check.getDistinctOperatorCount());
    }

    @Test
    void testFinishTree() {
        check.visitToken(createOperator(TokenTypes.PLUS));
        check.visitToken(createOperator(TokenTypes.MINUS));
        check.visitToken(createOperator(TokenTypes.PLUS));

        doNothing().when(check)
                .log(1, "distinct.operator.count", 2);

        check.finishTree(null);

        verify(check).log(1, "distinct.operator.count", 2);

        verify(check, never())
                .log(eq(1), eq("operator.count"), anyInt());
    }
}
