
package edu.wsu.checks;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;

import com.puppycrawl.tools.checkstyle.Checker;
import com.puppycrawl.tools.checkstyle.ConfigurationLoader;
import com.puppycrawl.tools.checkstyle.DefaultLogger;
import com.puppycrawl.tools.checkstyle.PropertiesExpander;
import com.puppycrawl.tools.checkstyle.api.Configuration;
import com.puppycrawl.tools.checkstyle.api.AutomaticBean.OutputStreamOptions;

public class BlackBoxTestEngine {

    public static void main(String[] args) throws Exception {

        Path config = Path.of("config.xml");

        Path testFolder = args.length > 0
                ? Path.of(args[0])
                : Path.of("../Del3/blackbox-tests");

        if (!Files.exists(config)) {
            throw new IllegalArgumentException(
                    "Configuration file not found.");
        }

        if (!Files.isDirectory(testFolder)) {
            throw new IllegalArgumentException(
                    "Black-box test folder not found.");
        }

        List<Path> testFiles;

        try (Stream<Path> paths = Files.walk(testFolder)) {
            testFiles = paths
                    .filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .toList();
        }

        if (testFiles.isEmpty()) {
            throw new IllegalStateException(
                    "No Java test files found.");
        }

        Configuration configuration =
                ConfigurationLoader.loadConfiguration(
                        config.toAbsolutePath().toString(),
                        new PropertiesExpander(System.getProperties()),
                        ConfigurationLoader.IgnoredModulesOptions.EXECUTE);

        Checker checker = new Checker();

        try {
            checker.setModuleClassLoader(
                    BlackBoxTestEngine.class.getClassLoader());

            checker.configure(configuration);

            checker.addListener(new DefaultLogger(
                    System.out, OutputStreamOptions.NONE));

            System.out.println("================================");
            System.out.println("DELIVERABLE 3 BLACK BOX TESTING");
            System.out.println("================================");

            for (Path file : testFiles) {

                System.out.println("\nTesting: " + file);
                System.out.println("--------------------------------");

                checker.process(List.of(file.toFile()));
            }

            System.out.println("\n================================");
            System.out.println("Total Java files tested: "
                    + testFiles.size());
            System.out.println("Testing completed.");
            System.out.println("================================");

        } finally {
            checker.destroy();
        }
    }
}
