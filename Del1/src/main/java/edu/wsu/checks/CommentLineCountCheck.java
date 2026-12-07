
package edu.wsu.checks;

import java.util.HashSet;
import java.util.Set;

import com.puppycrawl.tools.checkstyle.api.AbstractCheck;
import com.puppycrawl.tools.checkstyle.api.DetailAST;
import com.puppycrawl.tools.checkstyle.api.TokenTypes;

public class CommentLineCountCheck extends AbstractCheck {

    private final Set<Integer> commentLines = new HashSet<>();

    @Override
    public int[] getDefaultTokens() {
        return new int[] {
            TokenTypes.SINGLE_LINE_COMMENT,
            TokenTypes.BLOCK_COMMENT_BEGIN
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
    public boolean isCommentNodesRequired() {
        return true;
    }

    @Override
    public void beginTree(DetailAST rootAST) {
        commentLines.clear();
    }

    @Override
    public void visitToken(DetailAST ast) {

        int startLine = ast.getLineNo();

        if (ast.getType() == TokenTypes.SINGLE_LINE_COMMENT) {
            commentLines.add(startLine);
        } else {
            DetailAST end = ast.findFirstToken(
                TokenTypes.BLOCK_COMMENT_END);

            int endLine = end == null
                ? startLine : end.getLineNo();

            for (int line = startLine; line <= endLine; line++) {
                commentLines.add(line);
            }
        }
    }

    @Override
    public void finishTree(DetailAST rootAST) {
        log(1, "comment.lines.count", commentLines.size());
    }
}
