import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PasswordVault extends Application {

    // Change this to the password you want to use to open the app.
    private static final String MASTER_PASSWORD = "1234";
    private static final Path FILE = Path.of("passwords.txt");

    private final List<Account> accounts = new ArrayList<>();
    private final ObservableList<Account> accountNames = FXCollections.observableArrayList();
    private Label message;

    @Override
    public void start(Stage stage) {
        showLoginScreen(stage);
    }

    private void showLoginScreen(Stage stage) {
        PasswordField masterPassword = new PasswordField();
        masterPassword.setPromptText("Master password");
        Label loginMessage = new Label();
        Button unlockButton = new Button("Unlock");
        unlockButton.setDefaultButton(true);

        unlockButton.setOnAction(event -> {
            if (masterPassword.getText().equals(MASTER_PASSWORD)) {
                loadAccounts();
                showVaultScreen(stage);
            } else {
                loginMessage.setText("Incorrect password. Try again.");
            }
        });

        Label title = new Label("Password Vault");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        VBox layout = new VBox(12, title, masterPassword, unlockButton, loginMessage);
        layout.setPadding(new Insets(24));
        stage.setTitle("Password Vault");
        stage.setScene(new Scene(layout, 340, 220));
        stage.show();
    }

    private void showVaultScreen(Stage stage) {
        TextField website = new TextField();
        website.setPromptText("Website or app name");
        TextField username = new TextField();
        username.setPromptText("Username");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");

        ListView<Account> accountList = new ListView<>(accountNames);
        accountList.setCellFactory(list -> new ListCell<>() {
            @Override
            protected void updateItem(Account account, boolean empty) {
                super.updateItem(account, empty);
                setText(empty || account == null ? null : account.website + " - " + account.username);
            }
        });
        accountList.getSelectionModel().selectedItemProperty().addListener((observable, oldAccount, account) -> {
            if (account != null) {
                website.setText(account.website);
                username.setText(account.username);
                password.setText(account.password);
                message.setText("Selected login.");
            }
        });

        message = new Label("Select a saved login or add a new one.");
        Button saveButton = new Button("Save Login");
        saveButton.setOnAction(event -> {
            if (website.getText().isBlank() || username.getText().isBlank() || password.getText().isBlank()) {
                message.setText("Fill in all three boxes first.");
                return;
            }

            Account selected = accountList.getSelectionModel().getSelectedItem();
            Account account = new Account(website.getText().trim(), username.getText().trim(), password.getText());
            if (selected == null) {
                accounts.add(account);
            } else {
                accounts.set(accounts.indexOf(selected), account);
            }
            saveAccounts();
            refreshAccountList();
            accountList.getSelectionModel().select(account);
            message.setText("Login saved in passwords.txt.");
        });

        Button newButton = new Button("New");
        newButton.setOnAction(event -> {
            accountList.getSelectionModel().clearSelection();
            website.clear();
            username.clear();
            password.clear();
            message.setText("Enter a new login.");
        });

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(event -> {
            Account selected = accountList.getSelectionModel().getSelectedItem();
            if (selected == null) {
                message.setText("Select a login to delete.");
                return;
            }
            accounts.remove(selected);
            saveAccounts();
            refreshAccountList();
            website.clear();
            username.clear();
            password.clear();
            message.setText("Login deleted.");
        });

        VBox fields = new VBox(8,
                new Label("Website or app"), website,
                new Label("Username"), username,
                new Label("Password"), password,
                new HBox(8, saveButton, newButton, deleteButton),
                message);
        fields.setPadding(new Insets(16));
        VBox layout = new VBox(10, new Label("Saved logins"), accountList);
        layout.setPadding(new Insets(16));
        HBox content = new HBox(12, layout, fields);
        HBox.setHgrow(fields, javafx.scene.layout.Priority.ALWAYS);
        stage.setTitle("Password Vault");
        stage.setScene(new Scene(content, 760, 440));
        stage.show();
    }

    private void refreshAccountList() {
        accountNames.setAll(accounts);
    }

    // Saves readable plain text: one login per line, with fields separated by tabs.
    private void saveAccounts() {
        List<String> lines = new ArrayList<>();
        for (Account account : accounts) {
            lines.add(account.website + "\t" + account.username + "\t" + account.password);
        }
        try {
            Files.write(FILE, lines, StandardCharsets.UTF_8);
        } catch (IOException exception) {
            message.setText("Could not save passwords.txt: " + exception.getMessage());
        }
    }

    private void loadAccounts() {
        accounts.clear();
        if (Files.exists(FILE)) {
            try {
                for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                    String[] fields = line.split("\t", 3);
                    if (fields.length == 3) {
                        accounts.add(new Account(fields[0], fields[1], fields[2]));
                    }
                }
            } catch (IOException exception) {
                accounts.clear();
            }
        }
        refreshAccountList();
    }

    private static class Account {
        private final String website;
        private final String username;
        private final String password;

        private Account(String website, String username, String password) {
            this.website = website;
            this.username = username;
            this.password = password;
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
