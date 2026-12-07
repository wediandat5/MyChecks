package edu.wsu.checks;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class ExpressionCountCheck extends AbstractCheck {

    private int expressionCount;

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.EXPR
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
        expressionCount = 0;
    }

    @Override
    public void visitToken(DetailAST ast) {
        expressionCount++;
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        log(1, "expression.count", expressionCount);
    }
}
