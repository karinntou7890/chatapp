package com.example;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.control.cell.CheckBoxListCell;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class SessionModeController {
    @FXML
    private Label headerLabel;

    @FXML
    private Label profileSummaryLabel;

    @FXML
    private ToggleGroup modeToggleGroup;

    @FXML
    private RadioButton oneOnOneRadio;

    @FXML
    private RadioButton groupRadio;

    @FXML
    private VBox oneOnOneBox;

    @FXML
    private ComboBox<String> soloAdvisorComboBox;

    @FXML
    private VBox groupBox;

    @FXML
    private CheckBox memberSoraCheck;

    @FXML
    private CheckBox memberRenCheck;

    @FXML
    private CheckBox memberHikariCheck;

    @FXML
    private CheckBox memberShizukuCheck;

    @FXML
    private CheckBox memberKokomoCheck;

    @FXML
    private ListView<String> animeListView;

    @FXML
    private Label validationLabel;

    @FXML
    private Button enterChatButton;

    private final AccountStore accountStore = new AccountStore();
    private final ObservableList<String> animeNames = FXCollections.observableArrayList();
    private final Map<String, BooleanProperty> animeSelectedMap = new LinkedHashMap<>();

    private String nickname = "ゲスト";
    private String typeName = "【繊細ヒーラータイプ】";
    private String advisorName = "ソラ（共感・癒やし担当）";
    private String recommendTopic = "まずは今の気持ちをそのまま吐き出す";
    private String themeClass = "theme-calm";
    private AccountStore.CustomAdvisor customAdvisor = null;

    @FXML
    private void initialize() {
        resetSoloComboItems();

        animeListView.setItems(animeNames);
        animeListView.setCellFactory(CheckBoxListCell.forListView(name ->
                animeSelectedMap.computeIfAbsent(name, _ -> new SimpleBooleanProperty(true))));

        modeToggleGroup.selectedToggleProperty().addListener((obs, oldVal, newVal) -> updateModeVisibility());
        updateModeVisibility();
    }

    private void resetSoloComboItems() {
        soloAdvisorComboBox.getItems().setAll(
            "ソラ（共感・癒やし担当）",
            "レン（思考整理・ナビゲーター）",
            "ヒカリ（背中押し・応援担当）",
            "シズク（内省・対話パートナー）",
            "ココモ（マルチ・パートナー）"
        );
    }

    public void setupFromProfile(AccountStore.AccountProfile profile) {
        this.nickname = profile.nickname();
        this.typeName = (profile.typeName() == null || profile.typeName().isBlank()) ? "未診断" : profile.typeName();
        this.advisorName = (profile.advisorName() == null || profile.advisorName().isBlank())
                ? "ソラ（共感・癒やし担当）"
                : profile.advisorName();
        this.recommendTopic = (profile.recommendTopic() == null || profile.recommendTopic().isBlank())
                ? "まずは今の気持ちをそのまま吐き出す"
                : profile.recommendTopic();
        this.themeClass = (profile.themeClass() == null || profile.themeClass().isBlank())
                ? "theme-calm"
                : profile.themeClass();
        this.customAdvisor = profile.customAdvisor();

        headerLabel.setText(nickname + "さんの相談スタイル選択");
        profileSummaryLabel.setText("診断タイプ: " + typeName + " / おすすめ: " + recommendTopic);

        animeNames.clear();
        animeSelectedMap.clear();
        if (customAdvisor != null && customAdvisor.isValid()) {
            addAnimeToList(customAdvisor.name(), false);
        }

        refreshSoloComboItems(this.advisorName);

        memberSoraCheck.setSelected(true);
        memberRenCheck.setSelected(true);
        memberHikariCheck.setSelected(false);
        memberShizukuCheck.setSelected(false);
        memberKokomoCheck.setSelected(false);

        modeToggleGroup.selectToggle(null);
        updateModeVisibility();
    }

    private void addAnimeToList(String name, boolean selectedByDefault) {
        if (name == null || name.isBlank()) {
            return;
        }
        String trimmed = name.trim();
        if (!animeNames.contains(trimmed)) {
            animeNames.add(trimmed);
        }
        animeSelectedMap.computeIfAbsent(trimmed, _ -> new SimpleBooleanProperty(selectedByDefault)).set(selectedByDefault);
    }

    private void refreshSoloComboItems(String preferredSolo) {
        resetSoloComboItems();
        for (String anime : animeNames) {
            if (!soloAdvisorComboBox.getItems().contains(anime)) {
                soloAdvisorComboBox.getItems().add(anime);
            }
        }
        if (preferredSolo != null && soloAdvisorComboBox.getItems().contains(preferredSolo)) {
            soloAdvisorComboBox.setValue(preferredSolo);
        } else if (!soloAdvisorComboBox.getItems().isEmpty()) {
            soloAdvisorComboBox.setValue(soloAdvisorComboBox.getItems().get(0));
        }
    }

    private void updateModeVisibility() {
        boolean isOneOnOne = oneOnOneRadio != null && oneOnOneRadio.isSelected();
        boolean isGroup = groupRadio != null && groupRadio.isSelected();

        oneOnOneBox.setVisible(isOneOnOne);
        oneOnOneBox.setManaged(isOneOnOne);

        groupBox.setVisible(isGroup);
        groupBox.setManaged(isGroup);

        enterChatButton.setDisable(!isOneOnOne && !isGroup);
        validationLabel.setText("");
    }

    @FXML
    private void onAddAnimeCharacter() {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("アニメキャラを追加");
        dialog.setHeaderText("追加したいアニメキャラの名前を入力してください（何人でも追加できます）");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        VBox box = new VBox(10);
        box.setPadding(new Insets(16));

        TextField nameInput = new TextField();
        nameInput.setPromptText("例：ドラえもん / アンパンマン / 五条悟");

        box.getChildren().addAll(new Label("キャラ名:"), nameInput);
        dialog.getDialogPane().setContent(box);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                String n = nameInput.getText() == null ? "" : nameInput.getText().trim();
                return n.isBlank() ? null : n;
            }
            return null;
        });

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(addedName -> {
            addAnimeToList(addedName, true);
            this.customAdvisor = new AccountStore.CustomAdvisor(addedName, "");
            refreshSoloComboItems(addedName);
            saveCurrentProfile(addedName);
            validationLabel.setText("");
        });
    }

    @FXML
    private void onToggleAnimeCheck() {
        String selected = animeListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setText("参加状態を切り替えるアニメキャラをリストから選んでください。");
            return;
        }
        BooleanProperty prop = animeSelectedMap.get(selected);
        if (prop != null) {
            prop.set(!prop.get());
            animeListView.refresh();
        }
    }

    @FXML
    private void onRemoveAnimeCharacter() {
        String selected = animeListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            validationLabel.setText("削除するアニメキャラをリストから選んでください。");
            return;
        }
        animeNames.remove(selected);
        animeSelectedMap.remove(selected);
        if (animeNames.isEmpty()) {
            this.customAdvisor = null;
        } else {
            this.customAdvisor = new AccountStore.CustomAdvisor(animeNames.get(animeNames.size() - 1), "");
        }
        refreshSoloComboItems(null);
        saveCurrentProfile(this.advisorName);
        validationLabel.setText("");
    }

    private void saveCurrentProfile(String currentAdvisor) {
        accountStore.save(new AccountStore.AccountProfile(
                nickname,
                typeName,
                currentAdvisor,
                recommendTopic,
                themeClass,
                customAdvisor
        ));
    }

    @FXML
    private void onBackToMain() throws IOException {
        var loader = new FXMLLoader(getClass().getResource("main.fxml"));
        Parent root = loader.load();

        Stage stage = (Stage) headerLabel.getScene().getWindow();
        Scene scene = new Scene(root, 640, 560);
        if (getClass().getResource("style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        }
        stage.setScene(scene);
    }

    @FXML
    private void onEnterChat() throws IOException {
        boolean isGroup = groupRadio.isSelected();
        boolean isOneOnOne = oneOnOneRadio.isSelected();

        if (!isGroup && !isOneOnOne) {
            validationLabel.setText("1v1 個人相談かグループ相談を選んでください。");
            return;
        }

        String chosenAdvisor;
        List<String> selectedMembers = new ArrayList<>();

        if (isGroup) {
            if (memberSoraCheck.isSelected()) selectedMembers.add("ソラ（共感・癒やし担当）");
            if (memberRenCheck.isSelected()) selectedMembers.add("レン（思考整理・ナビゲーター）");
            if (memberHikariCheck.isSelected()) selectedMembers.add("ヒカリ（背中押し・応援担当）");
            if (memberShizukuCheck.isSelected()) selectedMembers.add("シズク（内省・対話パートナー）");
            if (memberKokomoCheck.isSelected()) selectedMembers.add("ココモ（マルチ・パートナー）");

            for (String anime : animeNames) {
                BooleanProperty prop = animeSelectedMap.get(anime);
                if (prop != null && prop.get() && !selectedMembers.contains(anime)) {
                    selectedMembers.add(anime);
                }
            }

            if (selectedMembers.size() < 2) {
                validationLabel.setText("グループ相談ではメンバーを2人以上選択してください。");
                return;
            }
            chosenAdvisor = "グループ（" + String.join("・", shortenNames(selectedMembers)) + "）";
        } else {
            String selectedSolo = soloAdvisorComboBox.getValue();
            if (selectedSolo == null || selectedSolo.isBlank()) {
                validationLabel.setText("1v1の相談相手を選択してください。");
                return;
            }
            chosenAdvisor = selectedSolo;
            selectedMembers.add(selectedSolo);
        }

        saveCurrentProfile(chosenAdvisor);

        var loader = new FXMLLoader(getClass().getResource("chat.fxml"));
        Parent root = loader.load();

        ChatController chatController = loader.getController();
        chatController.setupSession(
                nickname,
                typeName,
                chosenAdvisor,
                recommendTopic,
                themeClass,
                isGroup,
                selectedMembers
        );

        Stage stage = (Stage) headerLabel.getScene().getWindow();
        Scene scene = new Scene(root, 640, 560);
        if (getClass().getResource("style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        }
        stage.setScene(scene);
    }

    private List<String> shortenNames(List<String> fullNames) {
        List<String> shortNames = new ArrayList<>();
        for (String name : fullNames) {
            int idx = name.indexOf("（");
            shortNames.add(idx > 0 ? name.substring(0, idx) : name);
        }
        return shortNames;
    }
}