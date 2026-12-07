
package edu.wsu.checks;

import java.util.stream.IntStream;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class HalsteadCheck extends AbstractCheck {

    private final OperatorCountCheck operatorCheck =
            new OperatorCountCheck();

    private final OperandCountCheck operandCheck =
            new OperandCountCheck();

    @Override
    public int[] getDefaultTokens() {
        return IntStream.concat(
                IntStream.of(operatorCheck.getDefaultTokens()),
                IntStream.of(operandCheck.getDefaultTokens()))
                .distinct()
                .toArray();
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
        operatorCheck.beginTree(rootAST);
        operandCheck.beginTree(rootAST);
    }

    @Override
    public void visitToken(DetailAST ast) {
        int type = ast.getType();

        if (IntStream.of(operatorCheck.getDefaultTokens())
                .anyMatch(token -> token == type)) {
            operatorCheck.visitToken(ast);
        }

        if (IntStream.of(operandCheck.getDefaultTokens())
                .anyMatch(token -> token == type)) {
            operandCheck.visitToken(ast);
        }
    }

    public int getHalsteadLength() {
        return operatorCheck.getOperatorCount()
                + operandCheck.getOperandCount();
    }

    public int getHalsteadVocabulary() {
        return operatorCheck.getDistinctOperatorCount()
                + operandCheck.getDistinctOperandCount();
    }

    public double getHalsteadVolume() {
        int vocabulary = getHalsteadVocabulary();

        if (vocabulary == 0) {
            return 0.0;
        }

        return getHalsteadLength()
                * (Math.log(vocabulary) / Math.log(2));
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        log(1, "halstead.length", getHalsteadLength());

        log(1, "halstead.volume",
                String.format(java.util.Locale.ROOT,
                        "%.2f", getHalsteadVolume()));
    }
}
