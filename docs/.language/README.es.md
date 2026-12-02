<p align="center">
  <b>APKEditor Futuristic - Interfaz</b>
</p>

<p align="center">
  <a href="./README.es.md">Español</a> | <a href="../../README.md">English</a>
</p>


## Descripción

APKEditor Futuristic es una interfaz nativa JavaFX para el motor original de
[APKEditor](https://github.com/REAndroid/APKEditor). La interfaz reutiliza el
motor y sus operaciones; ya no incluye una UI Swing.

## Objetivo final

![ui_last](../../.img/ui_last.png)

> [!WARNING]
> Trabajo en progreso.

## Compilación

El proyecto está dirigido a Java 8. Para compilar la interfaz gráfica se
necesita un JDK 8 que incluya JavaFX 8 (por ejemplo, Azul Zulu JDK FX):

```bash
sh gradlew guiFatJar \
  -PjavafxWindowsRuntimeJar=/ruta/a/windows/jfxrt.jar \
  -PjavafxWindowsNativeDir=/ruta/a/windows/native \
  -PjavafxLinuxX86RuntimeJar=/ruta/a/linux-x86/jfxrt.jar \
  -PjavafxLinuxX86NativeDir=/ruta/a/linux-x86/native \
  -PjavafxWindowsX86RuntimeJar=/ruta/a/windows-x86/jfxrt.jar \
  -PjavafxWindowsX86NativeDir=/ruta/a/windows-x86/native \
  -PjavafxLinuxArm64RuntimeJar=/ruta/a/linux-arm64/jfxrt.jar \
  -PjavafxLinuxArm64NativeDir=/ruta/a/linux-arm64/native \
  -PjavafxMacX64RuntimeJar=/ruta/a/macos-x64/jfxrt.jar \
  -PjavafxMacX64NativeDir=/ruta/a/macos-x64/native \
  -PjavafxMacArm64RuntimeJar=/ruta/a/macos-arm64/jfxrt.jar \
  -PjavafxMacArm64NativeDir=/ruta/a/macos-arm64/native
```

El jar de la interfaz y el runtime JavaFX 8 se generan en:

```text
build/libs/APKEditor-1.4.9-gui.jar
build/javafx/jfxrt.jar
build/javafx/native/
build/javafx/licenses/
```

El jar incluye la app, las clases compartidas/del motor y los runtimes JavaFX 8
para Windows x86/x64, Linux x86/x64/ARM64 y macOS x64/ARM64. Al iniciarse,
selecciona el runtime correspondiente, por lo que un único jar funciona con un
JRE Java 8 estándar en esas plataformas. La carpeta `build/javafx/` contiene
el runtime Linux x64 preparado. GitHub Actions descarga los demás runtimes y
publica un único jar autónomo de la GUI.

```bash
java -jar build/libs/APKEditor-1.4.9-gui.jar
```

> **Aviso de memoria:** Evita abrir o procesar APKs/proyectos grandes con un
> JRE Java 8 de 32 bits. Su límite de heap y de espacio de direcciones es mucho
> menor, por lo que la app puede quedarse sin memoria aunque el equipo tenga
> más RAM. Usa un JRE de 64 bits para trabajos grandes.

Para una compilación universal local, proporciona los jars runtime JavaFX 8 y
los nativos para todos los destinos mediante las propiedades Gradle mostradas
arriba. El workflow los descarga automáticamente. Se requiere una sesión de
escritorio con pantalla gráfica; el JRE no se incluye.

Fat jar solo para el CLI:

```bash
sh gradlew fatJar --offline
```

```text
build/libs/APKEditor-1.4.9-all.jar
```

> Usa `sh gradlew` si `./gradlew` falla con `permission denied`.

## Ejecutar la interfaz gráfica

### Ejecución de desarrollo

```bash
sh gradlew javafxRun
```

### Prueba de humo

```bash
sh gradlew javafxSmoke
```

La compilación usa JavaFX 8 del JDK seleccionado, prepara sus clases y
bibliotecas nativas en `build/javafx` y las incluye en el jar de la GUI.

## Termux (proot)

En Termux, ejecuta la GUI Java 8 dentro de Debian `proot` con un JDK 8 que
incluya JavaFX 8 instalado en el rootfs:

```bash
bash proot-run.sh
bash proot-run.sh --smoke-test
```

`proot-run.sh` usa `~/javaFX/debian-trixie` como rootfs de Debian y espera el JDK
JavaFX en `/opt/zulu8fx` por defecto. Compila y ejecuta la app dentro del rootfs
y arranca Xvfb salvo que `START_XVFB=0`. Puedes sobrescribir con `JFX_BASE`,
`ROOTFS`, `JAVA_HOME_IN_ROOTFS`, `JAVA_BIN`, `DISPLAY_NUM` o `SKIP_BUILD=1`.

Para un display VNC/Termux:X11 existente:

```bash
START_XVFB=0 DISPLAY_NUM=:0 bash proot-run.sh
```

## Inicio rápido

1. Abre la interfaz.
2. Pulsa el selector de APK o `Ctrl+O`.
3. Elige un APK/ZIP.
4. Explora el árbol, abre archivos en el editor y revisa el log.
5. Pulsa `F5` o **Descompilar** para generar el proyecto.
6. Usa **Construir**, **Fusionar**, **Refactorizar** y **Proteger** para ejecutar las operaciones del motor.
7. Cambia entre español e inglés desde la barra superior o **Configuración**.

## Estado

La única interfaz gráfica es la UI nativa JavaFX. Incluye cambio de tema en
caliente, idioma español/inglés, iconos SVG, editor con números de línea, log en
vivo, progreso y el mismo catálogo de operaciones del motor. El detalle de
rutas, temas, atajos y limitaciones está en
[dev-ui](./dev-ui.es.md).
