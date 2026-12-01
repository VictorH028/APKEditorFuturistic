package com.reandroid.apkeditor.javafx;

import java.io.IOException;
import java.io.InputStream;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class UniversalJavaFxLauncher {
    private static final String JAVAFX_VERSION = "21.0.13";
    private static final List<String> JAVAFX_MODULES = List.of("base", "graphics", "controls");

    private UniversalJavaFxLauncher() {
    }

    public static void main(String[] args) throws Exception {
        String platform = getPlatform();
        List<Path> moduleJars = findModuleJars();
        Path nativeDirectory = Files.createTempDirectory("apkeditor-javafx-natives-");
        int exitCode;
        try {
            extractNativeLibraries(moduleJars, platform, nativeDirectory);
            exitCode = launchJavaFx(args, moduleJars, nativeDirectory);
        } finally {
            deleteDirectory(nativeDirectory);
        }
        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    private static String getPlatform() {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        String osArch = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
        boolean arm64 = osArch.equals("aarch64") || osArch.equals("arm64");
        if (osName.contains("win")) {
            return "win";
        }
        if (osName.contains("mac") || osName.contains("darwin")) {
            return arm64 ? "mac-aarch64" : "mac";
        }
        if (osName.contains("linux")) {
            return arm64 ? "linux-aarch64" : "linux";
        }
        throw new IllegalStateException("Plataforma JavaFX no compatible: " + osName + " (" + osArch + ")");
    }

    private static List<Path> findModuleJars() throws IOException {
        List<Path> searchPaths = getModulePathArguments();
        if (searchPaths.isEmpty()) {
            searchPaths.addAll(findDefaultModulePaths());
        }

        Map<String, Path> jars = new TreeMap<>();
        for (Path searchPath : searchPaths) {
            if (Files.isDirectory(searchPath)) {
                try (var entries = Files.list(searchPath)) {
                    entries.filter(Files::isRegularFile).forEach(path -> {
                        String name = path.getFileName().toString();
                        for (String module : JAVAFX_MODULES) {
                            if (name.equals("javafx-" + module + "-" + JAVAFX_VERSION + ".jar")) {
                                jars.put(module, path);
                            }
                        }
                    });
                }
            } else if (Files.isRegularFile(searchPath)) {
                String name = searchPath.getFileName().toString();
                for (String module : JAVAFX_MODULES) {
                    if (name.equals("javafx-" + module + "-" + JAVAFX_VERSION + ".jar")) {
                        jars.put(module, searchPath);
                    }
                }
            }
        }

        List<Path> result = new ArrayList<>();
        for (String module : JAVAFX_MODULES) {
            Path jar = jars.get(module);
            if (jar == null) {
                throw new IOException("No se encontró javafx-" + module + "-" + JAVAFX_VERSION
                        + ".jar en la ruta de módulos: " + searchPaths);
            }
            result.add(jar);
        }
        return result;
    }

    private static List<Path> getModulePathArguments() {
        List<Path> paths = new ArrayList<>();
        List<String> arguments = ManagementFactory.getRuntimeMXBean().getInputArguments();
        for (int i = 0; i < arguments.size(); i++) {
            String argument = arguments.get(i);
            if (argument.equals("--module-path") || argument.equals("-p")) {
                if (i + 1 < arguments.size()) {
                    addPaths(paths, arguments.get(++i));
                }
            } else if (argument.startsWith("--module-path=")) {
                addPaths(paths, argument.substring("--module-path=".length()));
            }
        }
        return paths;
    }

    private static void addPaths(List<Path> paths, String value) {
        for (String item : value.split(java.util.regex.Pattern.quote(java.io.File.pathSeparator))) {
            if (!item.isBlank()) {
                paths.add(Path.of(item).toAbsolutePath().normalize());
            }
        }
    }

    private static List<Path> findDefaultModulePaths() throws IOException {
        List<Path> paths = new ArrayList<>();
        Path location;
        try {
            location = Path.of(UniversalJavaFxLauncher.class.getProtectionDomain()
                    .getCodeSource().getLocation().toURI()).toAbsolutePath().normalize();
        } catch (Exception e) {
            throw new IOException("No se pudo determinar la ubicación de la aplicación", e);
        }

        Path parent = Files.isDirectory(location) ? location : location.getParent();
        if (parent != null) {
            paths.add(parent.resolve("javafx"));
            if (parent.getParent() != null) {
                paths.add(parent.getParent().resolve("javafx"));
            }
        }
        Path workingDirectory = Path.of("").toAbsolutePath().normalize();
        paths.add(workingDirectory.resolve("javafx"));
        paths.add(workingDirectory.resolve("build/javafx"));
        paths.add(workingDirectory.resolve("dist/gui/javafx"));
        return paths;
    }

    private static void extractNativeLibraries(List<Path> moduleJars, String platform, Path destination)
            throws IOException {
        String prefix = "META-INF/apkeditor/natives/" + platform + "/";
        int extracted = 0;
        for (Path moduleJar : moduleJars) {
            try (ZipFile zip = new ZipFile(moduleJar.toFile())) {
                Enumeration<? extends ZipEntry> entries = zip.entries();
                while (entries.hasMoreElements()) {
                    ZipEntry entry = entries.nextElement();
                    if (!entry.isDirectory() && entry.getName().startsWith(prefix)) {
                        String fileName = entry.getName().substring(prefix.length());
                        Path nativeFile = destination.resolve(fileName).normalize();
                        if (!nativeFile.startsWith(destination)) {
                            throw new IOException("Ruta nativa JavaFX no válida: " + entry.getName());
                        }
                        try (InputStream input = zip.getInputStream(entry)) {
                            Files.copy(input, nativeFile, StandardCopyOption.REPLACE_EXISTING);
                        }
                        extracted++;
                    }
                }
            }
        }
        if (extracted == 0) {
            throw new IOException("Los módulos JavaFX no contienen nativos para la plataforma " + platform);
        }
    }

    private static int launchJavaFx(String[] args, List<Path> moduleJars, Path nativeDirectory)
            throws IOException, InterruptedException {
        List<String> command = new ArrayList<>();
        command.add(Path.of(System.getProperty("java.home"), "bin",
                isWindows() ? "java.exe" : "java").toString());
        command.addAll(ManagementFactory.getRuntimeMXBean().getInputArguments());

        String existingLibraryPath = System.getProperty("java.library.path", "");
        String nativePath = nativeDirectory + (existingLibraryPath.isBlank()
                ? ""
                : java.io.File.pathSeparator + existingLibraryPath);
        command.add("-Djava.library.path=" + nativePath);
        if (!hasModulePathArgument(command)) {
            command.add("--module-path");
            command.add(moduleJars.stream()
                    .map(path -> path.toAbsolutePath().toString())
                    .collect(java.util.stream.Collectors.joining(java.io.File.pathSeparator)));
        }
        if (!hasAddModulesArgument(command)) {
            command.add("--add-modules");
            command.add("javafx.controls");
        }

        command.add("-cp");
        command.add(System.getProperty("java.class.path"));
        command.add("com.reandroid.apkeditor.javafx.JavaFXApplication");
        command.addAll(List.of(args));

        ProcessBuilder processBuilder = new ProcessBuilder(command).inheritIO();
        if (isWindows()) {
            Map<String, String> environment = processBuilder.environment();
            String path = environment.get("PATH");
            environment.put("PATH", nativeDirectory + (path == null || path.isBlank()
                    ? ""
                    : java.io.File.pathSeparator + path));
        }
        Process process = processBuilder.start();
        try {
            return process.waitFor();
        } catch (InterruptedException e) {
            process.destroy();
            Thread.currentThread().interrupt();
            throw e;
        }
    }

    private static boolean hasModulePathArgument(List<String> arguments) {
        return arguments.stream().anyMatch(argument -> argument.equals("--module-path")
                || argument.equals("-p") || argument.startsWith("--module-path="));
    }

    private static boolean hasAddModulesArgument(List<String> arguments) {
        return arguments.stream().anyMatch(argument -> argument.equals("--add-modules")
                || argument.startsWith("--add-modules="));
    }

    private static boolean isWindows() {
        return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win");
    }

    private static void deleteDirectory(Path directory) throws IOException {
        if (!Files.exists(directory)) {
            return;
        }
        try (var paths = Files.walk(directory)) {
            for (Path path : paths.sorted(java.util.Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(path);
            }
        }
    }
}
