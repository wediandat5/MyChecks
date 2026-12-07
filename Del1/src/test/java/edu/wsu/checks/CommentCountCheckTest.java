package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CommentCountCheckTest {

    private CommentCountCheck check;

    @BeforeEach
    void setUp() {
        check = spy(new CommentCountCheck());

        // Intercept logging so the check can run without a TreeWalker.
        // We verify the reported count in the tests below.
        doNothing().when(check).log(
                eq(1),
                eq("Comment count: {0} TH"),
                anyInt());
    }

    @Test
    void testGetDefaultTokens() {
        int[] expected = {
            TokenTypes.SINGLE_LINE_COMMENT,
            TokenTypes.BLOCK_COMMENT_BEGIN
        };

        assertArrayEquals(expected, check.getDefaultTokens());
    }

    @Test
    void testGetAcceptableTokens() {
        int[] expected = {
            TokenTypes.SINGLE_LINE_COMMENT,
            TokenTypes.BLOCK_COMMENT_BEGIN
        };

        assertArrayEquals(expected, check.getAcceptableTokens());
    }

    @Test
    void testGetRequiredTokens() {
        int[] expected = {
            TokenTypes.SINGLE_LINE_COMMENT,
            TokenTypes.BLOCK_COMMENT_BEGIN
        };

        assertArrayEquals(expected, check.getRequiredTokens());
    }

    @Test
    void testCommentNodesAreRequired() {
        assertTrue(check.isCommentNodesRequired());
    }

    @Test
    void testNoCommentsReportsZero() {
        check.beginTree(null);

        check.finishTree(null);

        verify(check).log(1, "Comment count: {0} TH", 0);
    }

    @Test
    void testMixedCommentsReportsTotal() {
        DetailAST singleLine = mock(DetailAST.class);
        when(singleLine.getType())
                .thenReturn(TokenTypes.SINGLE_LINE_COMMENT);

        DetailAST block = mock(DetailAST.class);
        when(block.getType())
                .thenReturn(TokenTypes.BLOCK_COMMENT_BEGIN);

        check.beginTree(null);

        check.visitToken(singleLine);
        check.visitToken(block);
        check.visitToken(singleLine);

        check.finishTree(null);

        verify(check).log(1, "Comment count: {0} TH", 3);
    }

    @Test
    void testBeginTreeResetsPreviousCount() {
        DetailAST comment = mock(DetailAST.class);

        check.beginTree(null);
        check.visitToken(comment);
        check.visitToken(comment);

        // Starting another file must clear the previous count.
        check.beginTree(null);
        check.visitToken(comment);
        check.finishTree(null);

        verify(check).log(1, "Comment count: {0} TH", 1);
    }
}