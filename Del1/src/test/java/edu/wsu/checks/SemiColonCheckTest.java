
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class SemiColonCheckTest {

	private SemiColonCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new SemiColonCheck());
		check.beginTree(null);
	}

	private DetailAST createSemicolon() {
		DetailAST ast = mock(DetailAST.class);

		when(ast.getType()).thenReturn(TokenTypes.SEMI);

		return ast;
	}

	private void verifyCount(int expected) {
		doNothing().when(check).log(1, "semicolon.count", expected);

		check.finishTree(null);

		verify(check).log(1, "semicolon.count", expected);
	}

	@Test
	void testDefaultTokens() {
		assertArrayEquals(new int[] { TokenTypes.SEMI }, check.getDefaultTokens());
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
	void testNoSemicolons() {
		verifyCount(0);
	}

	@Test
	void testSingleSemicolon() {
		check.visitToken(createSemicolon());

		verifyCount(1);
	}

	@Test
	void testMultipleSemicolons() {
		check.visitToken(createSemicolon());
		check.visitToken(createSemicolon());
		check.visitToken(createSemicolon());

		verifyCount(3);
	}

	@Test
	void testResetCount() {
		check.visitToken(createSemicolon());
		check.visitToken(createSemicolon());

		check.beginTree(null);

		verifyCount(0);
	}
}
