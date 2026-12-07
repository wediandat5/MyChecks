
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class CommentLineCountCheckTest {

	private CommentLineCountCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new CommentLineCountCheck());
		check.beginTree(null);
	}

	private DetailAST createSingleLineComment(int line) {
		DetailAST ast = mock(DetailAST.class);

		when(ast.getType()).thenReturn(TokenTypes.SINGLE_LINE_COMMENT);

		when(ast.getLineNo()).thenReturn(line);

		return ast;
	}

	private DetailAST createBlockComment(int start, int end) {
		DetailAST ast = mock(DetailAST.class);
		DetailAST endToken = mock(DetailAST.class);

		when(ast.getType()).thenReturn(TokenTypes.BLOCK_COMMENT_BEGIN);

		when(ast.getLineNo()).thenReturn(start);

		when(endToken.getLineNo()).thenReturn(end);

		when(ast.findFirstToken(TokenTypes.BLOCK_COMMENT_END)).thenReturn(endToken);

		return ast;
	}

	private void verifyCount(int expected) {
		doNothing().when(check).log(1, "comment.lines.count", expected);

		check.finishTree(null);

		verify(check).log(1, "comment.lines.count", expected);
	}

	@Test
	void testDefaultTokens() {
		assertArrayEquals(new int[] { TokenTypes.SINGLE_LINE_COMMENT, TokenTypes.BLOCK_COMMENT_BEGIN },
				check.getDefaultTokens());
	}

	@Test
	void testAcceptableTokens() {
		assertArrayEquals(check.getDefaultTokens(), check.getAcceptableTokens());
	}

	@Test
	void testRequiredTokens() {
		assertArrayEquals(check.getDefaultTokens(), check.getRequiredTokens());
	}

	@Test
	void testCommentNodesRequired() {
		assertTrue(check.isCommentNodesRequired());
	}

	@Test
	void testNoComments() {
		verifyCount(0);
	}

	@Test
	void testSingleLineComment() {
		check.visitToken(createSingleLineComment(5));

		verifyCount(1);
	}

	@Test
	void testMultipleSingleLineComments() {
		check.visitToken(createSingleLineComment(2));
		check.visitToken(createSingleLineComment(4));
		check.visitToken(createSingleLineComment(6));

		verifyCount(3);
	}

	@Test
	void testDuplicateCommentLine() {
		check.visitToken(createSingleLineComment(5));
		check.visitToken(createSingleLineComment(5));

		verifyCount(1);
	}

	@Test
	void testSingleLineBlockComment() {
		check.visitToken(createBlockComment(3, 3));

		verifyCount(1);
	}

	@Test
	void testMultilineBlockComment() {
		check.visitToken(createBlockComment(3, 7));

		verifyCount(5);
	}

	@Test
	void testBlockCommentWithoutEndToken() {
		DetailAST ast = mock(DetailAST.class);

		when(ast.getType()).thenReturn(TokenTypes.BLOCK_COMMENT_BEGIN);

		when(ast.getLineNo()).thenReturn(4);

		when(ast.findFirstToken(TokenTypes.BLOCK_COMMENT_END)).thenReturn(null);

		check.visitToken(ast);

		verifyCount(1);
	}

	@Test
	void testOverlappingCommentLines() {
		check.visitToken(createBlockComment(2, 5));
		check.visitToken(createBlockComment(5, 8));

		verifyCount(7);
	}

	@Test
	void testMixedCommentTypes() {
		check.visitToken(createSingleLineComment(1));
		check.visitToken(createBlockComment(3, 5));
		check.visitToken(createSingleLineComment(7));

		verifyCount(5);
	}

	@Test
	void testResetCommentLines() {
		check.visitToken(createSingleLineComment(2));
		check.visitToken(createBlockComment(4, 8));

		check.beginTree(null);

		verifyCount(0);
	}

	@Test
	void testBlockCommentWithReversedLines() {
		check.visitToken(createBlockComment(8, 4));

		verifyCount(0);
	}
}
