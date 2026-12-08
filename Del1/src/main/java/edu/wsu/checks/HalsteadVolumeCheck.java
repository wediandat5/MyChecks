package edu.wsu.checks;

import java.util.Locale;

import com.puppycrawl.tools.checkstyle.api.DetailAST;

public class HalsteadVolumeCheck extends HalsteadCheck {

	@Override
	public void finishTree(DetailAST rootAST) {
		log(1, "halstead.volume", String.format(Locale.ROOT, "%.2f", getHalsteadVolume()));
	}
}