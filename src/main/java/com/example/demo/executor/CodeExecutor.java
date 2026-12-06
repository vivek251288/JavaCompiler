package com.example.demo.executor;


import com.example.demo.dto.CompileResponse;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class CodeExecutor {

    public CompileResponse execute(String language, String code, String input) {
        long start = System.currentTimeMillis();
        Path directory = null;
        try {

            directory = Files.createTempDirectory("java-compiler-");
            Path inputFile = directory.resolve("input.txt");
            Path outputFile = directory.resolve("output.txt");
            Files.writeString(inputFile, input, StandardCharsets.UTF_8);
            List<String> compileCommand = null;
            List<String> runCommand;

            String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);
            String python = os.contains("win") ? "python" : "python3";

            switch (language.toLowerCase(Locale.ROOT)) {

                case "java":

                    // Detect Java class name dynamically
                    String className = getClassName(code);

                    // Detect package name if available
                    String packageName = getPackageName(code);

                    // Create Java file using detected class name
                    Path javaFile = directory.resolve(className + ".java");
                    Files.writeString(javaFile, code, StandardCharsets.UTF_8  );                                                                          

                    // Compile Java source
                    compileCommand = List.of(
                            "javac",
                            "-encoding",
                            "UTF-8",
                            "-d",
                            directory.toString(),
                            javaFile.toString()
                    );

                    // Build fully qualified class name
                    String fullClassName = packageName.isEmpty()
                            ? className
                            : packageName + "." + className;

                    // Execute dynamically detected class
                    runCommand = List.of(
                            "java",
                            "-cp",
                            directory.toString(),
                            fullClassName
                    );

                    break;

                case "python":

                    Files.writeString(
                            directory.resolve("main.py"),
                            code,
                            StandardCharsets.UTF_8
                    );

                    runCommand = List.of(python, "main.py");

                    break;

                case "cpp":

                    Files.writeString(
                            directory.resolve("main.cpp"),
                            code,
                            StandardCharsets.UTF_8
                    );

                    String executable = os.contains("win")
                            ? "program.exe"
                            : "program";

                    compileCommand = List.of(
                            "g++",
                            "main.cpp",
                            "-o",
                            executable
                    );

                    runCommand = List.of(
                            directory.resolve(executable).toString()
                    );

                    break;

                case "javascript":

                    Files.writeString(
                            directory.resolve("main.js"),
                            code,
                            StandardCharsets.UTF_8
                    );

                    runCommand = List.of("node", "main.js");

                    break;

                default:

                    return result(
                            false,
                            "Unsupported language: " + language,
                            start
                    );
            }

            // Step 1: Compile Java / C++
            if (compileCommand != null) {

                ProcessResult compilation = executeProcess(
                        compileCommand,
                        directory,
                        inputFile,
                        outputFile,
                        15
                );

                if (compilation.timeout()) {
                    return result(false, "Compilation timeout.", start);
                }

                if (compilation.exitCode() != 0) {
                    return result(false, compilation.output(), start);
                }
            }

            // Step 2: Execute program
            ProcessResult execution = executeProcess(
                    runCommand,
                    directory,
                    inputFile,
                    outputFile,
                    5
            );

            if (execution.timeout()) {
                return result(false, "Program execution timeout.", start);
            }

            return result(
                    execution.exitCode() == 0,
                    execution.output(),
                    start
            );

        } catch (IOException e) {

            return result(
                    false,
                    "Compiler/runtime error: " + e.getMessage(),
                    start
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            return result(false, "Execution interrupted.", start);

        } finally {

            if (directory != null) {
                deleteDirectory(directory);
            }
        }
    }

    // Detect public class name
    private String getClassName(String code) {

        Pattern pattern = Pattern.compile(
                "\\bpublic\\s+(?:(?:abstract|final|strictfp)\\s+)*class\\s+(\\w+)"
        );

        Matcher matcher = pattern.matcher(code);

        if (matcher.find()) {
            return matcher.group(1);
        }

        // Fallback: detect package-private class
        Pattern fallbackPattern = Pattern.compile(
                "\\bclass\\s+(\\w+)"
        );

        Matcher fallbackMatcher = fallbackPattern.matcher(code);

        if (fallbackMatcher.find()) {
            return fallbackMatcher.group(1);
        }

        return "Main";
    }

    // Detect package name
    private String getPackageName(String code) {

        Pattern pattern = Pattern.compile(
                "(?m)^\\s*package\\s+([\\w.]+)\\s*;"
        );

        Matcher matcher = pattern.matcher(code);

        if (matcher.find()) {
            return matcher.group(1);
        }

        return "";
    }

    private ProcessResult executeProcess(
            List<String> command,
            Path directory,
            Path inputFile,
            Path outputFile,
            int timeoutSeconds
    ) throws IOException, InterruptedException {

        ProcessBuilder builder = new ProcessBuilder(command);

        builder.directory(directory.toFile());

        builder.redirectInput(inputFile.toFile());

        builder.redirectErrorStream(true);

        builder.redirectOutput(outputFile.toFile());

        Process process = builder.start();

        boolean completed = process.waitFor(
                timeoutSeconds,
                TimeUnit.SECONDS
        );

        if (!completed) {

            process.destroyForcibly();

            process.waitFor();

            return new ProcessResult(
                    -1,
                    "Execution time limit exceeded.",
                    true
            );
        }

        String output = Files.exists(outputFile)
                ? Files.readString(outputFile, StandardCharsets.UTF_8)
                : "";

        return new ProcessResult(
                process.exitValue(),
                output,
                false
        );
    }

    private CompileResponse result(
            boolean success,
            String output,
            long start
    ) {

        return new CompileResponse(
                success,
                output,
                System.currentTimeMillis() - start
        );
    }

    private void deleteDirectory(Path directory) {

        try (var paths = Files.walk(directory)) {

            paths.sorted((a, b) -> b.compareTo(a)).forEach(path -> {

                try {
                    Files.deleteIfExists(path);
                } catch (IOException ignored) {
                }
            });

        } catch (IOException ignored) {
        }
    }

    private record ProcessResult(
            int exitCode,
            String output,
            boolean timeout
    ) {
    }
}
