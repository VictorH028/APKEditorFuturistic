package com.reandroid.apkeditor.gui.service;

import com.reandroid.apkeditor.gui.model.FileNode;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * Estructura de ejemplo usada cuando no hay un APK cargado. Todos los
 * documentos son reales para el editor y el explorador, no imágenes.
 */
public final class SampleProject {
    private SampleProject() {}

    public static final String MAIN_ACTIVITY_PATH =
            "app-debug.apk/smali/com/example/myapp/MainActivity.smali";
    public static final String MANIFEST_PATH = "app-debug.apk/AndroidManifest.xml";
    public static final String STRINGS_PATH = "app-debug.apk/res/values/strings.xml";

    public static FileNode buildTree() {
        FileNode root = new FileNode("app-debug.apk", FileNode.Type.ARCHIVE);
        root.setSourcePath("app-debug.apk");
        root.setSize(4_812_544L);

        FileNode metaInf = root.add("META-INF", FileNode.Type.FOLDER);
        metaInf.add("MANIFEST.MF", FileNode.Type.FILE)
                .setContent("Manifest-Version: 1.0\nCreated-By: APKEditor\n");
        metaInf.add("CERT.RSA", FileNode.Type.FILE).setBinary(true);

        FileNode res = root.add("res", FileNode.Type.FOLDER);
        FileNode layout = res.add("layout", FileNode.Type.FOLDER);
        layout.add("activity_main.xml", FileNode.Type.XML)
                .setContent(activityLayout());
        FileNode values = res.add("values", FileNode.Type.FOLDER);
        values.add("strings.xml", FileNode.Type.XML).setContent(stringsXml());
        values.add("colors.xml", FileNode.Type.XML).setContent(colorsXml());
        FileNode drawable = res.add("drawable", FileNode.Type.FOLDER);
        drawable.add("ic_launcher.xml", FileNode.Type.XML)
                .setContent("<vector android:height=\"48dp\" android:width=\"48dp\"/>\n");
        res.add("mipmap", FileNode.Type.FOLDER)
                .add("ic_launcher.png", FileNode.Type.IMAGE)
                .setBinary(true);

        FileNode smali = root.add("smali", FileNode.Type.FOLDER);
        FileNode com = smali.add("com", FileNode.Type.FOLDER);
        FileNode example = com.add("example", FileNode.Type.FOLDER);
        FileNode myapp = example.add("myapp", FileNode.Type.FOLDER);
        myapp.add("MainActivity.smali", FileNode.Type.SMALI).setContent(mainActivity());
        myapp.add("Utils.smali", FileNode.Type.SMALI).setContent(utils());
        myapp.add("BuildConfig.smali", FileNode.Type.SMALI).setContent(buildConfig());
        myapp.setSourcePath("app-debug.apk/smali/com/example/myapp");

        FileNode smali2 = root.add("smali_classes2", FileNode.Type.FOLDER);
        FileNode com2 = smali2.add("com", FileNode.Type.FOLDER);
        FileNode example2 = com2.add("example", FileNode.Type.FOLDER);
        FileNode myapp2 = example2.add("myapp", FileNode.Type.FOLDER);
        myapp2.add("NetworkClient.smali", FileNode.Type.SMALI).setContent(networkClient());

        FileNode assets = root.add("assets", FileNode.Type.FOLDER);
        assets.add("config.json", FileNode.Type.FILE)
                .setContent("{\n  \"endpoint\": \"https://api.example.com\",\n  \"debug\": false\n}\n");

        FileNode lib = root.add("lib", FileNode.Type.FOLDER);
        lib.add("armeabi-v7a", FileNode.Type.FOLDER)
                .add("libnative.so", FileNode.Type.LIBRARY).setBinary(true);
        lib.add("x86", FileNode.Type.FOLDER)
                .add("libnative.so", FileNode.Type.LIBRARY).setBinary(true);

        root.add("AndroidManifest.xml", FileNode.Type.MANIFEST).setContent(manifestXml());
        root.add("resources.arsc", FileNode.Type.RESOURCE).setBinary(true);

        root.setSourcePath(null);
        applyPaths(root, "app-debug.apk");
        return root;
    }

    private static void applyPaths(FileNode node, String prefix) {
        for (FileNode child : node.childNodes()) {
            String path = prefix + "/" + child.getName();
            child.setSourcePath(path);
            if (child.isContainer()) {
                applyPaths(child, path);
            }
        }
    }

    public static FileNode find(FileNode root, String path) {
        if (root == null || path == null) {
            return null;
        }
        return findRecursive(root, path);
    }

    private static FileNode findRecursive(FileNode node, String path) {
        if (path.equals(node.getSourcePath())) {
            return node;
        }
        for (FileNode child : node.childNodes()) {
            FileNode result = findRecursive(child, path);
            if (result != null) {
                return result;
            }
        }
        return null;
    }

    public static String mainActivity() {
        return readSample("mainActivity.txt");
    }

    private static String utils() {
        return readSample("utils.txt");
    }

    private static String buildConfig() {
        return readSample("buildConfig.txt");
    }

    private static String networkClient() {
        return readSample("networkClient.txt");
    }

    private static String activityLayout() {
        return readSample("activityLayout.txt");
    }

    private static String stringsXml() {
        return readSample("stringsXml.txt");
    }

    private static String colorsXml() {
        return readSample("colorsXml.txt");
    }

    private static String manifestXml() {
        return readSample("manifestXml.txt");
    }

    private static String readSample(String name) {
        String resource = "/sample-project/" + name;
        try (InputStream input = SampleProject.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new IllegalStateException("Missing demo resource: " + resource);
            }
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            return new String(output.toByteArray(), StandardCharsets.UTF_8);
        } catch (IOException error) {
            throw new IllegalStateException("Unable to read demo resource: " + resource, error);
        }
    }
}
