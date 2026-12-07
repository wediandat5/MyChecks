
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class OperatorCountCheckTest {

	private OperatorCountCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new OperatorCountCheck());
		check.beginTree(null);
	}

	@Test
	void testInitialCount() {
		assertEquals(0, check.getOperatorCount());
		assertEquals(0, check.getDistinctOperatorCount());
	}

	@Test
	void testSingleOperator() {
		DetailAST ast = mock(DetailAST.class);
		when(ast.getType()).thenReturn(TokenTypes.PLUS);

		check.visitToken(ast);

		assertEquals(1, check.getOperatorCount());
		assertEquals(1, check.getDistinctOperatorCount());
	}

	@Test
	void testRepeatedOperator() {
		DetailAST ast = mock(DetailAST.class);
		when(ast.getType()).thenReturn(TokenTypes.PLUS);

		check.visitToken(ast);
		check.visitToken(ast);
		check.visitToken(ast);

		assertEquals(3, check.getOperatorCount());
		assertEquals(1, check.getDistinctOperatorCount());
	}

	@Test
	void testDifferentOperators() {
		DetailAST plus = mock(DetailAST.class);
		DetailAST minus = mock(DetailAST.class);

		when(plus.getType()).thenReturn(TokenTypes.PLUS);
		when(minus.getType()).thenReturn(TokenTypes.MINUS);

		check.visitToken(plus);
		check.visitToken(minus);

		assertEquals(2, check.getOperatorCount());
		assertEquals(2, check.getDistinctOperatorCount());
	}

	@Test
	void testImportWildcardIgnored() {
		DetailAST star = mock(DetailAST.class);
		DetailAST parent = mock(DetailAST.class);

		when(star.getType()).thenReturn(TokenTypes.STAR);
		when(star.getParent()).thenReturn(parent);
		when(parent.getType()).thenReturn(TokenTypes.DOT);

		check.visitToken(star);

		assertEquals(0, check.getOperatorCount());
		assertEquals(0, check.getDistinctOperatorCount());
	}

	@Test
	void testStarWithNullParent() {
		DetailAST star = mock(DetailAST.class);

		when(star.getType()).thenReturn(TokenTypes.STAR);
		when(star.getParent()).thenReturn(null);

		check.visitToken(star);

		assertEquals(1, check.getOperatorCount());
		assertEquals(1, check.getDistinctOperatorCount());
	}

	@Test
	void testMultiplicationOperator() {
		DetailAST star = mock(DetailAST.class);
		DetailAST parent = mock(DetailAST.class);

		when(star.getType()).thenReturn(TokenTypes.STAR);
		when(star.getParent()).thenReturn(parent);
		when(parent.getType()).thenReturn(TokenTypes.EXPR);

		check.visitToken(star);

		assertEquals(1, check.getOperatorCount());
		assertEquals(1, check.getDistinctOperatorCount());
	}

	@Test
	void testResetCount() {
		DetailAST ast = mock(DetailAST.class);
		when(ast.getType()).thenReturn(TokenTypes.PLUS);

		check.visitToken(ast);
		check.beginTree(null);

		assertEquals(0, check.getOperatorCount());
		assertEquals(0, check.getDistinctOperatorCount());
	}

	@Test
	void testTokenConfiguration() {
		assertArrayEquals(check.getDefaultTokens(), check.getAcceptableTokens());

		assertArrayEquals(check.getDefaultTokens(), check.getRequiredTokens());

		assertTrue(check.getDefaultTokens().length > 0);
	}

	@Test
	void testFinishTree() {
		doNothing().when(check).log(1, "operator.count", 0);

		doNothing().when(check).log(1, "distinct.operator.count", 0);

		check.finishTree(null);

		verify(check).log(1, "operator.count", 0);
		verify(check).log(1, "distinct.operator.count", 0);
	}
}
