package edu.wsu.checks;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class HalsteadLengthCheck extends HalsteadCheck {

	@Override
	public void finishTree(DetailAST rootAST) {
		log(1, "halstead.length", getHalsteadLength());
	}
}