package com.reandroid.apkeditor.javafx.view;

import com.reandroid.apkeditor.core.LegacyOptionsOperation;
import com.reandroid.apkeditor.core.Operation;
import com.reandroid.apkeditor.compile.BuildOptions;
import com.reandroid.apkeditor.gui.i18n.I18n;
import com.reandroid.apkeditor.gui.model.AppState;
import com.reandroid.apkeditor.gui.service.LogService;
import com.reandroid.apkeditor.gui.service.OperationService;
import com.reandroid.apkeditor.merge.MergerOptions;
import com.reandroid.apkeditor.protect.ProtectorOptions;
import com.reandroid.apkeditor.refactor.RefactorOptions;
import com.reandroid.apkeditor.javafx.Card;
import com.reandroid.apkeditor.javafx.Fx;
import com.reandroid.apkeditor.javafx.LogFxPanel;
import com.reandroid.apkeditor.javafx.ProgressPane;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Vista genérica para las operaciones del motor (build, merge, refactor,
 * protect). El formulario y la ejecución pasan por OperationService.
 */
public final class OperationFxView extends VBox {
    private final String operationId;
    private final Operation operation;
    private final AppState state;
    private final OperationService operations;
    private final LogService logs;

    private final TextField inputField = new TextField();
    private final TextField outputField = new TextField();
    private final TextField mergeResourceDirField = new TextField();
    private final ComboBox<String> mergeExtractNativeLibs = new ComboBox<>();
    private final CheckBox mergeCleanMeta = new CheckBox();
    private final CheckBox mergeForce = new CheckBox();
    private final CheckBox mergeValidateModules = new CheckBox();
    private final CheckBox mergeValidateResDir = new CheckBox();
    private final ComboBox<String> buildTypeSelector = new ComboBox<>();
    private final TextField buildResourceDirField = new TextField();
    private final ComboBox<String> buildExtractNativeLibs = new ComboBox<>();
    private final ComboBox<String> buildDexLibrary = new ComboBox<>();
    private final TextField buildFrameworkVersionField = new TextField();
    private final TextField buildFrameworksField = new TextField();
    private final TextField buildSignaturesField = new TextField();
    private final CheckBox buildDexProfile = new CheckBox();
    private final CheckBox buildForce = new CheckBox();
    private final CheckBox buildNoCache = new CheckBox();
    private final CheckBox buildValidateResDir = new CheckBox();
    private final List<File> buildFrameworkFiles = new ArrayList<>();
    private final TextField protectKeepTypesField = new TextField();
    private final ComboBox<Integer> protectDexLevel = new ComboBox<>();
    private final TextField protectDirectoryDictionaryField = new TextField();
    private final TextField protectFileDictionaryField = new TextField();
    private final CheckBox protectSkipManifest = new CheckBox();
    private final CheckBox protectConfuseZip = new CheckBox();
    private final CheckBox protectForce = new CheckBox();
    private final TextField refactorPublicXmlField = new TextField();
    private final CheckBox refactorFixTypes = new CheckBox();
    private final CheckBox refactorCleanMeta = new CheckBox();
    private final CheckBox refactorForce = new CheckBox();
    private final Button runButton = Fx.labelButton(I18n.t("op.run"), "primary-button");
    private final ProgressPane progress = new ProgressPane(new String[]{
            I18n.t("op.stepPreparing"), I18n.t("op.stepRunning"), I18n.t("op.stepFinishing")});
    private final LogFxPanel logPanel;

    private final boolean inputDirectory;
    private boolean running;
    private Timeline activity;
    private final int[] simulated = {5};
    private Label buildInputLabel;
    private Button buildInputBrowse;
    private VBox buildSignaturesBlock;

    public OperationFxView(String operationId, Operation operation, AppState state,
                           OperationService operations, LogService logs) {
        this.operationId = operationId;
        this.operation = operation;
        this.state = state;
        this.operations = operations;
        this.logs = logs;
        this.inputDirectory = "build".equals(operationId);
        this.logPanel = new LogFxPanel(logs);

        setSpacing(14);
        setPadding(new Insets(18));
        getStyleClass().add("view");

        getChildren().addAll(createHeader(), createBody(), progress);
        VBox.setVgrow(getChildren().get(1), Priority.ALWAYS);
        prefill();
    }

    private HBox createHeader() {
        Label title = Fx.label(titleFor(operationId), "title");
        Label subtitle = Fx.label(descriptionFor(operationId), "small", "muted");
        VBox titles = new VBox(3, title, subtitle);
        HBox header = new HBox(12, titles, Fx.hspacer());
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private SplitPane createBody() {
        SplitPane split = new SplitPane(createForm(), logPanel);
        split.setOrientation(Orientation.HORIZONTAL);
        split.setDividerPositions("build".equals(operationId) ? 0.45 : 0.40);
        SplitPane.setResizableWithParent(logPanel, Boolean.TRUE);
        VBox.setVgrow(split, Priority.ALWAYS);
        return split;
    }

    private Card createForm() {
        String subtitle;
        if ("merge".equals(operationId)) {
            subtitle = I18n.t("op.merge.formSubtitle");
        } else if ("build".equals(operationId)) {
            subtitle = I18n.t("op.build.formSubtitle");
        } else if ("refactor".equals(operationId)) {
            subtitle = I18n.t("op.refactor.formSubtitle");
        } else if ("protect".equals(operationId)) {
            subtitle = I18n.t("op.protect.formSubtitle");
        } else {
            subtitle = I18n.t("op.formSubtitle", operationId);
        }
        Card form = new Card(I18n.t("op.formTitle"), subtitle);
        VBox body = form.getBody();

        if ("merge".equals(operationId)) {
            body.getChildren().addAll(
                    mergeInputBlock(),
                    mergeOutputBlock(),
                    mergeHint(),
                    mergeOptions());
        } else if ("build".equals(operationId)) {
            body.getChildren().addAll(
                    buildInputBlock(),
                    buildOutputBlock(),
                    buildHint(),
                    buildOptions());
        } else if ("refactor".equals(operationId)) {
            body.getChildren().addAll(
                    refactorInputBlock(),
                    refactorOutputBlock(),
                    refactorHint(),
                    refactorOptions());
        } else if ("protect".equals(operationId)) {
            body.getChildren().addAll(
                    protectInputBlock(),
                    protectOutputBlock(),
                    protectHint(),
                    protectOptions());
        } else {
            body.getChildren().addAll(
                    fieldBlock(inputDirectory
                            ? I18n.t("op.inputDirectory") : I18n.t("op.inputApk"),
                            inputField, inputDirectory),
                    fieldBlock(I18n.t("op.output"), outputField, false),
                    operationHint());
        }

        runButton.setOnAction(event -> run());
        Button reset = Fx.labelButton(I18n.t("op.reset"), "ghost-button");
        reset.setOnAction(event -> {
            prefill();
            if ("merge".equals(operationId)) {
                resetMergeOptions();
            } else if ("build".equals(operationId)) {
                resetBuildOptions();
            } else if ("refactor".equals(operationId)) {
                resetRefactorOptions();
            } else if ("protect".equals(operationId)) {
                resetProtectOptions();
            }
        });
        HBox actions = new HBox(8, runButton, reset);
        actions.setAlignment(Pos.CENTER_LEFT);
        body.getChildren().addAll(actions, Fx.vspacer());
        return form;
    }

    private VBox refactorInputBlock() {
        Label label = Fx.label(I18n.t("op.inputApk"), "small", "muted");
        inputField.getStyleClass().add("field");
        inputField.setPromptText(I18n.t("op.tooltipFile"));
        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setOnAction(event -> browseRefactorInput());
        HBox line = new HBox(7, inputField, browse);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private VBox refactorOutputBlock() {
        Label label = Fx.label(I18n.t("op.output"), "small", "muted");
        outputField.getStyleClass().add("field");
        outputField.setPromptText(I18n.t("op.refactor.outputPrompt"));
        Button browse = Fx.labelButton(I18n.t("op.merge.saveAs"), "ghost-button");
        browse.setOnAction(event -> browseApkOutput());
        HBox line = new HBox(7, outputField, browse);
        HBox.setHgrow(outputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private Label refactorHint() {
        Label hint = Fx.label(I18n.t("op.refactor.hint"), "small", "muted");
        hint.setWrapText(true);
        return hint;
    }

    private VBox refactorOptions() {
        Label title = Fx.label(I18n.t("op.refactor.options"), "small", "text");
        Label publicXmlLabel = Fx.label(
                I18n.t("op.refactor.publicXml"), "small", "muted");
        refactorPublicXmlField.getStyleClass().add("field");
        refactorPublicXmlField.setPromptText(I18n.t("op.refactor.publicXmlPrompt"));
        refactorPublicXmlField.setTooltip(new Tooltip("-public-xml"));
        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setOnAction(event -> browsePublicXml());
        HBox publicXmlLine = new HBox(7, refactorPublicXmlField, browse);
        HBox.setHgrow(refactorPublicXmlField, Priority.ALWAYS);

        configureOptionCheck(refactorFixTypes, "op.refactor.fixTypes");
        configureOptionCheck(refactorCleanMeta, "op.refactor.cleanMeta");
        configureOptionCheck(refactorForce, "op.refactor.force");
        VBox flags = new VBox(5, refactorFixTypes, refactorCleanMeta, refactorForce);
        return new VBox(6, title, publicXmlLabel, publicXmlLine, flags);
    }

    private void browseRefactorInput() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.merge.apkFilter"), "*.apk"));
        File selected = chooser.showOpenDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            inputField.setText(selected.getAbsolutePath());
        }
    }

    private void browsePublicXml() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.refactor.publicXmlFilter"), "*.xml"));
        File selected = chooser.showOpenDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            refactorPublicXmlField.setText(selected.getAbsolutePath());
        }
    }

    private void resetRefactorOptions() {
        refactorPublicXmlField.clear();
        refactorFixTypes.setSelected(false);
        refactorCleanMeta.setSelected(false);
        refactorForce.setSelected(false);
    }

    private VBox protectInputBlock() {
        Label label = Fx.label(I18n.t("op.inputApk"), "small", "muted");
        inputField.getStyleClass().add("field");
        inputField.setPromptText(I18n.t("op.tooltipFile"));
        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setOnAction(event -> browseProtectInput());
        HBox line = new HBox(7, inputField, browse);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private VBox protectOutputBlock() {
        Label label = Fx.label(I18n.t("op.output"), "small", "muted");
        outputField.getStyleClass().add("field");
        outputField.setPromptText(I18n.t("op.protect.outputPrompt"));
        Button browse = Fx.labelButton(I18n.t("op.merge.saveAs"), "ghost-button");
        browse.setOnAction(event -> browseApkOutput());
        HBox line = new HBox(7, outputField, browse);
        HBox.setHgrow(outputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private Label protectHint() {
        Label hint = Fx.label(I18n.t("op.protect.hint"), "small", "muted");
        hint.setWrapText(true);
        return hint;
    }

    private VBox protectOptions() {
        Label title = Fx.label(I18n.t("op.protect.options"), "small", "text");
        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(7);
        ColumnConstraints first = new ColumnConstraints();
        first.setPercentWidth(50);
        first.setHgrow(Priority.ALWAYS);
        ColumnConstraints second = new ColumnConstraints();
        second.setPercentWidth(50);
        second.setHgrow(Priority.ALWAYS);
        fields.getColumnConstraints().addAll(first, second);

        protectKeepTypesField.getStyleClass().add("field");
        protectKeepTypesField.setPromptText(I18n.t("op.protect.keepTypesPrompt"));
        protectKeepTypesField.setTooltip(new Tooltip("-keep-type"));
        fields.add(labeledControl(I18n.t("op.protect.keepTypes"),
                protectKeepTypesField), 0, 0, 2, 1);

        protectDexLevel.getItems().setAll(0, 1, 2, 3, 4);
        protectDexLevel.setValue(0);
        protectDexLevel.setButtonCell(protectDexLevelCell());
        protectDexLevel.setCellFactory(list -> protectDexLevelCell());
        protectDexLevel.getStyleClass().add("operation-choice");
        protectDexLevel.setMaxWidth(Double.MAX_VALUE);
        protectDexLevel.setTooltip(new Tooltip("-dex-level"));
        fields.add(labeledControl(
                I18n.t("op.protect.dexLevel"), protectDexLevel), 0, 1);

        fields.add(dictionaryBlock(
                "op.protect.directoryDictionary",
                "op.protect.dictionaryPrompt",
                "-dic-dir-names",
                protectDirectoryDictionaryField), 1, 1);
        fields.add(dictionaryBlock(
                "op.protect.fileDictionary",
                "op.protect.dictionaryPrompt",
                "-dic-file-names",
                protectFileDictionaryField), 0, 2, 2, 1);

        configureOptionCheck(protectSkipManifest, "op.protect.skipManifest");
        configureOptionCheck(protectConfuseZip, "op.protect.confuseZip");
        configureOptionCheck(protectForce, "op.protect.force");

        GridPane flags = new GridPane();
        flags.setHgap(10);
        flags.setVgap(5);
        flags.add(protectSkipManifest, 0, 0);
        flags.add(protectConfuseZip, 1, 0);
        flags.add(protectForce, 0, 1);

        Label zipWarning = Fx.label(I18n.t("op.protect.zipWarning"), "tiny", "text-warning");
        zipWarning.setWrapText(true);
        zipWarning.visibleProperty().bind(protectConfuseZip.selectedProperty());
        zipWarning.managedProperty().bind(protectConfuseZip.selectedProperty());
        return new VBox(6, title, fields, flags, zipWarning);
    }

    private ListCell<Integer> protectDexLevelCell() {
        return new ListCell<Integer>() {
            @Override
            protected void updateItem(Integer value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setText(null);
                    return;
                }
                String key;
                if (value == 0) {
                    key = "op.protect.dexOff";
                } else if (value == 1) {
                    key = "op.protect.dexBasic";
                } else if (value == 2) {
                    key = "op.protect.dexNormal";
                } else if (value == 3) {
                    key = "op.protect.dexHigh";
                } else if (value == 4) {
                    key = "op.protect.dexMax";
                } else {
                    key = Integer.toString(value);
                }
                setText(I18n.t(key));
            }
        };
    }

    private VBox dictionaryBlock(String labelKey, String promptKey, String option,
                                 TextField field) {
        Label label = Fx.label(I18n.t(labelKey), "small", "muted");
        field.getStyleClass().add("field");
        field.setPromptText(I18n.t(promptKey));
        field.setTooltip(new Tooltip(option));
        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setOnAction(event -> browseDictionary(field));
        HBox line = new HBox(6, field, browse);
        HBox.setHgrow(field, Priority.ALWAYS);
        return new VBox(4, label, line);
    }

    private void browseProtectInput() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.merge.apkFilter"), "*.apk"));
        File selected = chooser.showOpenDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            inputField.setText(selected.getAbsolutePath());
        }
    }

    private void browseDictionary(TextField field) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.protect.dictionaryFilter"), "*.txt"));
        File selected = chooser.showOpenDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            field.setText(selected.getAbsolutePath());
        }
    }

    private void resetProtectOptions() {
        protectKeepTypesField.clear();
        protectDexLevel.setValue(0);
        protectDirectoryDictionaryField.clear();
        protectFileDictionaryField.clear();
        protectSkipManifest.setSelected(false);
        protectConfuseZip.setSelected(false);
        protectForce.setSelected(false);
    }

    private VBox buildInputBlock() {
        buildInputLabel = Fx.label(I18n.t("op.inputDirectory"), "small", "muted");
        inputField.getStyleClass().add("field");
        inputField.setPromptText(I18n.t("op.tooltipDirectory"));
        buildInputBrowse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        buildInputBrowse.setOnAction(event -> browseBuildInput());

        HBox line = new HBox(7, inputField, buildInputBrowse);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        return new VBox(5, buildInputLabel, line);
    }

    private VBox buildOutputBlock() {
        Label label = Fx.label(I18n.t("op.output"), "small", "muted");
        outputField.getStyleClass().add("field");
        outputField.setPromptText(I18n.t("op.build.outputPrompt"));

        Button browse = Fx.labelButton(I18n.t("op.merge.saveAs"), "ghost-button");
        browse.setOnAction(event -> browseApkOutput());
        HBox line = new HBox(7, outputField, browse);
        HBox.setHgrow(outputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private Label buildHint() {
        Label hint = Fx.label(I18n.t("op.build.hint"), "small", "muted");
        hint.setWrapText(true);
        return hint;
    }

    private VBox buildOptions() {
        Label title = Fx.label(I18n.t("op.build.options"), "small", "text");
        GridPane fields = new GridPane();
        fields.setHgap(10);
        fields.setVgap(7);
        ColumnConstraints first = new ColumnConstraints();
        first.setPercentWidth(50);
        first.setHgrow(Priority.ALWAYS);
        ColumnConstraints second = new ColumnConstraints();
        second.setPercentWidth(50);
        second.setHgrow(Priority.ALWAYS);
        fields.getColumnConstraints().addAll(first, second);

        buildTypeSelector.getItems().setAll("auto", "xml", "json", "raw", "sig");
        buildTypeSelector.setButtonCell(buildTypeCell());
        buildTypeSelector.setCellFactory(list -> buildTypeCell());
        buildTypeSelector.setValue("auto");
        buildTypeSelector.getStyleClass().add("operation-choice");
        buildTypeSelector.setMaxWidth(Double.MAX_VALUE);
        buildTypeSelector.setTooltip(new Tooltip("-t"));
        buildTypeSelector.valueProperty().addListener(
                (observable, oldValue, newValue) -> updateBuildInputMode());
        fields.add(labeledControl(I18n.t("op.build.type"), buildTypeSelector), 0, 0);

        buildResourceDirField.getStyleClass().add("field");
        buildResourceDirField.setPromptText(I18n.t("op.build.resourceDirPrompt"));
        buildResourceDirField.setTooltip(new Tooltip("-res-dir"));
        fields.add(labeledControl(I18n.t("op.build.resourceDir"), buildResourceDirField), 1, 0);

        buildExtractNativeLibs.getItems().setAll("manifest", "none", "false", "true");
        buildExtractNativeLibs.setValue("manifest");
        buildExtractNativeLibs.getStyleClass().add("operation-choice");
        buildExtractNativeLibs.setMaxWidth(Double.MAX_VALUE);
        buildExtractNativeLibs.setTooltip(new Tooltip("-extractNativeLibs"));
        fields.add(labeledControl(
                I18n.t("op.build.extractNativeLibs"), buildExtractNativeLibs), 0, 1);

        buildDexLibrary.getItems().setAll("internal", "jf");
        buildDexLibrary.setValue("internal");
        buildDexLibrary.getStyleClass().add("operation-choice");
        buildDexLibrary.setMaxWidth(Double.MAX_VALUE);
        buildDexLibrary.setTooltip(new Tooltip("-dex-lib"));
        VBox dexLibrary = labeledControl(I18n.t("op.build.dexLibrary"), buildDexLibrary);
        Label dexLibraryHint = Fx.label(I18n.t("op.build.dexLibHint"), "tiny", "muted");
        dexLibraryHint.setWrapText(true);
        dexLibrary.getChildren().add(dexLibraryHint);
        fields.add(dexLibrary, 1, 1);

        buildFrameworkVersionField.getStyleClass().add("field");
        buildFrameworkVersionField.setPromptText(I18n.t("op.build.frameworkVersionPrompt"));
        buildFrameworkVersionField.setTooltip(new Tooltip("-framework-version"));
        fields.add(labeledControl(
                I18n.t("op.build.frameworkVersion"), buildFrameworkVersionField), 0, 2);
        fields.add(buildFrameworkBlock(), 1, 2);

        buildSignaturesBlock = buildSignaturesBlock();
        buildSignaturesBlock.setVisible(false);
        buildSignaturesBlock.setManaged(false);

        configureOptionCheck(buildDexProfile, "op.build.dexProfile");
        configureOptionCheck(buildForce, "op.build.force");
        configureOptionCheck(buildNoCache, "op.build.noCache");
        configureOptionCheck(buildValidateResDir, "op.build.validateResDir");
        GridPane flags = new GridPane();
        flags.setHgap(10);
        flags.setVgap(5);
        flags.add(buildDexProfile, 0, 0);
        flags.add(buildForce, 1, 0);
        flags.add(buildNoCache, 0, 1);
        flags.add(buildValidateResDir, 1, 1);

        Label nativeLibsHint = Fx.label(
                I18n.t("op.build.extractNativeLibsHint"), "tiny", "muted");
        nativeLibsHint.setWrapText(true);
        return new VBox(6, title, fields, buildSignaturesBlock,
                nativeLibsHint, flags);
    }

    private ListCell<String> buildTypeCell() {
        return new ListCell<String>() {
            @Override
            protected void updateItem(String value, boolean empty) {
                super.updateItem(value, empty);
                setText(empty || value == null ? null
                        : "auto".equals(value)
                        ? I18n.t("op.build.type.auto")
                        : value.toUpperCase(Locale.ROOT));
            }
        };
    }

    private VBox buildFrameworkBlock() {
        Label label = Fx.label(I18n.t("op.build.frameworks"), "small", "muted");
        buildFrameworksField.getStyleClass().add("field");
        buildFrameworksField.setEditable(false);
        buildFrameworksField.setPromptText(I18n.t("op.build.frameworksPrompt"));
        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setTooltip(new Tooltip(I18n.t("op.build.frameworksTooltip")));
        browse.setOnAction(event -> browseFrameworks());
        HBox line = new HBox(6, buildFrameworksField, browse);
        HBox.setHgrow(buildFrameworksField, Priority.ALWAYS);
        return new VBox(4, label, line);
    }

    private VBox buildSignaturesBlock() {
        Label label = Fx.label(I18n.t("op.build.signatures"), "small", "muted");
        buildSignaturesField.getStyleClass().add("field");
        buildSignaturesField.setPromptText(I18n.t("op.build.signaturesPrompt"));
        Button browse = Fx.labelButton(I18n.t("op.build.directory"), "ghost-button");
        browse.setOnAction(event -> browse(buildSignaturesField, true));
        HBox line = new HBox(6, buildSignaturesField, browse);
        HBox.setHgrow(buildSignaturesField, Priority.ALWAYS);
        return new VBox(4, label, line);
    }

    private void updateBuildInputMode() {
        boolean signatureInput = "sig".equals(buildTypeSelector.getValue());
        buildInputLabel.setText(I18n.t(
                signatureInput ? "op.build.inputApk" : "op.inputDirectory"));
        inputField.setPromptText(I18n.t(
                signatureInput ? "op.build.inputApkPrompt" : "op.tooltipDirectory"));
        buildInputBrowse.setText(I18n.t(
                signatureInput ? "op.browse" : "op.build.directory"));
        buildSignaturesBlock.setVisible(signatureInput);
        buildSignaturesBlock.setManaged(signatureInput);
    }

    private void browseBuildInput() {
        boolean signatureInput = "sig".equals(buildTypeSelector.getValue());
        if (signatureInput) {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    I18n.t("op.merge.apkFilter"), "*.apk"));
            File selected = chooser.showOpenDialog(
                    getScene() == null ? null : getScene().getWindow());
            if (selected != null) {
                inputField.setText(selected.getAbsolutePath());
            }
        } else {
            browse(inputField, true);
        }
    }

    private void browseFrameworks() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.build.frameworkFilter"), "*.apk", "*.jar"));
        List<File> selected = chooser.showOpenMultipleDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected == null) {
            return;
        }
        buildFrameworkFiles.clear();
        buildFrameworkFiles.addAll(selected);
        buildFrameworksField.setText(selected.stream()
                .map(File::getName)
                .reduce((firstName, nextName) -> firstName + ", " + nextName)
                .orElse(""));
        buildFrameworksField.setTooltip(new Tooltip(selected.stream()
                .map(File::getAbsolutePath)
                .reduce((firstPath, nextPath) -> firstPath + System.lineSeparator() + nextPath)
                .orElse("")));
    }

    private void resetBuildOptions() {
        buildTypeSelector.setValue("auto");
        buildResourceDirField.clear();
        buildExtractNativeLibs.setValue("manifest");
        buildDexLibrary.setValue("internal");
        buildFrameworkVersionField.clear();
        buildFrameworksField.clear();
        buildFrameworksField.setTooltip(null);
        buildFrameworkFiles.clear();
        buildSignaturesField.clear();
        buildDexProfile.setSelected(false);
        buildForce.setSelected(false);
        buildNoCache.setSelected(false);
        buildValidateResDir.setSelected(false);
    }

    private Label operationHint() {
        Label hint = Fx.label(I18n.t("op.hint").replace("<br>", "\n"),
                "small", "muted");
        hint.setWrapText(true);
        return hint;
    }

    private VBox mergeInputBlock() {
        Label label = Fx.label(I18n.t("op.merge.input"), "small", "muted");
        inputField.getStyleClass().add("field");
        inputField.setPromptText(I18n.t("op.merge.inputPrompt"));

        Button browseArchive = Fx.labelButton(I18n.t("op.merge.archive"), "ghost-button");
        browseArchive.setTooltip(new javafx.scene.control.Tooltip(
                I18n.t("op.merge.archiveTooltip")));
        browseArchive.setOnAction(event -> browseMergeArchive());
        Button browseDirectory = Fx.labelButton(I18n.t("op.merge.directory"), "ghost-button");
        browseDirectory.setTooltip(new javafx.scene.control.Tooltip(
                I18n.t("op.merge.directoryTooltip")));
        browseDirectory.setOnAction(event -> browse(inputField, true));

        HBox line = new HBox(6, inputField, browseArchive, browseDirectory);
        line.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(inputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private VBox mergeOutputBlock() {
        Label label = Fx.label(I18n.t("op.output"), "small", "muted");
        outputField.getStyleClass().add("field");
        outputField.setPromptText(I18n.t("op.merge.outputPrompt"));

        Button browse = Fx.labelButton(I18n.t("op.merge.saveAs"), "ghost-button");
        browse.setOnAction(event -> browseApkOutput());
        HBox line = new HBox(7, outputField, browse);
        HBox.setHgrow(outputField, Priority.ALWAYS);
        return new VBox(5, label, line);
    }

    private Label mergeHint() {
        Label hint = Fx.label(I18n.t("op.merge.hint"), "small", "muted");
        hint.setWrapText(true);
        return hint;
    }

    private VBox mergeOptions() {
        Label title = Fx.label(I18n.t("op.merge.options"), "small", "text");

        mergeResourceDirField.getStyleClass().add("field");
        mergeResourceDirField.setPromptText(I18n.t("op.merge.resourceDirPrompt"));
        VBox resourceDir = labeledControl(
                I18n.t("op.merge.resourceDir"), mergeResourceDirField);

        mergeExtractNativeLibs.getItems().setAll("manifest", "none", "false", "true");
        mergeExtractNativeLibs.setValue("manifest");
        mergeExtractNativeLibs.getStyleClass().add("operation-choice");
        mergeExtractNativeLibs.setMaxWidth(Double.MAX_VALUE);
        VBox nativeLibs = labeledControl(
                I18n.t("op.merge.extractNativeLibs"), mergeExtractNativeLibs);
        Label nativeLibsHint = Fx.label(
                I18n.t("op.merge.extractNativeLibsHint"), "tiny", "muted");
        nativeLibsHint.setWrapText(true);

        configureOptionCheck(mergeCleanMeta, "op.merge.cleanMeta");
        configureOptionCheck(mergeForce, "op.merge.force");
        configureOptionCheck(mergeValidateModules, "op.merge.validateModules");
        configureOptionCheck(mergeValidateResDir, "op.merge.validateResDir");

        VBox options = new VBox(6, title, resourceDir, nativeLibs, nativeLibsHint,
                mergeCleanMeta, mergeForce, mergeValidateModules, mergeValidateResDir);
        return options;
    }

    private VBox labeledControl(String labelText, javafx.scene.Node control) {
        Label label = Fx.label(labelText, "small", "muted");
        return new VBox(4, label, control);
    }

    private void configureOptionCheck(CheckBox checkBox, String key) {
        checkBox.setText(I18n.t(key));
        checkBox.getStyleClass().add("operation-check");
    }

    private void resetMergeOptions() {
        mergeResourceDirField.clear();
        mergeExtractNativeLibs.setValue("manifest");
        mergeCleanMeta.setSelected(false);
        mergeForce.setSelected(false);
        mergeValidateModules.setSelected(false);
        mergeValidateResDir.setSelected(false);
    }

    private VBox fieldBlock(String labelText, TextField field, boolean directory) {
        Label label = Fx.label(labelText, "small", "muted");
        field.getStyleClass().add("field");
        field.setPromptText(directory
                ? I18n.t("op.tooltipDirectory") : I18n.t("op.tooltipFile"));

        Button browse = Fx.labelButton(I18n.t("op.browse"), "ghost-button");
        browse.setOnAction(event -> browse(field, directory));

        HBox line = new HBox(7, field, browse);
        HBox.setHgrow(field, Priority.ALWAYS);
        VBox block = new VBox(5, label, line);
        return block;
    }

    private void browse(TextField field, boolean directory) {
        File selected;
        if (directory) {
            DirectoryChooser chooser = new DirectoryChooser();
            selected = chooser.showDialog(getScene() == null ? null : getScene().getWindow());
        } else {
            FileChooser chooser = new FileChooser();
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                    I18n.t("apk.filter"), "*.apk", "*.zip", "*.aab"));
            selected = chooser.showOpenDialog(getScene() == null ? null : getScene().getWindow());
        }
        if (selected != null) {
            field.setText(selected.getAbsolutePath());
        }
    }

    private void browseMergeArchive() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.merge.archiveFilter"),
                "*.xapk", "*.apkm", "*.apks", "*.zip"));
        File selected = chooser.showOpenDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            inputField.setText(selected.getAbsolutePath());
        }
    }

    private void browseApkOutput() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(
                I18n.t("op.merge.apkFilter"), "*.apk"));
        File selected = chooser.showSaveDialog(
                getScene() == null ? null : getScene().getWindow());
        if (selected != null) {
            outputField.setText(selected.getAbsolutePath());
        }
    }

    private void prefill() {
        if (inputField.getText() == null || inputField.getText().trim().isEmpty()) {
            File input = state.getCurrentInput();
            if (input != null && !"build".equals(operationId)) {
                inputField.setText(input.getAbsolutePath());
            }
        }
        File output = state.getCurrentOutput();
        if (output != null && (outputField.getText() == null
                || outputField.getText().trim().isEmpty())) {
            outputField.setText(output.getAbsolutePath());
        }
    }

    private void run() {
        if (running) {
            logs.warning(I18n.t("op.alreadyRunning"));
            return;
        }
        File input = readFile(inputField);
        if (input == null) {
            logs.warning(I18n.t("op.selectInput"));
            inputField.requestFocus();
            return;
        }
        File output = readFile(outputField);
        Integer frameworkVersion = null;
        if ("build".equals(operationId)) {
            String version = buildFrameworkVersionField.getText().trim();
            if (!version.isEmpty()) {
                try {
                    frameworkVersion = Integer.valueOf(version);
                } catch (NumberFormatException error) {
                    logs.warning(I18n.t("op.build.invalidFrameworkVersion"));
                    buildFrameworkVersionField.requestFocus();
                    return;
                }
            }
            if ("sig".equals(buildTypeSelector.getValue())
                    && readFile(buildSignaturesField) == null) {
                logs.warning(I18n.t("op.build.selectSignatures"));
                buildSignaturesField.requestFocus();
                return;
            }
        }

        if (operation instanceof LegacyOptionsOperation) {
            LegacyOptionsOperation legacy = (LegacyOptionsOperation) operation;
            legacy.getOptions().inputFile = input;
            legacy.getOptions().outputFile = output;
            if (legacy.getOptions() instanceof MergerOptions) {
                MergerOptions merger = (MergerOptions) legacy.getOptions();
                String resourceDir = mergeResourceDirField.getText().trim();
                merger.resDirName = resourceDir.isEmpty() ? null : resourceDir;
                merger.extractNativeLibs = mergeExtractNativeLibs.getValue();
                merger.cleanMeta = mergeCleanMeta.isSelected();
                merger.force = mergeForce.isSelected();
                merger.validateModules = mergeValidateModules.isSelected();
                merger.validateResDir = mergeValidateResDir.isSelected();
            }
            if (legacy.getOptions() instanceof BuildOptions) {
                BuildOptions build = (BuildOptions) legacy.getOptions();
                String type = buildTypeSelector.getValue();
                build.type = "auto".equals(type) ? null : type;
                String resourceDir = buildResourceDirField.getText().trim();
                build.resDirName = resourceDir.isEmpty() ? null : resourceDir;
                build.extractNativeLibs = buildExtractNativeLibs.getValue();
                build.dexLib = buildDexLibrary.getValue();
                build.frameworkVersion = frameworkVersion;
                build.frameworks.clear();
                build.frameworks.addAll(buildFrameworkFiles);
                build.signaturesDirectory = "sig".equals(type)
                        ? readFile(buildSignaturesField) : null;
                build.dexProfile = buildDexProfile.isSelected();
                build.force = buildForce.isSelected();
                build.noCache = buildNoCache.isSelected();
                build.validateResDir = buildValidateResDir.isSelected();
            }
            if (legacy.getOptions() instanceof ProtectorOptions) {
                ProtectorOptions protector = (ProtectorOptions) legacy.getOptions();
                protector.keepTypes.clear();
                String keepTypes = protectKeepTypesField.getText().trim();
                if (keepTypes.isEmpty()) {
                    protector.keepTypes.add("font");
                } else {
                    for (String type : keepTypes.split(",")) {
                        String trimmed = type.trim();
                        if (!trimmed.isEmpty()) {
                            protector.keepTypes.add(trimmed);
                        }
                    }
                    if (protector.keepTypes.isEmpty()) {
                        protector.keepTypes.add("font");
                    }
                }
                protector.dexLevel = protectDexLevel.getValue();
                protector.dic_dir_name = readFile(protectDirectoryDictionaryField);
                protector.dic_file_name = readFile(protectFileDictionaryField);
                protector.skipManifest = protectSkipManifest.isSelected();
                protector.confuse_zip = protectConfuseZip.isSelected();
                protector.force = protectForce.isSelected();
            }
            if (legacy.getOptions() instanceof RefactorOptions) {
                RefactorOptions refactor = (RefactorOptions) legacy.getOptions();
                refactor.publicXml = readFile(refactorPublicXmlField);
                refactor.fixTypeNames = refactorFixTypes.isSelected();
                refactor.cleanMeta = refactorCleanMeta.isSelected();
                refactor.force = refactorForce.isSelected();
            }
        }

        running = true;
        runButton.setDisable(true);
        progress.resetForRun();
        progress.setDescription(I18n.t("op.executing", operation.getName()));
        logs.info(I18n.t("op.requested", operation.getName()));

        simulated[0] = 5;
        if (activity != null) {
            activity.stop();
        }
        activity = new Timeline(new KeyFrame(Duration.millis(420), event -> {
            if (!running) {
                activity.stop();
                return;
            }
            simulated[0] = Math.min(90, simulated[0] + 1);
            updateProgress(simulated[0]);
        }));
        activity.setCycleCount(Animation.INDEFINITE);
        activity.play();

        boolean started = operations.execute(operationId, input, output,
                busy -> {
                    if (busy) {
                        Fx.run(() -> state.setBusy(true));
                    }
                },
                percent -> Fx.run(() -> updateProgress(percent)),
                (success, error) -> Fx.run(() -> {
                    running = false;
                    if (activity != null) {
                        activity.stop();
                    }
                    runButton.setDisable(false);
                    state.setBusy(false);
                    progress.finish(success);
                    if (success && operation instanceof LegacyOptionsOperation) {
                        LegacyOptionsOperation legacy = (LegacyOptionsOperation) operation;
                        if (legacy.getOptions().outputFile != null) {
                            state.setCurrentOutput(legacy.getOptions().outputFile);
                        }
                    }
                    progress.setDescription(I18n.t(success ? "op.completed" : "op.failed"));
                }));
        if (!started) {
            running = false;
            if (activity != null) {
                activity.stop();
            }
            runButton.setDisable(false);
            state.setBusy(false);
            progress.finish(false);
        }
    }

    private void updateProgress(int percent) {
        progress.setProgress(percent);
        progress.setSteps(percent < 20 ? 0 : percent < 88 ? 1 : 2);
    }

    private File readFile(TextField field) {
        String text = field.getText() == null ? "" : field.getText().trim();
        return text.isEmpty() ? null : new File(text);
    }

    private String titleFor(String id) {
        String operationName = id.toLowerCase(Locale.ROOT);
        if ("build".equals(operationName)) return I18n.t("op.title.build");
        if ("merge".equals(operationName)) return I18n.t("op.title.merge");
        if ("refactor".equals(operationName)) return I18n.t("op.title.refactor");
        if ("protect".equals(operationName)) return I18n.t("op.title.protect");
        if ("info".equals(operationName)) return I18n.t("op.title.info");
        return operation.getName();
    }

    private String descriptionFor(String id) {
        String operationName = id.toLowerCase(Locale.ROOT);
        if ("build".equals(operationName)) return I18n.t("op.desc.build");
        if ("merge".equals(operationName)) return I18n.t("op.desc.merge");
        if ("refactor".equals(operationName)) return I18n.t("op.desc.refactor");
        if ("protect".equals(operationName)) return I18n.t("op.desc.protect");
        if ("info".equals(operationName)) return I18n.t("op.desc.info");
        return I18n.t("op.desc.default");
    }
}
