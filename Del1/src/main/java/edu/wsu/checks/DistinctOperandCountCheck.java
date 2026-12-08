package edu.wsu.checks;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class DistinctOperandCountCheck extends OperandCountCheck {

	@Override
	public void finishTree(DetailAST rootAST) {
		log(1, "distinct.operand.count", getDistinctOperandCount());
	}
}