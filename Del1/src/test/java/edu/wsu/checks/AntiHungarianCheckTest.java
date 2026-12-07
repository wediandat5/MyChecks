
package edu.wsu.checks;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

class AntiHungarianCheckTest {

	private AntiHungarianCheck check;
	private HungarianNotationMemberDetector detector;

	private static final String CATCH_MSG = "Hungarian notation belongs in the 90's. "
			+ "Don't prefix member variables with 'm'. " + "Use your IDE's shiny colors. Culprit was: ";

	@BeforeEach
	void setUp() {
		check = spy(new AntiHungarianCheck());
		detector = new HungarianNotationMemberDetector();
	}

	private DetailAST createVariable(String name, int parentType, int line) {

		DetailAST ast = mock(DetailAST.class);
		DetailAST identifier = mock(DetailAST.class);
		DetailAST parent = mock(DetailAST.class);

		when(ast.findFirstToken(TokenTypes.IDENT)).thenReturn(identifier);

		when(identifier.getText()).thenReturn(name);

		when(ast.getParent()).thenReturn(parent);

		when(parent.getType()).thenReturn(parentType);

		when(ast.getLineNo()).thenReturn(line);

		return ast;
	}

	@Test
	void testDefaultTokens() {
		assertArrayEquals(new int[] { TokenTypes.VARIABLE_DEF }, check.getDefaultTokens());
	}

	@Test
	void testAcceptableTokens() {
		assertArrayEquals(new int[] { TokenTypes.VARIABLE_DEF }, check.getAcceptableTokens());
	}

	@Test
	void testRequiredTokens() {
		assertArrayEquals(new int[0], check.getRequiredTokens());
	}

	@Test
	void testHungarianFieldVariable() {
		DetailAST ast = createVariable("mAge", TokenTypes.OBJBLOCK, 5);

		doNothing().when(check).log(5, "{0}{1} TH", CATCH_MSG, "mAge");

		check.visitToken(ast);

		verify(check).log(5, "{0}{1} TH", CATCH_MSG, "mAge");
	}

	@Test
	void testNormalFieldVariable() {
		DetailAST ast = createVariable("age", TokenTypes.OBJBLOCK, 6);

		check.visitToken(ast);

		verify(check, never()).log(anyInt(), anyString(), anyString(), anyString());
	}

	@Test
	void testHungarianLocalVariable() {
		DetailAST ast = createVariable("mAge", TokenTypes.SLIST, 7);

		check.visitToken(ast);

		verify(check, never()).log(anyInt(), anyString(), anyString(), anyString());
	}

	@Test
	void testNormalLocalVariable() {
		DetailAST ast = createVariable("age", TokenTypes.SLIST, 8);

		check.visitToken(ast);

		verify(check, never()).log(anyInt(), anyString(), anyString(), anyString());
	}

	@Test
	void testDetectorUppercasePrefix() {
		assertTrue(detector.detectsNotation("mAge"));
		assertTrue(detector.detectsNotation("mVariable"));
		assertTrue(detector.detectsNotation("mStudentID"));
	}

	@Test
	void testDetectorNumericPrefix() {
		assertTrue(detector.detectsNotation("m1"));
		assertTrue(detector.detectsNotation("m2Value"));
	}

	@Test
	void testDetectorNormalNames() {
		assertFalse(detector.detectsNotation("age"));
		assertFalse(detector.detectsNotation("studentID"));
		assertFalse(detector.detectsNotation("variable"));
	}

	@Test
	void testDetectorLowercaseAfterM() {
		assertFalse(detector.detectsNotation("member"));
		assertFalse(detector.detectsNotation("money"));
		assertFalse(detector.detectsNotation("myAge"));
	}

	@Test
	void testDetectorSingleCharacter() {
		assertFalse(detector.detectsNotation("m"));
	}

	@Test
	void testDetectorEmptyString() {
		assertFalse(detector.detectsNotation(""));
	}

	@Test
	void testDetectorUppercaseM() {
		assertFalse(detector.detectsNotation("MAge"));
	}

	@Test
	void testDetectorUnderscore() {
		assertFalse(detector.detectsNotation("m_age"));
	}
}
