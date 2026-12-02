<p align="center">
  <b>꧁𝔊 𝔄𝔓𝔎𝔈𝔡𝔦𝔱𝔬𝔯𝔉𝔲𝔱𝔲𝔯𝔦𝔰𝔱𝔦𝔠 𝔊꧂ - Interface</b>
</p>

<p align="center">
  <a href="./docs/.language/README.es.md">Español</a> | <a href="./README.md">English</a>
</p>


## Description

APKEditor Futuristic is a native JavaFX interface for the original [APKEditor](https://github.com/REAndroid/APKEditor) engine. The interface reuses the engine and its operations, but no longer ships a Swing UI.

## Final goal

![ui_last](./.img/ui_last.png)

> [!WARNING]
> Work in progress.

## Build

The project targets Java 8. Building the GUI requires a Java 8 JDK distribution
that includes JavaFX 8 (for example, Azul Zulu JDK FX):

```bash
sh gradlew guiFatJar \
  -PjavafxWindowsRuntimeJar=/path/to/windows/jfxrt.jar \
  -PjavafxWindowsNativeDir=/path/to/windows/native \
  -PjavafxLinuxX86RuntimeJar=/path/to/linux-x86/jfxrt.jar \
  -PjavafxLinuxX86NativeDir=/path/to/linux-x86/native \
  -PjavafxWindowsX86RuntimeJar=/path/to/windows-x86/jfxrt.jar \
  -PjavafxWindowsX86NativeDir=/path/to/windows-x86/native \
  -PjavafxLinuxArm64RuntimeJar=/path/to/linux-arm64/jfxrt.jar \
  -PjavafxLinuxArm64NativeDir=/path/to/linux-arm64/native \
  -PjavafxMacX64RuntimeJar=/path/to/macos-x64/jfxrt.jar \
  -PjavafxMacX64NativeDir=/path/to/macos-x64/native \
  -PjavafxMacArm64RuntimeJar=/path/to/macos-arm64/jfxrt.jar \
  -PjavafxMacArm64NativeDir=/path/to/macos-arm64/native
```

The GUI jar and JavaFX 8 runtime files are generated at:

```text
build/libs/APKEditor-1.4.9-gui.jar
build/javafx/jfxrt.jar
build/javafx/native/
build/javafx/licenses/
```

The GUI jar bundles the app, shared/engine classes, and JavaFX 8 runtimes for
Windows x86/x64, Linux x86/x64/ARM64, and macOS x64/ARM64. At launch it selects
the matching runtime, so one jar works with a standard Java 8 JRE on those
platforms. The separately staged `build/javafx/` folder contains the Linux x64
build runtime. GitHub Actions obtains the other runtimes and publishes one
universal GUI jar.

```bash
java -jar build/libs/APKEditor-1.4.9-gui.jar
```

> **Memory note:** Avoid opening or processing large APKs/projects with a
> 32-bit Java 8 JRE. Its heap and address-space limits are much lower, so the
> app may run out of memory even if the computer has more RAM. Use a 64-bit JRE
> for larger work.

For a local universal build, provide JavaFX 8 runtime JARs and native files for
all targets using the Gradle properties shown above. The workflow downloads
these automatically. A graphical display session is required; the JRE itself
is not bundled.

CLI-only fat jar:

```bash
sh gradlew fatJar --offline
```

```text
build/libs/APKEditor-1.4.9-all.jar
```

> Use `sh gradlew` if `./gradlew` fails with `permission denied`.

## Launch the graphical interface

### Development run

```bash
sh gradlew javafxRun
```

### Smoke test

```bash
sh gradlew javafxSmoke
```

The GUI build uses JavaFX from the selected Java 8 JDK, stages its runtime
classes and native libraries in `build/javafx`, and embeds them in the GUI jar.

## Termux (proot)

On Termux, run the Java 8 GUI inside Debian `proot` with a Java 8 JDK that
includes JavaFX 8 installed in the rootfs:

```bash
bash proot-run.sh
bash proot-run.sh --smoke-test
```

`proot-run.sh` uses `~/javaFX/debian-trixie` as the Debian rootfs and expects
the JavaFX JDK at `/opt/zulu8fx` by default. It builds and runs the app inside
that rootfs and starts Xvfb unless `START_XVFB=0`. Override with `JFX_BASE`,
`ROOTFS`, `JAVA_HOME_IN_ROOTFS`, `JAVA_BIN`, `DISPLAY_NUM`, or `SKIP_BUILD=1`.

For an existing VNC/Termux:X11 display:

```bash
START_XVFB=0 DISPLAY_NUM=:0 bash proot-run.sh
```

## Quick start

1. Open the GUI.
2. Click the APK selector or press `Ctrl+O`.
3. Choose an APK/ZIP file.
4. Browse the tree, open files in the editor, and check the logs.
5. Press `F5` or click **Decompile** to generate the project.
6. Use the **Build**, **Merge**, **Refactor**, and **Protect** views to run the engine operations.
7. Switch between Spanish and English from the top bar or **Settings**.

## Status

The only graphical interface is the native JavaFX UI. It includes live theme
switching, Spanish/English language switching, SVG icons, a code editor with
line numbers, live logs, progress, and the same operation catalog as the engine.
Details about routes, themes, shortcuts, and limitations are available in
[dev-ui](./docs/dev-ui.md).
