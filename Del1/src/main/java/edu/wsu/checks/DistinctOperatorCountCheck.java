package edu.wsu.checks;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class DistinctOperatorCountCheck extends OperatorCountCheck {

	@Override
	public void finishTree(DetailAST rootAST) {
		log(1, "distinct.operator.count", getDistinctOperatorCount());
	}
}