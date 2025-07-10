package com.chatapp.client;

import com.chatapp.common.*;
import java.util.concurrent.CompletableFuture;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main JavaFX application for the chat client
 */
public class ChatClientApp extends Application {
    private static final Logger logger = LoggerFactory.getLogger(ChatClientApp.class);
    
    private Stage primaryStage;
    private Scene loginScene;
    private Scene chatScene;
    private ChatController chatController;
    
    // Add persistent login and color management
    private LoginStorage loginStorage;
    private UserColorManager colorManager;
    private TabPane loginTabPane; // Added for switching between login and register tabs
    
    // UI components for persistent login
    private TextField usernameField;
    private PasswordField passwordField;
    private CheckBox rememberMeCheckBox;
    private CheckBox autoLoginCheckBox;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Initialize storage and color management
        this.loginStorage = new LoginStorage();
        this.colorManager = UserColorManager.getInstance();
        
        setupStage();
        createLoginScene();
        
        // Load saved credentials if any
        loadSavedCredentials();
        
        primaryStage.setScene(loginScene);
        primaryStage.show();
        
        // Try auto-login if enabled
        tryAutoLogin();
        
        logger.info("Chat client application started");
    }
    
    /**
     * Setup the main stage properties
     */
    private void setupStage() {
        primaryStage.setTitle("ChatApp - Modern Chat Application");
        primaryStage.setMinWidth(1200);
        primaryStage.setMinHeight(800);
        primaryStage.setWidth(1400);
        primaryStage.setHeight(900);
        primaryStage.setResizable(true);
        primaryStage.setMaximized(false);
        
        // Set application icon if available
        try {
            primaryStage.getIcons().add(new Image("/icons/app-icon.png"));
        } catch (Exception e) {
            logger.debug("App icon not found, using default");
        }
        
        // Center the stage on screen
        primaryStage.centerOnScreen();
        
        // Handle close request
        primaryStage.setOnCloseRequest(e -> {
            if (chatController != null) {
                chatController.disconnect();
            }
            Platform.exit();
        });
    }
    
    /**
     * Create the login scene with modern UI
     */
    private void createLoginScene() {
        // Main container with responsive layout
        BorderPane mainContainer = new BorderPane();
        mainContainer.setStyle("-fx-background-color: #282a36;");
        
        // Center container for responsive sizing
        VBox centerContainer = new VBox(0);
        centerContainer.setAlignment(Pos.CENTER);
        centerContainer.setPadding(new Insets(20));
        centerContainer.setFillWidth(true);
        
        // Login card with responsive sizing
        VBox loginCard = new VBox(30);
        loginCard.setAlignment(Pos.CENTER);
        loginCard.setPadding(new Insets(40));
        loginCard.setMinWidth(400);
        loginCard.setMaxWidth(600);
        loginCard.setPrefWidth(500);
        loginCard.getStyleClass().add("login-card");
        
        // App title
        Label titleLabel = new Label("ChatApp");
        titleLabel.getStyleClass().add("title-label");
        
        Label subtitleLabel = new Label("Connect with friends in Bangladesh");
        subtitleLabel.getStyleClass().add("subtitle-label");
        
        // Tab system for Login/Register with responsive sizing
        loginTabPane = new TabPane();
        loginTabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        loginTabPane.setPrefWidth(Region.USE_COMPUTED_SIZE);
        loginTabPane.setMaxWidth(Double.MAX_VALUE);
        loginTabPane.setPrefHeight(500); // Set explicit height
        
        // Login Tab
        Tab loginTab = new Tab("Login");
        loginTab.setClosable(false);
        VBox loginContent = createLoginForm();
        loginTab.setContent(loginContent);
        
        // Register Tab
        Tab registerTab = new Tab("Register");
        registerTab.setClosable(false);
        VBox registerContent = createRegisterForm();
        registerTab.setContent(registerContent);
        
        loginTabPane.getTabs().addAll(loginTab, registerTab);
        loginTabPane.getSelectionModel().selectFirst(); // Select login tab by default
        
        loginCard.getChildren().addAll(titleLabel, subtitleLabel, loginTabPane);
        centerContainer.getChildren().add(loginCard);
        mainContainer.setCenter(centerContainer);
        
        loginScene = new Scene(mainContainer, 900, 700); // Set minimum size
        loginScene.getStylesheets().add(getClass().getResource("/styles/application.css").toExternalForm());
    }
    
    /**
     * Create login form content
     */
    private VBox createLoginForm() {
        VBox loginForm = new VBox(20);
        loginForm.setAlignment(Pos.CENTER);
        loginForm.setPadding(new Insets(30, 40, 30, 40));
        loginForm.setFillWidth(true);
        loginForm.setMaxWidth(Double.MAX_VALUE);
        
        // Username field
        Label usernameLabel = new Label("Username");
        usernameField = createStyledTextField();
        
        // Password field
        Label passwordLabel = new Label("Password");
        passwordField = createStyledPasswordField();
        
        // Persistent login options
        VBox checkboxContainer = new VBox(10);
        checkboxContainer.setAlignment(Pos.CENTER_LEFT);
        checkboxContainer.setPadding(new Insets(10, 0, 10, 0));
        
        rememberMeCheckBox = new CheckBox("Remember my login");
        autoLoginCheckBox = new CheckBox("Login automatically");
        
        // Auto-login depends on remember me
        autoLoginCheckBox.disableProperty().bind(rememberMeCheckBox.selectedProperty().not());
        
        checkboxContainer.getChildren().addAll(rememberMeCheckBox, autoLoginCheckBox);
        
        // Login button
        Button loginButton = createStyledButton("Login");
        loginButton.getStyleClass().clear();
        loginButton.getStyleClass().add("login-button");
        loginButton.setPrefWidth(300);
        
        // Progress indicator (hidden by default)
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setPrefSize(30, 30);
        
        // Status label
        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("error-label");
        statusLabel.setVisible(false);
        
        loginForm.getChildren().addAll(
            usernameLabel, usernameField,
            passwordLabel, passwordField,
            checkboxContainer,
            loginButton,
            progressIndicator,
            statusLabel
        );
        
        // Button action
        loginButton.setOnAction(e -> handleLogin(usernameField.getText(), passwordField.getText(), 
            progressIndicator, statusLabel));
        
        // Enter key handling
        passwordField.setOnAction(e -> loginButton.fire());
        
        return loginForm;
    }
    
    /**
     * Create register form content with full name field
     */
    private VBox createRegisterForm() {
        // Create scrollable form for register content
        VBox registerForm = new VBox(15);
        registerForm.setAlignment(Pos.CENTER);
        registerForm.setPadding(new Insets(20, 40, 20, 40));
        registerForm.setFillWidth(true);
        registerForm.setMaxWidth(Double.MAX_VALUE);
        
        // Create scroll pane for the form
        ScrollPane scrollPane = new ScrollPane();
        scrollPane.setContent(registerForm);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(true);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.getStyleClass().add("register-scroll-pane");
        
        // Full name field
        Label fullNameLabel = new Label("Full Name");
        TextField fullNameField = createStyledTextField();
        fullNameField.setMaxWidth(Double.MAX_VALUE);
        
        // Username field
        Label usernameLabel = new Label("Username");
        TextField regUsernameField = createStyledTextField();
        regUsernameField.setMaxWidth(Double.MAX_VALUE);
        
        // Password field
        Label passwordLabel = new Label("Password");
        PasswordField regPasswordField = createStyledPasswordField();
        regPasswordField.setMaxWidth(Double.MAX_VALUE);
        
        // Confirm password field
        Label confirmPasswordLabel = new Label("Confirm Password");
        PasswordField confirmPasswordField = createStyledPasswordField();
        confirmPasswordField.setMaxWidth(Double.MAX_VALUE);
        
        // Register button
        Button registerButton = createStyledButton("Create Account");
        registerButton.getStyleClass().clear();
        registerButton.getStyleClass().add("register-button");
        registerButton.setMaxWidth(Double.MAX_VALUE);
        registerButton.setPrefHeight(45);
        
        // Progress indicator (hidden by default)
        ProgressIndicator regProgressIndicator = new ProgressIndicator();
        regProgressIndicator.setVisible(false);
        regProgressIndicator.setPrefSize(30, 30);
        
        // Status label
        Label regStatusLabel = new Label();
        regStatusLabel.getStyleClass().add("error-label");
        regStatusLabel.setVisible(false);
        regStatusLabel.setWrapText(true);
        regStatusLabel.setMaxWidth(Double.MAX_VALUE);
        
        registerForm.getChildren().addAll(
            fullNameLabel, fullNameField,
            usernameLabel, regUsernameField,
            passwordLabel, regPasswordField,
            confirmPasswordLabel, confirmPasswordField,
            registerButton,
            regProgressIndicator,
            regStatusLabel
        );
        
        // Button action
        registerButton.setOnAction(e -> handleRegister(
            fullNameField.getText(),
            regUsernameField.getText(), 
            regPasswordField.getText(),
            confirmPasswordField.getText(),
            regProgressIndicator, 
            regStatusLabel
        ));
        
        // Return the scroll pane instead of the form directly
        VBox container = new VBox();
        container.getChildren().add(scrollPane);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);
        
        return container;
    }
    
    /**
     * Create styled text field
     */
    private TextField createStyledTextField(String promptText) {
        TextField field = new TextField();
        field.setPromptText(promptText);
        field.setPrefHeight(45);
        field.setFont(Font.font("Arial", 14));
        field.setStyle(
            "-fx-background-color: #f5f5f5;" +
            "-fx-border-color: #d9d9d9;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 10;"
        );
        
        // Focus effects
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-border-color: #667eea;" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 6;" +
                    "-fx-background-radius: 6;" +
                    "-fx-padding: 10;"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: #f5f5f5;" +
                    "-fx-border-color: #d9d9d9;" +
                    "-fx-border-radius: 6;" +
                    "-fx-background-radius: 6;" +
                    "-fx-padding: 10;"
                );
            }
        });
        
        return field;
    }
    
    /**
     * Create styled password field
     */
    private PasswordField createStyledPasswordField(String promptText) {
        PasswordField field = new PasswordField();
        field.setPromptText(promptText);
        field.setPrefHeight(45);
        field.setFont(Font.font("Arial", 14));
        field.setStyle(
            "-fx-background-color: #f5f5f5;" +
            "-fx-border-color: #d9d9d9;" +
            "-fx-border-radius: 6;" +
            "-fx-background-radius: 6;" +
            "-fx-padding: 10;"
        );
        
        // Focus effects
        field.focusedProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal) {
                field.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-border-color: #667eea;" +
                    "-fx-border-width: 2;" +
                    "-fx-border-radius: 6;" +
                    "-fx-background-radius: 6;" +
                    "-fx-padding: 10;"
                );
            } else {
                field.setStyle(
                    "-fx-background-color: #f5f5f5;" +
                    "-fx-border-color: #d9d9d9;" +
                    "-fx-border-radius: 6;" +
                    "-fx-background-radius: 6;" +
                    "-fx-padding: 10;"
                );
            }
        });
        
        return field;
    }
    
    /**
     * Create styled text field without placeholder
     */
    private TextField createStyledTextField() {
        TextField field = new TextField();
        field.setPrefHeight(45);
        return field;
    }
    
    /**
     * Create styled password field without placeholder
     */
    private PasswordField createStyledPasswordField() {
        PasswordField field = new PasswordField();
        field.setPrefHeight(45);
        return field;
    }
    
    /**
     * Create styled button
     */
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setPrefHeight(45);
        button.setPrefWidth(120);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setTextFill(Color.WHITE);
        button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        );
        
        // Hover effects
        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: derive(" + color + ", -10%);" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        ));
        
        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-background-radius: 6;" +
            "-fx-cursor: hand;"
        ));
        
        return button;
    }
    
    /**
     * Create styled button without color
     */
    private Button createStyledButton(String text) {
        Button button = new Button(text);
        button.setPrefHeight(45);
        return button;
    }
    
    /**
     * Handle login button click
     */
    private void handleLogin(String username, String password, ProgressIndicator progress, Label status) {
        if (username.trim().isEmpty() || password.isEmpty()) {
            showStatus(status, "Please enter both username and password", true);
            return;
        }
        
        progress.setVisible(true);
        status.setVisible(false);
        
        // Connect to server and attempt login
        NetworkClient networkClient = new NetworkClient();
        
        CompletableFuture.supplyAsync(() -> {
            if (!networkClient.connect()) {
                throw new RuntimeException("Failed to connect to server");
            }
            return networkClient;
        }).thenCompose(client -> client.login(username, password))
        .whenComplete((response, throwable) -> {
            Platform.runLater(() -> {
                progress.setVisible(false);
                
                if (throwable != null) {
                    showStatus(status, "Connection error: " + throwable.getMessage(), true);
                    networkClient.disconnect();
                    return;
                }
                
                if (response.isSuccess()) {
                    // Save credentials if remember me is checked
                    if (rememberMeCheckBox != null && rememberMeCheckBox.isSelected()) {
                        try {
                            boolean autoLogin = autoLoginCheckBox != null && autoLoginCheckBox.isSelected();
                            loginStorage.saveCredentials(username, password, true, autoLogin);
                            logger.info("Saved login credentials for user: {}", username);
                        } catch (Exception e) {
                            logger.warn("Failed to save login credentials", e);
                        }
                    }
                    
                    if (response.requiresTwoFactor()) {
                        showTwoFactorDialog(response.getUserId(), networkClient, username);
                    } else {
                        showChatScene(username);
                        networkClient.disconnect(); // For now, disconnect after login
                    }
                } else {
                    showStatus(status, response.getMessage(), true);
                    networkClient.disconnect();
                }
            });
        });
    }
    
    /**
     * Handle register button click with full name and validation
     */
    private void handleRegister(String fullName, String username, String password, String confirmPassword, ProgressIndicator progress, Label status) {
        // Validate input fields
        if (fullName.trim().isEmpty()) {
            showStatus(status, "Please enter your full name", true);
            return;
        }
        
        if (username.trim().isEmpty() || password.isEmpty()) {
            showStatus(status, "Please enter both username and password", true);
            return;
        }
        
        // Username validation - cannot be just numbers
        if (username.matches("^\\d+$")) {
            showStatus(status, "Username cannot be only numbers", true);
            return;
        }
        
        // Username should have at least 3 characters
        if (username.length() < 3) {
            showStatus(status, "Username must be at least 3 characters", true);
            return;
        }
        
        // Password confirmation check
        if (!password.equals(confirmPassword)) {
            showStatus(status, "Passwords do not match", true);
            return;
        }
        
        // Password strength check
        if (password.length() < 6) {
            showStatus(status, "Password must be at least 6 characters", true);
            return;
        }
        
        progress.setVisible(true);
        status.setVisible(false);
        
        // Connect to server and attempt registration
        NetworkClient networkClient = new NetworkClient();
        
        CompletableFuture.supplyAsync(() -> {
            if (!networkClient.connect()) {
                throw new RuntimeException("Failed to connect to server");
            }
            return networkClient;
        }).thenCompose(client -> {
            // Generate email from username for demo purposes
            String email = username + "@example.com";
            return client.register(username, fullName, password, email);
        })
        .whenComplete((response, throwable) -> {
            Platform.runLater(() -> {
                progress.setVisible(false);
                
                if (throwable != null) {
                    showStatus(status, "Connection error: " + throwable.getMessage(), true);
                    networkClient.disconnect();
                    return;
                }
                
                if (response.isSuccess()) {
                    showStatus(status, "Registration successful! Please login.", false);
                    // Switch to login tab after successful registration
                    Platform.runLater(() -> loginTabPane.getSelectionModel().select(0)); // Select first tab (Login)
                    networkClient.disconnect();
                } else {
                    showStatus(status, response.getMessage(), true);
                    networkClient.disconnect();
                }
            });
        });
    }
    
    /**
     * Show status message
     */
    private void showStatus(Label statusLabel, String message, boolean isError) {
        statusLabel.setText(message);
        statusLabel.setTextFill(isError ? Color.web("#ff4d4f") : Color.web("#52c41a"));
        statusLabel.setVisible(true);
    }
    
    /**
     * Switch to chat scene
     */
    public void showChatScene(String username) {
        if (chatScene == null) {
            createChatScene(username);
        }
        primaryStage.setScene(chatScene);
    }
    
    /**
     * Create the main chat scene
     */
    private void createChatScene(String username) {
        chatController = new ChatController(username, this);
        chatScene = chatController.createChatScene();
    }
    
    /**
     * Return to login scene
     */
    public void showLoginScene() {
        primaryStage.setScene(loginScene);
        if (chatController != null) {
            chatController.disconnect();
            chatController = null;
        }
        chatScene = null;
    }
    
    /**
     * Show two-factor authentication dialog
     */
    private void showTwoFactorDialog(String userId, NetworkClient networkClient, String username) {
        Dialog<String> dialog = new Dialog<>();
        dialog.setTitle("Two-Factor Authentication");
        dialog.setHeaderText("Enter your 2FA code");
        
        // Set the button types
        ButtonType loginButtonType = new ButtonType("Verify", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(loginButtonType, ButtonType.CANCEL);
        
        // Create the content
        VBox content = new VBox(10);
        content.setPadding(new Insets(20));
        
        TextField codeField = new TextField();
        codeField.setPromptText("Enter 2FA code");
        codeField.setPrefWidth(200);
        
        Label statusLabel = new Label();
        statusLabel.setVisible(false);
        
        content.getChildren().addAll(
            new Label("Please enter your two-factor authentication code:"),
            codeField,
            statusLabel
        );
        
        dialog.getDialogPane().setContent(content);
        
        // Convert the result when verify button is clicked
        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == loginButtonType) {
                return codeField.getText();
            }
            return null;
        });
        
        // Handle the result
        dialog.showAndWait().ifPresent(code -> {
            if (code != null && !code.trim().isEmpty()) {
                networkClient.sendTwoFactorCode(userId, code.trim())
                    .whenComplete((response, throwable) -> {
                        Platform.runLater(() -> {
                            if (throwable != null) {
                                showAlert("Error", "Connection error: " + throwable.getMessage(), Alert.AlertType.ERROR);
                                networkClient.disconnect();
                                return;
                            }
                            
                            if (response.isSuccess()) {
                                showChatScene(username);
                                networkClient.disconnect(); // For now, disconnect after login
                            } else {
                                showAlert("2FA Failed", response.getMessage(), Alert.AlertType.ERROR);
                                networkClient.disconnect();
                            }
                        });
                    });
            }
        });
        
        // If dialog is cancelled, disconnect
        if (dialog.getResult() == null) {
            networkClient.disconnect();
        }
    }
    
    /**
     * Show alert dialog
     */
    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    /**
     * Load saved credentials and populate the login form if remember me was enabled
     */
    private void loadSavedCredentials() {
        try {
            LoginStorage.SavedCredentials credentials = loginStorage.getSavedCredentials();
            if (credentials != null && credentials.shouldRememberLogin()) {
                Platform.runLater(() -> {
                    if (usernameField != null) {
                        usernameField.setText(credentials.getUsername());
                    }
                    if (passwordField != null) {
                        passwordField.setText(credentials.getPassword());
                    }
                    if (rememberMeCheckBox != null) {
                        rememberMeCheckBox.setSelected(true);
                    }
                    if (autoLoginCheckBox != null) {
                        autoLoginCheckBox.setSelected(credentials.shouldAutoLogin());
                    }
                });
                
                logger.info("Loaded saved credentials for user: {}", credentials.getUsername());
            }
        } catch (Exception e) {
            logger.warn("Failed to load saved credentials", e);
        }
    }
    
    /**
     * Attempt automatic login if auto-login is enabled
     */
    private void tryAutoLogin() {
        try {
            LoginStorage.SavedCredentials credentials = loginStorage.getSavedCredentials();
            if (credentials != null && credentials.shouldAutoLogin() && 
                credentials.getUsername() != null && !credentials.getUsername().trim().isEmpty() &&
                credentials.getPassword() != null && !credentials.getPassword().trim().isEmpty()) {
                
                logger.info("Attempting auto-login for user: {}", credentials.getUsername());
                Platform.runLater(() -> {
                    // Use the existing handleLogin method
                    if (usernameField != null && passwordField != null) {
                        usernameField.setText(credentials.getUsername());
                        passwordField.setText(credentials.getPassword());
                        
                        // Find the progress indicator and status label from the scene
                        ProgressIndicator progress = findProgressIndicator();
                        Label status = findStatusLabel();
                        
                        if (progress != null && status != null) {
                            handleLogin(credentials.getUsername(), credentials.getPassword(), progress, status);
                        }
                    }
                });
            }
        } catch (Exception e) {
            logger.warn("Auto-login failed", e);
        }
    }
    
    /**
     * Find the progress indicator in the login scene
     */
    private ProgressIndicator findProgressIndicator() {
        if (loginScene != null && loginScene.getRoot() instanceof VBox) {
            return findNodeByType(loginScene.getRoot(), ProgressIndicator.class);
        }
        return null;
    }
    
    /**
     * Find the status label in the login scene
     */
    private Label findStatusLabel() {
        if (loginScene != null && loginScene.getRoot() instanceof VBox) {
            return findNodeByType(loginScene.getRoot(), Label.class);
        }
        return null;
    }
    
    /**
     * Recursively find a node of specific type in the scene graph
     */
    @SuppressWarnings("unchecked")
    private <T> T findNodeByType(javafx.scene.Node node, Class<T> type) {
        if (type.isInstance(node)) {
            return (T) node;
        }
        
        if (node instanceof javafx.scene.Parent) {
            for (javafx.scene.Node child : ((javafx.scene.Parent) node).getChildrenUnmodifiable()) {
                T result = findNodeByType(child, type);
                if (result != null) {
                    return result;
                }
            }
        }
        
        return null;
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
