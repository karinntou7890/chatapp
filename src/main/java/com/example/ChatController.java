package com.example;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ChatController {
    @FXML
    private Label headerLabel;

    @FXML
    private ComboBox<String> advisorComboBox;

    @FXML
    private ComboBox<String> themeComboBox;

    @FXML
    private TextArea outputArea;

    @FXML
    private TextField inputField;

    @FXML
    private Button sendButton;

    private final AccountStore accountStore = new AccountStore();
    private final GeminiChatService geminiChatService = new GeminiChatService();

    private String nickname = "ゲスト";
    private String typeName = "【繊細ヒーラータイプ】";
    private String advisorName = "ソラ（共感・癒やし担当）";
    private String recommendTopic = "まずは今の気持ちをそのまま吐き出す";
    private String currentThemeClass = "theme-calm";
    private AccountStore.CustomAdvisor customAdvisor = null;
    private boolean isGroupSession = false;
    private List<String> groupMembers = new ArrayList<>();
    private boolean initializingUi = false;
    private boolean sending = false;

    @FXML
    private void initialize() {
        initializingUi = true;

        advisorComboBox.getItems().addAll(
            "ソラ（共感・癒やし担当）",
            "レン（思考整理・ナビゲーター）",
            "ヒカリ（背中押し・応援担当）",
            "シズク（内省・対話パートナー）",
            "ココモ（マルチ・パートナー）"
        );
        advisorComboBox.setValue(advisorName);
        advisorComboBox.setOnAction(event -> {
            if (initializingUi) {
                return;
            }
            String selectedAdvisor = advisorComboBox.getValue();
            if (selectedAdvisor != null && !selectedAdvisor.isBlank()) {
                isGroupSession = false;
                groupMembers = List.of(selectedAdvisor);
                advisorName = selectedAdvisor;
                headerLabel.setText(nickname + "さん × " + advisorName);
                persistProfile();
                appendAndSave("\n\n[" + advisorName + " に相談相手を切り替えました]");
            }
        });

        themeComboBox.getItems().addAll(
            "自動（話題に合わせる）",
            "穏やか（グリーン）",
            "思考整理（ブルー）",
            "友達相談（ピーチ）"
        );
        themeComboBox.setValue("自動（話題に合わせる）");
        themeComboBox.setOnAction(event -> {
            if (initializingUi) {
                return;
            }
            String selected = themeComboBox.getValue();
            if ("穏やか（グリーン）".equals(selected)) {
                applyTheme("theme-calm", true);
            } else if ("思考整理（ブルー）".equals(selected)) {
                applyTheme("theme-future", true);
            } else if ("友達相談（ピーチ）".equals(selected)) {
                applyTheme("theme-social", true);
            }
        });

        outputArea.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                applyTheme(currentThemeClass, false);
            }
        });

        inputField.setOnAction(event -> onSendMessage());
        initializingUi = false;
    }

    public void setupSession(
            String nickname,
            String typeName,
            String advisorName,
            String recommendTopic,
            String initialThemeClass) {
        boolean detectedGroup = advisorName != null && advisorName.startsWith("グループ");
        List<String> defaultMembers = new ArrayList<>();
        if (detectedGroup) {
            defaultMembers.add("ソラ（共感・癒やし担当）");
            defaultMembers.add("レン（思考整理・ナビゲーター）");
        } else if (advisorName != null && !advisorName.isBlank()) {
            defaultMembers.add(advisorName);
        }
        setupSession(nickname, typeName, advisorName, recommendTopic, initialThemeClass, detectedGroup, defaultMembers);
    }

    public void setupSession(
            String nickname,
            String typeName,
            String advisorName,
            String recommendTopic,
            String initialThemeClass,
            boolean isGroupSession,
            List<String> groupMembers) {
        this.nickname = nickname;
        this.typeName = typeName;
        this.advisorName = advisorName;
        this.recommendTopic = recommendTopic;
        this.currentThemeClass = initialThemeClass;
        this.isGroupSession = isGroupSession;
        this.groupMembers = (groupMembers == null || groupMembers.isEmpty())
                ? List.of(advisorName)
                : new ArrayList<>(groupMembers);

        AccountStore.AccountProfile savedProfile = accountStore.findByNickname(nickname);
        if (savedProfile != null && savedProfile.customAdvisor() != null && savedProfile.customAdvisor().isValid()) {
            this.customAdvisor = savedProfile.customAdvisor();
        }

        initializingUi = true;
        rebuildAdvisorComboBox(advisorName);
        initializingUi = false;

        headerLabel.setText(nickname + "さん × " + this.advisorName);
        applyTheme(initialThemeClass, false);

        // 起動・再ログイン時は過去履歴を自動表示せず、今回の相談からスッキリ始める
        String modeLabel = this.isGroupSession ? "グループ相談" : "1v1個人相談";
        String freshStartText =
            "[" + modeLabel + "を開始しました]\n"
            + this.advisorName + ": " + nickname + "さん、こんにちは！診断結果（" + typeName + "）をもとに相談を始めるよ。\n"
            + "おすすめ相談メニューは「" + recommendTopic + "」だけど、今日話したいことから何でも話してね！";
        outputArea.setText(freshStartText);
    }

    @FXML
    private void onOpenHistory() {
        String savedHistory = accountStore.loadChatHistory(nickname);

        Dialog<Boolean> dialog = new Dialog<>();
        dialog.setTitle("過去の相談履歴");
        dialog.setHeaderText(nickname + "さんの保存済み履歴");

        ButtonType continueButtonType = new ButtonType("この続きから始める", ButtonBar.ButtonData.OK_DONE);
        if (savedHistory != null && !savedHistory.isBlank()) {
            dialog.getDialogPane().getButtonTypes().addAll(continueButtonType, ButtonType.CLOSE);
        } else {
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        }

        TextArea historyView = new TextArea();
        historyView.setEditable(false);
        historyView.setWrapText(true);
        historyView.setPrefSize(480, 300);
        historyView.setText((savedHistory == null || savedHistory.isBlank())
                ? "まだ保存された相談履歴はありません。"
                : savedHistory);

        VBox box = new VBox(10, historyView);
        box.setPadding(new Insets(12));
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> btn == continueButtonType);
        Optional<Boolean> result = dialog.showAndWait();

        if (result.isPresent() && result.get() && savedHistory != null && !savedHistory.isBlank()) {
            String continuedText = savedHistory + "\n\n--- 履歴から続きを再開しました ---";
            outputArea.setText(continuedText);
            accountStore.saveChatHistory(nickname, outputArea.getText());
        }
    }

    private void rebuildAdvisorComboBox(String preferredAdvisor) {
        String previousCustomName = (customAdvisor != null && customAdvisor.isValid())
                ? customAdvisor.name()
                : null;

        advisorComboBox.getItems().removeIf(item ->
                !item.equals("ソラ（共感・癒やし担当）")
                && !item.equals("レン（思考整理・ナビゲーター）")
                && !item.equals("ヒカリ（背中押し・応援担当）")
                && !item.equals("シズク（内省・対話パートナー）")
                && !item.equals("ココモ（マルチ・パートナー）")
        );

        if (previousCustomName != null && !advisorComboBox.getItems().contains(previousCustomName)) {
            advisorComboBox.getItems().add(previousCustomName);
        }

        if (preferredAdvisor != null && !preferredAdvisor.isBlank()) {
            if (!advisorComboBox.getItems().contains(preferredAdvisor)) {
                advisorComboBox.getItems().add(preferredAdvisor);
            }
            advisorComboBox.setValue(preferredAdvisor);
            this.advisorName = preferredAdvisor;
        }
    }

    @FXML
    private void onEditCustomAdvisor() {
        Dialog<AccountStore.CustomAdvisor> dialog = new Dialog<>();
        dialog.setTitle("アニメキャラの名前を設定");
        dialog.setHeaderText("相談したいアニメキャラの名前を入力してください");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        TextField nameInput = new TextField();
        nameInput.setPromptText("例：ドラえもん / アンパンマン / 五条悟");
        if (customAdvisor != null && customAdvisor.isValid()) {
            nameInput.setText(customAdvisor.name());
        }

        box.getChildren().addAll(new Label("キャラ名:"), nameInput);
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String n = nameInput.getText() == null ? "" : nameInput.getText().trim();
                if (!n.isBlank()) {
                    return new AccountStore.CustomAdvisor(n, "");
                }
            }
            return null;
        });

        Optional<AccountStore.CustomAdvisor> result = dialog.showAndWait();
        result.ifPresent(savedCustom -> {
            this.customAdvisor = savedCustom;
            isGroupSession = false;
            groupMembers = List.of(savedCustom.name());

            initializingUi = true;
            rebuildAdvisorComboBox(savedCustom.name());
            initializingUi = false;

            headerLabel.setText(nickname + "さん × " + this.advisorName);
            persistProfile();
            appendAndSave("\n\n[" + this.advisorName + " を相談相手に設定・切り替えました]");
        });
    }

    @FXML
    private void onLogout() throws IOException {
        accountStore.saveChatHistory(nickname, outputArea.getText());
        persistProfile();

        var loader = new FXMLLoader(getClass().getResource("main.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) outputArea.getScene().getWindow();
        Scene scene = new Scene(root, 640, 560);
        if (getClass().getResource("style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        }
        stage.setScene(scene);
    }

    @FXML
    private void onSendMessage() {
        if (sending) {
            return;
        }
        String text = inputField.getText();
        if (text == null || text.isBlank()) {
            return;
        }
        String trimmedMessage = text.trim();
        inputField.clear();

        if ("自動（話題に合わせる）".equals(themeComboBox.getValue())) {
            applyTheme(detectThemeByTopic(trimmedMessage), true);
        }

        sending = true;
        setInputDisabled(true);

        String historySnapshot = outputArea.getText();
        outputArea.appendText("\n\n" + nickname + ": " + trimmedMessage + "\n" + advisorName + ": （考え中...）");

        final String capturedNickname = nickname;
        final String capturedTypeName = typeName;
        final String capturedAdvisorName = advisorName;
        final String capturedTopic = recommendTopic;
        final boolean capturedIsGroup = isGroupSession;
        final List<String> capturedGroupMembers = new ArrayList<>(groupMembers);
        final String capturedCustomPrompt = (customAdvisor != null) ? customAdvisor.personaPrompt() : "";

        Thread worker = new Thread(() -> {
            String aiReply = capturedIsGroup
                    ? geminiChatService.generateGroupReply(
                            capturedNickname,
                            capturedTypeName,
                            capturedGroupMembers,
                            capturedCustomPrompt,
                            capturedTopic,
                            historySnapshot,
                            trimmedMessage
                    )
                    : geminiChatService.generateReply(
                            capturedNickname,
                            capturedTypeName,
                            capturedAdvisorName,
                            capturedCustomPrompt,
                            capturedTopic,
                            historySnapshot,
                            trimmedMessage
                    );

            Platform.runLater(() -> {
                String currentText = outputArea.getText();
                String thinkingMarker = "\n" + capturedAdvisorName + ": （考え中...）";
                String finalReplyLine = "\n" + capturedAdvisorName + ": " + aiReply;

                if (currentText.endsWith(thinkingMarker)) {
                    String updated = currentText.substring(0, currentText.length() - thinkingMarker.length()) + finalReplyLine;
                    outputArea.setText(updated);
                } else {
                    outputArea.appendText(finalReplyLine);
                }

                accountStore.saveChatHistory(capturedNickname, outputArea.getText());
                sending = false;
                setInputDisabled(false);
                inputField.requestFocus();
            });
        }, "kokomo-gemini-worker");
        worker.setDaemon(true);
        worker.start();
    }

    private void setInputDisabled(boolean disabled) {
        inputField.setDisable(disabled);
        if (sendButton != null) {
            sendButton.setDisable(disabled);
            sendButton.setText(disabled ? "送信中..." : "送信");
        }
    }

    private void appendAndSave(String addition) {
        outputArea.appendText(addition);
        accountStore.saveChatHistory(nickname, outputArea.getText());
    }

    private void persistProfile() {
        accountStore.save(new AccountStore.AccountProfile(
                nickname,
                typeName,
                advisorName,
                recommendTopic,
                currentThemeClass,
                customAdvisor
        ));
    }

    private String detectThemeByTopic(String text) {
        if (text.contains("将来") || text.contains("未来") || text.contains("人生") || text.contains("進路")) {
            return "theme-future";
        }
        if (text.contains("友達") || text.contains("LINE") || text.contains("人間関係") || text.contains("話し方")) {
            return "theme-social";
        }
        return "theme-calm";
    }

    private void applyTheme(String newThemeClass, boolean saveToProfile) {
        currentThemeClass = newThemeClass;
        if (saveToProfile && nickname != null && !nickname.isBlank()) {
            persistProfile();
        }
        if (outputArea.getScene() == null || outputArea.getScene().getRoot() == null) {
            return;
        }
        var root = outputArea.getScene().getRoot();
        root.getStyleClass().removeAll("theme-calm", "theme-future", "theme-social");
        root.getStyleClass().add(newThemeClass);
    }
}