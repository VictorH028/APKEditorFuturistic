package com.reandroid.apkeditor.javafx;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Enumeration;
import java.util.Locale;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;

public final class GuiLauncher {
    private static final String RUNTIME_PREFIX = "META-INF/apkeditor/javafx/runtime/";
    private static final String NATIVE_PREFIX = "META-INF/apkeditor/javafx/native/";
    private static final String APPLICATION_CLASS =
            "com.reandroid.apkeditor.javafx.JavaFXApplication";

    private GuiLauncher() {
    }

    public static void main(String[] args) throws Exception {
        File applicationJar = getApplicationJar();
        String platform = getPlatform();
        Path runtimeDirectory = extractPlatformRuntime(applicationJar, platform);
        Path nativeDirectory = runtimeDirectory.resolve("native");
        System.setProperty("java.library.path", nativeDirectory.toString());

        URL[] classPath = {
                runtimeDirectory.resolve("jfxrt.jar").toUri().toURL(),
                applicationJar.toURI().toURL()
        };
        try (URLClassLoader classLoader = new URLClassLoader(classPath, null)) {
            Thread thread = Thread.currentThread();
            ClassLoader originalContextClassLoader = thread.getContextClassLoader();
            thread.setContextClassLoader(classLoader);
            try {
                Class<?> applicationClass = Class.forName(APPLICATION_CLASS, true, classLoader);
                Class<?> javafxApplicationClass =
                        Class.forName("javafx.application.Application", true, classLoader);
                Method launch =
                        javafxApplicationClass.getMethod("launch", Class.class, String[].class);
                try {
                    launch.invoke(null, new Object[]{applicationClass, args});
                } catch (InvocationTargetException exception) {
                    Throwable cause = exception.getCause();
                    if (cause instanceof Exception) {
                        throw (Exception) cause;
                    }
                    if (cause instanceof Error) {
                        throw (Error) cause;
                    }
                    throw exception;
                }
            } finally {
                thread.setContextClassLoader(originalContextClassLoader);
            }
        }
    }

    private static File getApplicationJar() throws Exception {
        URI location = GuiLauncher.class.getProtectionDomain().getCodeSource()
                .getLocation().toURI();
        File applicationJar = Paths.get(location).toFile();
        if (!applicationJar.isFile()) {
            throw new IllegalStateException("The GUI launcher must run from its packaged JAR.");
        }
        return applicationJar;
    }

    private static String getPlatform() throws IOException {
        String operatingSystem = System.getProperty("os.name").toLowerCase(Locale.ROOT);
        String architecture = System.getProperty("os.arch").toLowerCase(Locale.ROOT);
        boolean x64 = "amd64".equals(architecture) || "x86_64".equals(architecture);
        boolean x86 = "x86".equals(architecture) || "i386".equals(architecture)
                || "i486".equals(architecture) || "i586".equals(architecture)
                || "i686".equals(architecture);
        boolean arm64 = "aarch64".equals(architecture) || "arm64".equals(architecture);

        if (operatingSystem.startsWith("windows")) {
            if (x64 || x86) {
                return "windows-" + (x64 ? "x64" : "x86");
            }
            throw new IOException("The bundled JavaFX runtime supports Windows x86 and x64 only: "
                    + architecture);
        }
        if (operatingSystem.startsWith("linux")) {
            if (x64 || x86) {
                return "linux-" + (x64 ? "x64" : "x86");
            }
            if (arm64) {
                return "linux-aarch64";
            }
            throw new IOException("The bundled JavaFX runtime supports Linux x86, x64, and ARM64 "
                    + "only: " + architecture);
        }
        if (operatingSystem.startsWith("mac") || operatingSystem.startsWith("darwin")) {
            if (x64 || arm64) {
                return "macos-" + (x64 ? "x64" : "arm64");
            }
            throw new IOException("The bundled JavaFX runtime supports macOS x64 and ARM64 only: "
                    + architecture);
        }
        throw new IOException("The bundled JavaFX runtime supports Linux, macOS, and Windows only: "
                + operatingSystem);
    }

    private static Path extractPlatformRuntime(File applicationJar, String platform)
            throws IOException {
        Path runtimeDirectory = Files.createTempDirectory("apkeditor-javafx-");
        runtimeDirectory.toFile().deleteOnExit();
        Path nativeDirectory = Files.createDirectory(runtimeDirectory.resolve("native"));
        nativeDirectory.toFile().deleteOnExit();
        Path javafxRuntimeJar = runtimeDirectory.resolve("jfxrt.jar");
        String runtimeEntryName = RUNTIME_PREFIX + platform + "/jfxrt.jar";
        String nativeEntryPrefix = NATIVE_PREFIX + platform + "/";
        boolean runtimeExtracted = false;
        int nativeCount = 0;

        try (JarFile jarFile = new JarFile(applicationJar)) {
            Enumeration<JarEntry> entries = jarFile.entries();
            while (entries.hasMoreElements()) {
                JarEntry entry = entries.nextElement();
                if (entry.isDirectory()) {
                    continue;
                }

                if (entry.getName().equals(runtimeEntryName)) {
                    try (InputStream input = jarFile.getInputStream(entry)) {
                        Files.copy(input, javafxRuntimeJar, StandardCopyOption.REPLACE_EXISTING);
                    }
                    javafxRuntimeJar.toFile().deleteOnExit();
                    runtimeExtracted = true;
                } else if (entry.getName().startsWith(nativeEntryPrefix)) {
                    String fileName = entry.getName().substring(nativeEntryPrefix.length());
                    if (fileName.isEmpty() || fileName.indexOf('/') >= 0
                            || fileName.indexOf('\\') >= 0) {
                        throw new IOException(
                                "Invalid JavaFX native library entry: " + entry.getName());
                    }

                    Path destination = nativeDirectory.resolve(fileName);
                    try (InputStream input = jarFile.getInputStream(entry)) {
                        Files.copy(input, destination, StandardCopyOption.REPLACE_EXISTING);
                    }
                    destination.toFile().deleteOnExit();
                    nativeCount++;
                }
            }
        }

        if (!runtimeExtracted || nativeCount == 0) {
            throw new IOException("The GUI JAR does not include the JavaFX runtime for "
                    + platform + ".");
        }
        return runtimeDirectory;
    }
}
