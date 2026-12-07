
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class HalsteadCheckTest {

	private HalsteadCheck check;

	@BeforeEach
	void setUp() {
		check = spy(new HalsteadCheck());
		check.beginTree(null);
	}

	private DetailAST createToken(int type, String text) {
		DetailAST ast = mock(DetailAST.class);

		when(ast.getType()).thenReturn(type);
		when(ast.getText()).thenReturn(text);

		return ast;
	}

	@Test
	void testInitialValues() {
		assertEquals(0, check.getHalsteadLength());
		assertEquals(0, check.getHalsteadVocabulary());
		assertEquals(0.0, check.getHalsteadVolume(), 0.001);
	}

	@Test
	void testSingleOperator() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));

		assertEquals(1, check.getHalsteadLength());
		assertEquals(1, check.getHalsteadVocabulary());
		assertEquals(0.0, check.getHalsteadVolume(), 0.001);
	}

	@Test
	void testSingleOperand() {
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

		assertEquals(1, check.getHalsteadLength());
		assertEquals(1, check.getHalsteadVocabulary());
	}

	@Test
	void testHalsteadLength() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));
		check.visitToken(createToken(TokenTypes.MINUS, "-"));

		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "10"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "20"));

		assertEquals(5, check.getHalsteadLength());
	}

	@Test
	void testDistinctVocabulary() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));
		check.visitToken(createToken(TokenTypes.PLUS, "+"));

		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

		assertEquals(4, check.getHalsteadLength());
		assertEquals(2, check.getHalsteadVocabulary());
	}

	@Test
	void testHalsteadVolume() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));
		check.visitToken(createToken(TokenTypes.MINUS, "-"));

		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "10"));

		assertEquals(4, check.getHalsteadLength());
		assertEquals(4, check.getHalsteadVocabulary());
		assertEquals(8.0, check.getHalsteadVolume(), 0.001);
	}

	@Test
	void testUnsupportedToken() {
		check.visitToken(createToken(TokenTypes.CLASS_DEF, "class"));

		assertEquals(0, check.getHalsteadLength());
		assertEquals(0, check.getHalsteadVocabulary());
	}

	@Test
	void testResetValues() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

		check.beginTree(null);

		assertEquals(0, check.getHalsteadLength());
		assertEquals(0, check.getHalsteadVocabulary());
		assertEquals(0.0, check.getHalsteadVolume(), 0.001);
	}

	@Test
	void testTokenConfiguration() {
		assertArrayEquals(check.getDefaultTokens(), check.getAcceptableTokens());

		assertArrayEquals(check.getDefaultTokens(), check.getRequiredTokens());

		assertTrue(check.getDefaultTokens().length > 0);
	}

	@Test
	void testFinishTree() {
		check.visitToken(createToken(TokenTypes.PLUS, "+"));
		check.visitToken(createToken(TokenTypes.NUM_INT, "5"));

		doNothing().when(check).log(1, "halstead.length", 2);

		doNothing().when(check).log(1, "halstead.volume", "2.00");

		check.finishTree(null);

		verify(check).log(1, "halstead.length", 2);
		verify(check).log(1, "halstead.volume", "2.00");
	}
}
