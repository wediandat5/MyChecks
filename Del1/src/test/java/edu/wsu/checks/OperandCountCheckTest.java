
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class OperandCountCheckTest {

	private OperandCountCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new OperandCountCheck());
		check.beginTree(null);
	}

	private DetailAST createToken(int type, String text) {
		DetailAST ast = mock(DetailAST.class);

		when(ast.getType()).thenReturn(type);
		when(ast.getText()).thenReturn(text);

		return ast;
	}

	@Test
	void testInitialCount() {
		assertEquals(0, check.getOperandCount());
		assertEquals(0, check.getDistinctOperandCount());
	}

	@Test
	void testNumericOperand() {
		DetailAST ast = createToken(TokenTypes.NUM_INT, "5");

		check.visitToken(ast);

		assertEquals(1, check.getOperandCount());
		assertEquals(1, check.getDistinctOperandCount());
	}

	@Test
	void testRepeatedOperand() {
		DetailAST ast = createToken(TokenTypes.NUM_INT, "5");

		check.visitToken(ast);
		check.visitToken(ast);
		check.visitToken(ast);

		assertEquals(3, check.getOperandCount());
		assertEquals(1, check.getDistinctOperandCount());
	}

	@Test
	void testDifferentOperands() {
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "10"));

		assertEquals(2, check.getOperandCount());
		assertEquals(2, check.getDistinctOperandCount());
	}

	@Test
	void testLiteralOperands() {
		check.visitToken(createToken(TokenTypes.STRING_LITERAL, "\"Hello\""));

		check.visitToken(createToken(TokenTypes.CHAR_LITERAL, "'A'"));

		check.visitToken(createToken(TokenTypes.LITERAL_TRUE, "true"));

		check.visitToken(createToken(TokenTypes.LITERAL_FALSE, "false"));

		check.visitToken(createToken(TokenTypes.LITERAL_NULL, "null"));

		assertEquals(5, check.getOperandCount());
		assertEquals(5, check.getDistinctOperandCount());
	}

	@Test
	void testIdentifierWithNullParent() {
		DetailAST ast = createToken(TokenTypes.IDENT, "x");

		when(ast.getParent()).thenReturn(null);

		check.visitToken(ast);

		assertEquals(0, check.getOperandCount());
	}

	@Test
	void testValidIdentifier() {
		DetailAST ast = createToken(TokenTypes.IDENT, "x");
		DetailAST parent = mock(DetailAST.class);

		when(parent.getType()).thenReturn(TokenTypes.VARIABLE_DEF);
		when(ast.getParent()).thenReturn(parent);

		check.visitToken(ast);

		assertEquals(1, check.getOperandCount());
		assertEquals(1, check.getDistinctOperandCount());
	}

	@Test
	void testExcludedParentTypes() {
		int[] excludedTypes = { TokenTypes.CLASS_DEF, TokenTypes.INTERFACE_DEF, TokenTypes.ENUM_DEF,
				TokenTypes.METHOD_DEF, TokenTypes.CTOR_DEF, TokenTypes.PACKAGE_DEF, TokenTypes.IMPORT,
				TokenTypes.STATIC_IMPORT, TokenTypes.TYPE };

		for (int type : excludedTypes) {
			DetailAST ast = createToken(TokenTypes.IDENT, "name");
			DetailAST parent = mock(DetailAST.class);

			when(parent.getType()).thenReturn(type);
			when(ast.getParent()).thenReturn(parent);

			check.visitToken(ast);
		}

		assertEquals(0, check.getOperandCount());
		assertEquals(0, check.getDistinctOperandCount());
	}

	@Test
	void testExcludedAncestorTypes() {
		int[] excludedTypes = { TokenTypes.IMPORT, TokenTypes.STATIC_IMPORT, TokenTypes.PACKAGE_DEF, TokenTypes.TYPE };

		for (int type : excludedTypes) {
			DetailAST ast = createToken(TokenTypes.IDENT, "name");
			DetailAST parent = mock(DetailAST.class);
			DetailAST ancestor = mock(DetailAST.class);

			when(ast.getParent()).thenReturn(parent);
			when(parent.getType()).thenReturn(TokenTypes.DOT);
			when(parent.getParent()).thenReturn(ancestor);
			when(ancestor.getType()).thenReturn(type);

			check.visitToken(ast);
		}

		assertEquals(0, check.getOperandCount());
		assertEquals(0, check.getDistinctOperandCount());
	}

	@Test
	void testResetCount() {
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

		check.beginTree(null);

		assertEquals(0, check.getOperandCount());
		assertEquals(0, check.getDistinctOperandCount());
	}

	@Test
	void testTokenConfiguration() {
		assertArrayEquals(check.getDefaultTokens(), check.getAcceptableTokens());

		assertArrayEquals(check.getDefaultTokens(), check.getRequiredTokens());

		assertEquals(10, check.getDefaultTokens().length);
	}

	@Test
	void testFinishTree() {
		doNothing().when(check).log(1, "operand.count", 0);

		doNothing().when(check).log(1, "distinct.operand.count", 0);

		check.finishTree(null);

		verify(check).log(1, "operand.count", 0);
		verify(check).log(1, "distinct.operand.count", 0);
	}
}
