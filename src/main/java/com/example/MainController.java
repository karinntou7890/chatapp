package com.example;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class MainController {
    @FXML
    private ComboBox<String> savedAccountComboBox;

    @FXML
    private Button loginButton;

    @FXML
    private Button deleteButton;

    @FXML
    private TextField nicknameField;

    @FXML
    private Button startDiagnosisButton;

    @FXML
    private Label statusLabel;

    private final AccountStore accountStore = new AccountStore();

    @FXML
    private void initialize() {
        refreshAccountList(null);
    }

    private void refreshAccountList(String preferredSelection) {
        List<String> accounts = accountStore.listNicknames();
        savedAccountComboBox.getItems().setAll(accounts);
        if (!accounts.isEmpty()) {
            if (preferredSelection != null && accounts.contains(preferredSelection)) {
                savedAccountComboBox.setValue(preferredSelection);
            } else {
                savedAccountComboBox.setValue(accounts.get(0));
            }
            loginButton.setDisable(false);
            deleteButton.setDisable(false);
        } else {
            savedAccountComboBox.setValue(null);
            loginButton.setDisable(true);
            deleteButton.setDisable(true);
        }
    }

    @FXML
    private void onLoginSavedAccount() throws IOException {
        String selected = savedAccountComboBox.getValue();
        if (selected == null || selected.isBlank()) {
            statusLabel.setText("ログインするアカウントを選んでください。");
            return;
        }

        AccountStore.AccountProfile profile = accountStore.findByNickname(selected);
        if (profile == null) {
            statusLabel.setText("アカウント情報が見つかりませんでした。");
            refreshAccountList(null);
            return;
        }

        if (profile.hasDiagnosed()) {
            openSessionMode(profile);
        } else {
            openDiagnosis(profile.nickname());
        }
    }

    @FXML
    private void onDeleteAccount() {
        String selected = savedAccountComboBox.getValue();
        if (selected == null || selected.isBlank()) {
            statusLabel.setText("削除するアカウントを選んでください。");
            return;
        }

        Alert confirm = new Alert(AlertType.CONFIRMATION);
        confirm.setTitle("アカウントの完全削除");
        confirm.setHeaderText("「" + selected + "」を完全に削除しますか？");
        confirm.setContentText("診断結果・おすすめ設定・相談履歴がすべて消去され、元に戻せません。");

        Optional<ButtonType> result = confirm.showAndWait();
        if (result.isEmpty() || result.get() != ButtonType.OK) {
            return;
        }

        boolean deleted = accountStore.deleteByNickname(selected);
        refreshAccountList(null);
        if (deleted) {
            statusLabel.setText("アカウント「" + selected + "」と相談履歴を完全に削除しました。");
        } else {
            statusLabel.setText("削除対象が見つかりませんでした。");
        }
    }

    @FXML
    private void onStartDiagnosis() throws IOException {
        String raw = nicknameField.getText();
        String nickname = (raw == null || raw.isBlank()) ? "ゲスト" : raw.trim();

        AccountStore.AccountProfile existing = accountStore.findByNickname(nickname);
        if (existing == null) {
            accountStore.save(AccountStore.AccountProfile.newUnfinished(nickname));
        }

        openDiagnosis(nickname);
    }

    private void openDiagnosis(String nickname) throws IOException {
        var loader = new FXMLLoader(getClass().getResource("diagnosis.fxml"));
        Parent root = loader.load();

        DiagnosisController controller = loader.getController();
        controller.setNickname(nickname);

        switchScene(nicknameField, root);
    }

    private void openSessionMode(AccountStore.AccountProfile profile) throws IOException {
        var loader = new FXMLLoader(getClass().getResource("session_mode.fxml"));
        Parent root = loader.load();

        SessionModeController modeController = loader.getController();
        modeController.setupFromProfile(profile);

        switchScene(loginButton, root);
    }

    private void switchScene(Node anyNode, Parent root) {
        Stage stage = (Stage) anyNode.getScene().getWindow();
        Scene scene = new Scene(root, 640, 560);
        if (getClass().getResource("style.css") != null) {
            scene.getStylesheets().add(getClass().getResource("style.css").toExternalForm());
        }
        stage.setScene(scene);
    }
}