package com.chatapp.client;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Controller for the main chat interface
 */
public class ChatController {
    private static final Logger logger = LoggerFactory.getLogger(ChatController.class);
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    
    private final String username;
    private final ChatClientApp app;
    private final UserColorManager colorManager;
    
    // UI Components
    private ListView<String> roomListView;
    private ListView<String> userListView;
    private VBox chatArea;
    private ScrollPane chatScrollPane;
    private TextField messageField;
    private Button sendButton;
    private Label roomTitleLabel;
    private Label userCountLabel;
    
    // Current state
    private String currentRoom = "General";
    private List<String> chatHistory;
    private NetworkClient networkClient;
    
    public ChatController(String username, ChatClientApp app) {
        this.username = username;
        this.app = app;
        this.colorManager = UserColorManager.getInstance();
        this.chatHistory = new ArrayList<>();
        
        // TODO: Initialize network client
        // this.networkClient = new NetworkClient();
    }
    
    /**
     * Create the main chat scene
     */
    public Scene createChatScene() {
        BorderPane mainLayout = new BorderPane();
        mainLayout.getStyleClass().add("main-layout");
        
        // Create top bar
        HBox topBar = createTopBar();
        mainLayout.setTop(topBar);
        
        // Create left sidebar (rooms)
        VBox leftSidebar = createLeftSidebar();
        mainLayout.setLeft(leftSidebar);
        
        // Create center chat area
        VBox centerArea = createCenterArea();
        mainLayout.setCenter(centerArea);
        
        // Create right sidebar (users)
        VBox rightSidebar = createRightSidebar();
        mainLayout.setRight(rightSidebar);
        
        Scene scene = new Scene(mainLayout, 1400, 900);
        
        // Add some sample data
        initializeSampleData();
        
        return scene;
    }
    
    /**
     * Create the top navigation bar
     */
    private HBox createTopBar() {
        HBox topBar = new HBox();
        topBar.setPadding(new Insets(10, 20, 10, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setSpacing(20);
        topBar.getStyleClass().add("top-bar");
        
        // App title
        Label titleLabel = new Label("ChatApp");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setTextFill(Color.WHITE);
        
        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        // User info
        Label userLabel = new Label("Welcome, " + username);
        userLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 16));
        userLabel.setTextFill(Color.WHITE);
        
        // Settings button
        Button settingsButton = new Button("⚙");
        settingsButton.setFont(Font.font("Arial", 16));
        settingsButton.getStyleClass().add("settings-button");
        settingsButton.setOnAction(e -> showSettingsDialog());
        
        // Logout button
        Button logoutButton = new Button("Logout");
        logoutButton.setFont(Font.font("Arial", 14));
        logoutButton.getStyleClass().add("logout-button");
        logoutButton.setOnAction(e -> logout());
        
        topBar.getChildren().addAll(titleLabel, spacer, userLabel, settingsButton, logoutButton);
        
        return topBar;
    }
    
    /**
     * Create the left sidebar with room list
     */
    private VBox createLeftSidebar() {
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(300);
        sidebar.getStyleClass().add("sidebar");
        
        // Rooms header
        HBox roomsHeader = new HBox();
        roomsHeader.setAlignment(Pos.CENTER_LEFT);
        roomsHeader.setSpacing(10);
        
        Label roomsLabel = new Label("Rooms");
        roomsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        roomsLabel.setTextFill(Color.web("#f8f8f2"));
        
        Button newRoomButton = new Button("+");
        newRoomButton.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        newRoomButton.getStyleClass().add("new-room-button");
        newRoomButton.setOnAction(e -> showCreateRoomDialog());
        
        roomsHeader.getChildren().addAll(roomsLabel, newRoomButton);
        
        // Room list
        roomListView = new ListView<>();
        roomListView.setPrefHeight(300);
        roomListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                switchRoom(newVal);
            }
        });
        
        // Style the room list
        roomListView.getStyleClass().add("room-list-view");
        
        sidebar.getChildren().addAll(roomsHeader, roomListView);
        
        return sidebar;
    }
    
    /**
     * Create the center chat area
     */
    private VBox createCenterArea() {
        VBox centerArea = new VBox();
        
        // Chat header
        HBox chatHeader = new HBox();
        chatHeader.setPadding(new Insets(15, 20, 15, 20));
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setSpacing(10);
        chatHeader.getStyleClass().add("chat-header");
        
        roomTitleLabel = new Label("# " + currentRoom);
        roomTitleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        roomTitleLabel.setTextFill(Color.web("#f8f8f2"));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        userCountLabel = new Label("5 members");
        userCountLabel.setFont(Font.font("Arial", 14));
        userCountLabel.setTextFill(Color.web("#a0aec0"));
        
        chatHeader.getChildren().addAll(roomTitleLabel, spacer, userCountLabel);
        
        // Chat messages area
        chatArea = new VBox(5);
        chatArea.setPadding(new Insets(20));
        chatArea.getStyleClass().add("chat-area");
        
        chatScrollPane = new ScrollPane(chatArea);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        chatScrollPane.getStyleClass().add("chat-scroll-pane");
        
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);
        
        // Message input area
        HBox messageInputArea = createMessageInputArea();
        
        centerArea.getChildren().addAll(chatHeader, chatScrollPane, messageInputArea);
        
        return centerArea;
    }
    
    /**
     * Create the message input area
     */
    private HBox createMessageInputArea() {
        HBox inputArea = new HBox(10);
        inputArea.setPadding(new Insets(15, 20, 15, 20));
        inputArea.setAlignment(Pos.CENTER);
        inputArea.getStyleClass().add("message-input-area");
        
        messageField = new TextField();
        messageField.setPromptText("Type your message...");
        messageField.setPrefHeight(40);
        messageField.setFont(Font.font("Arial", 14));
        messageField.getStyleClass().add("message-input-field");
        
        HBox.setHgrow(messageField, Priority.ALWAYS);
        
        sendButton = new Button("Send");
        sendButton.setPrefHeight(40);
        sendButton.setPrefWidth(80);
        sendButton.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        sendButton.setTextFill(Color.WHITE);
        sendButton.getStyleClass().add("send-button");
        
        // Button actions
        sendButton.setOnAction(e -> sendMessage());
        messageField.setOnAction(e -> sendMessage());
        
        inputArea.getChildren().addAll(messageField, sendButton);
        
        return inputArea;
    }
    
    /**
     * Create the right sidebar with user list and status indicators
     */
    private VBox createRightSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(300);
        sidebar.getStyleClass().add("chat-sidebar");
        
        // Users header
        HBox usersHeader = new HBox();
        usersHeader.setAlignment(Pos.CENTER_LEFT);
        usersHeader.setSpacing(10);
        
        Label usersLabel = new Label("Online Users");
        usersLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        usersLabel.setTextFill(Color.web("#ffffff"));
        
        // User count
        userCountLabel = new Label("3 online");
        userCountLabel.setFont(Font.font("Arial", 12));
        userCountLabel.setTextFill(Color.web("#a0a0a0"));
        
        usersHeader.getChildren().addAll(usersLabel, userCountLabel);
        
        // User list with custom cell factory for status indicators
        userListView = new ListView<>();
        userListView.setPrefHeight(500);
        userListView.setCellFactory(listView -> new ListCell<String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    HBox userItem = createUserListItem(item, true); // true = online
                    setGraphic(userItem);
                    setText(null);
                }
            }
        });
        
        sidebar.getChildren().addAll(usersHeader, userListView);
        
        return sidebar;
    }
    
    /**
     * Create a user list item with status indicator
     */
    private HBox createUserListItem(String username, boolean isOnline) {
        HBox userItem = new HBox(12);
        userItem.setAlignment(Pos.CENTER_LEFT);
        userItem.setPadding(new Insets(8));
        
        // Status indicator (green circle for online)
        javafx.scene.shape.Circle statusCircle = new javafx.scene.shape.Circle(6);
        statusCircle.setFill(isOnline ? Color.web("#10b981") : Color.web("#6b7280"));
        statusCircle.setStroke(Color.web("#1e1e1e"));
        statusCircle.setStrokeWidth(2);
        
        // Username label with user-specific color
        Label usernameLabel = new Label(username);
        usernameLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        
        // Apply user color
        String userColor = colorManager.getUserColor(username);
        usernameLabel.setTextFill(Color.web(userColor));
        
        userItem.getChildren().addAll(statusCircle, usernameLabel);
        
        return userItem;
    }
    
    /**
     * Initialize sample data with Bangladeshi names
     */
    private void initializeSampleData() {
        // Sample rooms
        roomListView.getItems().addAll("General", "Technology", "Random", "Gaming");
        roomListView.getSelectionModel().select("General");
        
        // Sample users
        userListView.getItems().addAll("Alice", "Bob", "Charlie", "Diana", username);
        
        // Sample messages
        addMessageToChat("Alice", "Hello everyone! 👋", "10:30", false);
        addMessageToChat("Bob", "Hey Alice! How's everyone doing?", "10:32", false);
        addMessageToChat("Charlie", "Great! Just working on some code", "10:35", false);
        addMessageToChat("System", "Diana joined the room", "10:40", true);
    }
    
    /**
     * Add a message to the chat area
     */
    private void addMessageToChat(String sender, String message, String time, boolean isSystemMessage) {
        Platform.runLater(() -> {
            VBox messageContainer = new VBox(2);
            messageContainer.setPadding(new Insets(5, 0, 5, 0));
            
            if (isSystemMessage) {
                // System message styling
                Label systemLabel = new Label(message);
                systemLabel.setFont(Font.font("Arial", 12));
                systemLabel.setTextFill(Color.web("#999"));
                systemLabel.setAlignment(Pos.CENTER);
                messageContainer.getChildren().add(systemLabel);
                messageContainer.setAlignment(Pos.CENTER);
            } else {
                // Regular message styling
                HBox messageHeader = new HBox(5);
                messageHeader.setAlignment(Pos.BASELINE_LEFT);
                
                Label senderLabel = new Label(sender);
                senderLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                
                // Use UserColorManager for consistent user colors
                String userColor = colorManager.getUserColor(sender);
                senderLabel.setTextFill(Color.web(userColor));
                
                Label timeLabel = new Label(time);
                timeLabel.setFont(Font.font("Arial", 12));
                timeLabel.setTextFill(Color.web("#999"));
                
                messageHeader.getChildren().addAll(senderLabel, timeLabel);
                
                Text messageText = new Text(message);
                messageText.setFont(Font.font("Arial", 14));
                messageText.setFill(Color.web("#333"));
                messageText.setWrappingWidth(400);
                
                TextFlow messageFlow = new TextFlow(messageText);
                
                messageContainer.getChildren().addAll(messageHeader, messageFlow);
            }
            
            chatArea.getChildren().add(messageContainer);
            
            // Auto-scroll to bottom
            Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
        });
    }
    
    /**
     * Send a message
     */
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            String currentTime = LocalDateTime.now().format(TIME_FORMATTER);
            String formattedMessage = String.format("[%s] %s: %s", currentTime, username, message);
            
            // Add to chat history
            chatHistory.add(formattedMessage);
            
            addMessageToChat(username, message, currentTime, false);
            messageField.clear();
            
            // TODO: Send message to server
            logger.info("Sending message: {}", message);
        }
    }
    
    /**
     * Switch to a different room
     */
    private void switchRoom(String roomName) {
        currentRoom = roomName;
        roomTitleLabel.setText("# " + roomName);
        
        // Clear current chat
        chatArea.getChildren().clear();
        
        // TODO: Load room messages from server
        // For now, add a sample message and show chat history
        addMessageToChat("System", "You joined " + roomName, 
            LocalDateTime.now().format(TIME_FORMATTER), true);
        
        // Add room join message to chat history
        String joinMessage = String.format("[%s] System: You joined %s", 
            LocalDateTime.now().format(TIME_FORMATTER), roomName);
        chatHistory.add(joinMessage);
        
        logger.info("Switched to room: {} (Total messages in history: {})", roomName, chatHistory.size());
    }
    
    /**
     * Show settings dialog
     */
    private void showSettingsDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Settings");
        alert.setHeaderText("Application Settings");
        alert.setContentText("Settings functionality will be implemented in future versions.");
        alert.showAndWait();
    }
    
    /**
     * Show create room dialog
     */
    private void showCreateRoomDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create New Room");
        dialog.setHeaderText("Create a new chat room");
        dialog.setContentText("Room name:");
        
        dialog.showAndWait().ifPresent(roomName -> {
            if (!roomName.trim().isEmpty() && !roomListView.getItems().contains(roomName)) {
                roomListView.getItems().add(roomName);
                roomListView.getSelectionModel().select(roomName);
                logger.info("Created new room: {}", roomName);
            }
        });
    }
    
    /**
     * Logout and return to login screen
     */
    private void logout() {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Logout");
        alert.setHeaderText("Are you sure you want to logout?");
        alert.setContentText("You will be disconnected from all chat rooms.");
        
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                disconnect();
                app.showLoginScene();
            }
        });
    }
    
    /**
     * Disconnect from server
     */
    public void disconnect() {
        if (networkClient != null) {
            // TODO: Implement network disconnection
            logger.info("Disconnected from server");
        }
    }
}
