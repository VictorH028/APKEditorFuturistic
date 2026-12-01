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
sh gradlew guiFatJar
```

El jar se genera en:

```text
build/libs/APKEditor-1.4.9-gui.jar
```

Incluye la app JavaFX y las clases compartidas/del motor. JavaFX 8 lo proporciona
el entorno de ejecución, por lo que debes usar un JDK 8 que incluya JavaFX:

```bash
java -jar build/libs/APKEditor-1.4.9-gui.jar
```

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

La compilación de la GUI usa JavaFX 8 incluido en el JDK seleccionado; no
descarga módulos de JavaFX.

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
