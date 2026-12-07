
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class ExpressionCountCheckTest {

	private ExpressionCountCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new ExpressionCountCheck());
		check.beginTree(null);
	}

	@Test
	void testDefaultTokens() {
		assertArrayEquals(new int[] { TokenTypes.EXPR }, check.getDefaultTokens());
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
	void testNoExpressions() {
		doNothing().when(check).log(1, "expression.count", 0);

		check.finishTree(null);

		verify(check).log(1, "expression.count", 0);
	}

	@Test
	void testSingleExpression() {
		DetailAST ast = mock(DetailAST.class);

		doNothing().when(check).log(1, "expression.count", 1);

		check.visitToken(ast);
		check.finishTree(null);

		verify(check).log(1, "expression.count", 1);
	}

	@Test
	void testMultipleExpressions() {
		DetailAST ast = mock(DetailAST.class);

		doNothing().when(check).log(1, "expression.count", 3);

		check.visitToken(ast);
		check.visitToken(ast);
		check.visitToken(ast);

		check.finishTree(null);

		verify(check).log(1, "expression.count", 3);
	}

	@Test
	void testResetExpressionCount() {
		DetailAST ast = mock(DetailAST.class);

		check.visitToken(ast);
		check.visitToken(ast);

		check.beginTree(null);

		doNothing().when(check).log(1, "expression.count", 0);

		check.finishTree(null);

		verify(check).log(1, "expression.count", 0);
	}
}
