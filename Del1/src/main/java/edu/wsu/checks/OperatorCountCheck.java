package edu.wsu.checks;
import java.util.HashSet;
import java.util.Set;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class OperatorCountCheck extends AbstractCheck {

	private int operatorCount;
	private final Set<Integer> distinctOperators = new HashSet<>();

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.PLUS,
            TokenTypes.MINUS,
            TokenTypes.STAR,
            TokenTypes.DIV,
            TokenTypes.MOD,

            TokenTypes.ASSIGN,
            TokenTypes.PLUS_ASSIGN,
            TokenTypes.MINUS_ASSIGN,
            TokenTypes.STAR_ASSIGN,
            TokenTypes.DIV_ASSIGN,
            TokenTypes.MOD_ASSIGN,

            TokenTypes.EQUAL,
            TokenTypes.NOT_EQUAL,
            TokenTypes.LT,
            TokenTypes.LE,
            TokenTypes.GT,
            TokenTypes.GE,

            TokenTypes.LAND,
            TokenTypes.LOR,
            TokenTypes.LNOT,

            TokenTypes.INC,
            TokenTypes.DEC,
            TokenTypes.POST_INC,
            TokenTypes.POST_DEC,

            TokenTypes.BAND,
            TokenTypes.BOR,
            TokenTypes.BXOR,
            TokenTypes.BNOT,

            TokenTypes.SL,
            TokenTypes.SR,
            TokenTypes.BSR,

            TokenTypes.BAND_ASSIGN,
            TokenTypes.BOR_ASSIGN,
            TokenTypes.BXOR_ASSIGN,
            TokenTypes.SL_ASSIGN,
            TokenTypes.SR_ASSIGN,
            TokenTypes.BSR_ASSIGN,

            TokenTypes.UNARY_PLUS,
            TokenTypes.UNARY_MINUS,
            TokenTypes.QUESTION,
            TokenTypes.LITERAL_INSTANCEOF
        };
    }

    @Override
    public int[] getAcceptableTokens() {
        return getDefaultTokens();
    }

    @Override
    public int[] getRequiredTokens() {
        return getDefaultTokens();
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        operatorCount = 0;
        distinctOperators.clear();
    }

    @Override
    public void visitToken(DetailAST ast) {
        if (ast.getType() == TokenTypes.STAR
                && ast.getParent() != null
                && ast.getParent().getType() == TokenTypes.DOT) {
            return;
        }

        operatorCount++;
        distinctOperators.add(ast.getType());
    }

    public int getOperatorCount() {
        return operatorCount;
    }

    public int getDistinctOperatorCount() {
        return distinctOperators.size();
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        log(1, "operator.count", operatorCount);
        log(1, "distinct.operator.count", distinctOperators.size());
    }
    }
