package edu.wsu.checks;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class OperandCountCheck extends AbstractCheck {

    private int operandCount;

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.IDENT,
            TokenTypes.NUM_INT,
            TokenTypes.NUM_LONG,
            TokenTypes.NUM_FLOAT,
            TokenTypes.NUM_DOUBLE,
            TokenTypes.STRING_LITERAL,
            TokenTypes.CHAR_LITERAL,
            TokenTypes.LITERAL_TRUE,
            TokenTypes.LITERAL_FALSE,
            TokenTypes.LITERAL_NULL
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
        operandCount = 0;
    }

    @Override
    public void visitToken(DetailAST ast) {

        if (ast.getType() == TokenTypes.IDENT) {
            DetailAST parent = ast.getParent();

            if (parent == null) {
                return;
            }

            switch (parent.getType()) {
                case TokenTypes.CLASS_DEF:
                case TokenTypes.INTERFACE_DEF:
                case TokenTypes.ENUM_DEF:
                case TokenTypes.METHOD_DEF:
                case TokenTypes.CTOR_DEF:
                case TokenTypes.PACKAGE_DEF:
                case TokenTypes.IMPORT:
                case TokenTypes.STATIC_IMPORT:
                case TokenTypes.TYPE:
                    return;

                default:
                    break;
            }

            for (DetailAST ancestor = parent;
                    ancestor != null;
                    ancestor = ancestor.getParent()) {

                int type = ancestor.getType();

                if (type == TokenTypes.IMPORT
                        || type == TokenTypes.STATIC_IMPORT
                        || type == TokenTypes.PACKAGE_DEF
                        || type == TokenTypes.TYPE) {
                    return;
                }
            }
        }

        operandCount++;
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        log(1, "operand.count", operandCount);
    }
}
