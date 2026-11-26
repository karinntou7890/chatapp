package com.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

public class MainController {
    @FXML
    private TextField inputField;

    @FXML
    private TextArea outputArea;

    @FXML
    private void initialize() {
        inputField.setOnAction(_ -> {
            var inputText = inputField.getText();
            inputField.clear();

            if (!outputArea.getText().isEmpty()) {
                outputArea.appendText("\n");
            }
            outputArea.appendText(inputText);
        });
    }
}
