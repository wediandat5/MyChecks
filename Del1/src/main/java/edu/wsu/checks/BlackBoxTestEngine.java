
package edu.wsu.checks;

import java.nio.file.Files;
import java.nio.file.Path;

public class BlackBoxTestEngine {

	public static void main(String[] args) throws Exception {

		Path config = Path.of("config.xml");
		//Path source = Path.of("HelloWorldDel1.java");
		Path source = Path.of("CS422Halstead.java");

		if (!Files.exists(config)) {
			System.out.println("Configuration file not found.");
			return;
		}

		if (!Files.exists(source)) {
			System.out.println("Sample Java file not found.");
			return;
		}

		System.out.println("Starting Black Box Test...");
		System.out.println("Testing: " + source);

		com.puppycrawl.tools.checkstyle.Main
				.main(new String[] { "-c", config.toAbsolutePath().toString(), source.toAbsolutePath().toString() });
	}
}
