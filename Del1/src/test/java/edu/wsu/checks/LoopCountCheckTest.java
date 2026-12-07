package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;

import static org.mockito.Mockito.verify;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoopCountCheckTest {

    private LoopCountCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new LoopCountCheck());

        // Intercept logging and verify the count in each counting test.
        doNothing().when(check).log(
                eq(1),
                eq("Loop count: {0} TH"),
                anyInt());
    }

    @Test
    void testGetDefaultTokens() {
        int[] expected = {
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO
        };

        assertArrayEquals(expected, check.getDefaultTokens());
    }

    @Test
    void testGetAcceptableTokens() {
        int[] expected = {
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO
        };

        assertArrayEquals(expected, check.getAcceptableTokens());
    }

    @Test
    void testGetRequiredTokens() {
        int[] expected = {
            TokenTypes.LITERAL_FOR,
            TokenTypes.LITERAL_WHILE,
            TokenTypes.LITERAL_DO
        };

        assertArrayEquals(expected, check.getRequiredTokens());
    }

    @Test
    void testNoLoopsReportsZero() {
        check.beginTree(null);

        check.finishTree(null);

        verify(check).log(1, "Loop count: {0} TH", 0);
    }

    @Test
    void testOneLoopReportsOne() {
        DetailAST loop = mock(DetailAST.class);

        check.beginTree(null);
        check.visitToken(loop);
        check.finishTree(null);

        verify(check).log(1, "Loop count: {0} TH", 1);
    }

    @Test
    void testMultipleLoopsReportsTotal() {
        DetailAST loop = mock(DetailAST.class);

        check.beginTree(null);
        check.visitToken(loop);
        check.visitToken(loop);
        check.visitToken(loop);
        check.finishTree(null);

        verify(check).log(1, "Loop count: {0} TH", 3);
    }

    @Test
    void testBeginTreeResetsPreviousCount() {
        DetailAST loop = mock(DetailAST.class);

        check.beginTree(null);
        check.visitToken(loop);
        check.visitToken(loop);

        // Starting another file must clear the previous count.
        check.beginTree(null);
        check.finishTree(null);

        verify(check).log(1, "Loop count: {0} TH", 0);
    }
}