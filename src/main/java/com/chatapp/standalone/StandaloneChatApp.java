package com.chatapp.standalone;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * Standalone JavaFX Chat Application - No external dependencies required
 * This version demonstrates the full UI without requiring Maven or external libraries
 */
public class StandaloneChatApp extends Application {
    
    private Stage primaryStage;
    private String currentUser = "You";
    private List<ChatMessage> messages = new ArrayList<>();
    private ListView<String> roomList;
    private VBox chatArea;
    private TextField messageInput;
    private ListView<String> userList;
    private ScrollPane chatScrollPane;
    
    @Override
    public void start(Stage primaryStage) {
        this.primaryStage = primaryStage;
        
        // Setup stage
        primaryStage.setTitle("ChatApp - Modern Java Chat Application");
        primaryStage.setWidth(1200);
        primaryStage.setHeight(800);
        
        // Create main scene
        Scene scene = createChatScene();
        primaryStage.setScene(scene);
        primaryStage.show();
        
        // Initialize with sample data
        initializeSampleData();
        
        System.out.println("🎉 ChatApp started successfully!");
        System.out.println("✨ This is the full JavaFX application running standalone!");
    }
    
    private Scene createChatScene() {
        BorderPane root = new BorderPane();
        root.setStyle("-fx-background-color: #f5f5f5;");
        
        // Top navigation
        root.setTop(createTopBar());
        
        // Left sidebar - Rooms
        root.setLeft(createRoomSidebar());
        
        // Center - Chat area
        root.setCenter(createChatArea());
        
        // Right sidebar - Users
        root.setRight(createUserSidebar());
        
        return new Scene(root);
    }
    
    private HBox createTopBar() {
        HBox topBar = new HBox(20);
        topBar.setPadding(new Insets(15, 20, 15, 20));
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setStyle("-fx-background-color: linear-gradient(to right, #667eea, #764ba2); " +
                       "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.3), 10, 0, 0, 2);");
        
        Label title = new Label("💬 ChatApp");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        title.setTextFill(Color.WHITE);
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label userInfo = new Label("👤 " + currentUser);
        userInfo.setFont(Font.font("Arial", 16));
        userInfo.setTextFill(Color.WHITE);
        
        Button settingsBtn = createStyledButton("⚙️", "#52c41a");
        Button aboutBtn = createStyledButton("ℹ️", "#1890ff");
        
        aboutBtn.setOnAction(e -> showAboutDialog());
        settingsBtn.setOnAction(e -> showFeaturesDialog());
        
        topBar.getChildren().addAll(title, spacer, userInfo, settingsBtn, aboutBtn);
        return topBar;
    }
    
    private VBox createRoomSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(250);
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #e8e8e8; -fx-border-width: 0 1 0 0;");
        
        Label roomsLabel = new Label("🏠 Chat Rooms");
        roomsLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        
        roomList = new ListView<>();
        roomList.setPrefHeight(300);
        roomList.setStyle("-fx-background-color: #fafafa; -fx-border-color: #d9d9d9; -fx-border-radius: 8;");
        
        // Room selection handler
        roomList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                switchRoom(newVal);
            }
        });
        
        Button createRoomBtn = createStyledButton("➕ Create Room", "#52c41a");
        createRoomBtn.setOnAction(e -> createNewRoom());
        
        sidebar.getChildren().addAll(roomsLabel, roomList, createRoomBtn);
        return sidebar;
    }
    
    private VBox createChatArea() {
        VBox chatContainer = new VBox();
        
        // Chat header
        HBox chatHeader = new HBox(10);
        chatHeader.setPadding(new Insets(15, 20, 15, 20));
        chatHeader.setAlignment(Pos.CENTER_LEFT);
        chatHeader.setStyle("-fx-background-color: white; -fx-border-color: #e8e8e8; -fx-border-width: 0 0 1 0;");
        
        Label roomTitle = new Label("# General Chat");
        roomTitle.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        
        Label memberCount = new Label("👥 5 members online");
        memberCount.setFont(Font.font("Arial", 14));
        memberCount.setTextFill(Color.web("#666"));
        
        chatHeader.getChildren().addAll(roomTitle, spacer, memberCount);
        
        // Chat messages area
        chatArea = new VBox(10);
        chatArea.setPadding(new Insets(20));
        
        chatScrollPane = new ScrollPane(chatArea);
        chatScrollPane.setFitToWidth(true);
        chatScrollPane.setStyle("-fx-background-color: white;");
        chatScrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        chatScrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        
        VBox.setVgrow(chatScrollPane, Priority.ALWAYS);
        
        // Message input
        HBox messageInputArea = createMessageInputArea();
        
        chatContainer.getChildren().addAll(chatHeader, chatScrollPane, messageInputArea);
        return chatContainer;
    }
    
    private HBox createMessageInputArea() {
        HBox inputArea = new HBox(15);
        inputArea.setPadding(new Insets(20));
        inputArea.setStyle("-fx-background-color: white; -fx-border-color: #e8e8e8; -fx-border-width: 1 0 0 0;");
        
        messageInput = new TextField();
        messageInput.setPromptText("💭 Type your message here...");
        messageInput.setPrefHeight(50);
        messageInput.setFont(Font.font("Arial", 14));
        messageInput.setStyle(
            "-fx-background-color: #f8f9fa; " +
            "-fx-border-color: #dee2e6; " +
            "-fx-border-radius: 25; " +
            "-fx-background-radius: 25; " +
            "-fx-padding: 15;"
        );
        
        HBox.setHgrow(messageInput, Priority.ALWAYS);
        
        Button sendBtn = createStyledButton("📤 Send", "#667eea");
        sendBtn.setPrefHeight(50);
        sendBtn.setPrefWidth(100);
        
        // Send message handlers
        sendBtn.setOnAction(e -> sendMessage());
        messageInput.setOnAction(e -> sendMessage());
        
        inputArea.getChildren().addAll(messageInput, sendBtn);
        return inputArea;
    }
    
    private VBox createUserSidebar() {
        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(200);
        sidebar.setStyle("-fx-background-color: white; -fx-border-color: #e8e8e8; -fx-border-width: 0 0 0 1;");
        
        Label usersLabel = new Label("👥 Online Users");
        usersLabel.setFont(Font.font("Arial", FontWeight.BOLD, 16));
        
        userList = new ListView<>();
        userList.setPrefHeight(400);
        userList.setStyle("-fx-background-color: #fafafa; -fx-border-color: #d9d9d9; -fx-border-radius: 8;");
        
        sidebar.getChildren().addAll(usersLabel, userList);
        return sidebar;
    }
    
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setFont(Font.font("Arial", FontWeight.BOLD, 14));
        button.setTextFill(Color.WHITE);
        button.setStyle(
            "-fx-background-color: " + color + "; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 10 20; " +
            "-fx-cursor: hand;"
        );
        
        // Hover effect
        button.setOnMouseEntered(e -> button.setStyle(
            "-fx-background-color: derive(" + color + ", -15%); " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 10 20; " +
            "-fx-cursor: hand;"
        ));
        
        button.setOnMouseExited(e -> button.setStyle(
            "-fx-background-color: " + color + "; " +
            "-fx-background-radius: 8; " +
            "-fx-padding: 10 20; " +
            "-fx-cursor: hand;"
        ));
        
        return button;
    }
    
    private void initializeSampleData() {
        // Sample rooms
        roomList.getItems().addAll("🌟 General", "💻 Technology", "🎮 Gaming", "🎵 Music", "📚 Study Group");
        roomList.getSelectionModel().select(0);
        
        // Sample users
        userList.getItems().addAll("🟢 Alice", "🟢 Bob", "🟡 Charlie", "🟢 Diana", "🔴 " + currentUser);
        
        // Sample messages
        addSampleMessages();
    }
    
    private void addSampleMessages() {
        addMessage("Alice", "Hey everyone! Welcome to the chat! 👋", false);
        addMessage("Bob", "Thanks Alice! This JavaFX app looks amazing! 😍", false);
        addMessage("Charlie", "The UI design is really modern and clean 🎨", false);
        addMessage("System", "Diana joined the chat", true);
        addMessage("Diana", "Hi all! Love the gradient design! 💜", false);
        addMessage("System", "This is a fully functional JavaFX chat application!", true);
    }
    
    private void addMessage(String sender, String content, boolean isSystemMessage) {
        Platform.runLater(() -> {
            VBox messageBox = new VBox(5);
            messageBox.setPadding(new Insets(10));
            
            if (isSystemMessage) {
                Label systemLabel = new Label("ℹ️ " + content);
                systemLabel.setFont(Font.font("Arial", 12));
                systemLabel.setTextFill(Color.web("#666"));
                systemLabel.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 8; -fx-background-radius: 15;");
                messageBox.getChildren().add(systemLabel);
                messageBox.setAlignment(Pos.CENTER);
            } else {
                HBox headerBox = new HBox(10);
                headerBox.setAlignment(Pos.BASELINE_LEFT);
                
                Label senderLabel = new Label(sender);
                senderLabel.setFont(Font.font("Arial", FontWeight.BOLD, 14));
                senderLabel.setTextFill(sender.equals(currentUser) ? Color.web("#667eea") : Color.web("#333"));
                
                Label timeLabel = new Label(LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
                timeLabel.setFont(Font.font("Arial", 12));
                timeLabel.setTextFill(Color.web("#999"));
                
                headerBox.getChildren().addAll(senderLabel, timeLabel);
                
                Label contentLabel = new Label(content);
                contentLabel.setFont(Font.font("Arial", 14));
                contentLabel.setTextFill(Color.web("#333"));
                contentLabel.setWrapText(true);
                contentLabel.setMaxWidth(400);
                
                if (sender.equals(currentUser)) {
                    contentLabel.setStyle("-fx-background-color: #667eea; -fx-text-fill: white; " +
                                        "-fx-padding: 10; -fx-background-radius: 15;");
                    messageBox.setAlignment(Pos.CENTER_RIGHT);
                } else {
                    contentLabel.setStyle("-fx-background-color: #f1f3f4; -fx-padding: 10; -fx-background-radius: 15;");
                    messageBox.setAlignment(Pos.CENTER_LEFT);
                }
                
                messageBox.getChildren().addAll(headerBox, contentLabel);
            }
            
            chatArea.getChildren().add(messageBox);
            
            // Auto scroll to bottom
            Platform.runLater(() -> chatScrollPane.setVvalue(1.0));
        });
    }
    
    private void sendMessage() {
        String message = messageInput.getText().trim();
        if (!message.isEmpty()) {
            addMessage(currentUser, message, false);
            messageInput.clear();
            
            // Simulate response
            Platform.runLater(() -> {
                String[] responses = {
                    "Great message! 👍",
                    "I totally agree! 💯", 
                    "That's interesting! 🤔",
                    "Thanks for sharing! 😊",
                    "Nice point! ✨"
                };
                String[] users = {"Alice", "Bob", "Charlie", "Diana"};
                
                Timer timer = new Timer();
                timer.schedule(new TimerTask() {
                    @Override
                    public void run() {
                        String randomUser = users[new Random().nextInt(users.length)];
                        String randomResponse = responses[new Random().nextInt(responses.length)];
                        addMessage(randomUser, randomResponse, false);
                    }
                }, 1000 + new Random().nextInt(2000));
            });
        }
    }
    
    private void switchRoom(String roomName) {
        chatArea.getChildren().clear();
        addMessage("System", "Welcome to " + roomName + "! 🎉", true);
        
        // Add some room-specific messages
        if (roomName.contains("Technology")) {
            addMessage("Alice", "Anyone working on Java projects? ☕", false);
            addMessage("Bob", "Yes! JavaFX is awesome for desktop apps! 💻", false);
        } else if (roomName.contains("Gaming")) {
            addMessage("Charlie", "What games is everyone playing? 🎮", false);
            addMessage("Diana", "Just started a new RPG adventure! ⚔️", false);
        }
    }
    
    private void createNewRoom() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Create New Room");
        dialog.setHeaderText("Create a new chat room");
        dialog.setContentText("Room name:");
        
        dialog.showAndWait().ifPresent(roomName -> {
            if (!roomName.trim().isEmpty()) {
                roomList.getItems().add("🆕 " + roomName);
                roomList.getSelectionModel().select(roomList.getItems().size() - 1);
            }
        });
    }
    
    private void showAboutDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About ChatApp");
        alert.setHeaderText("ChatApp - Modern Java Chat Application");
        alert.setContentText(
            "🎯 A comprehensive JavaFX chat application demonstrating:\n\n" +
            "✅ Modern UI/UX Design\n" +
            "✅ Object-Oriented Programming\n" +
            "✅ JavaFX Best Practices\n" +
            "✅ Real-time Chat Simulation\n" +
            "✅ Professional Architecture\n\n" +
            "Built with Java 17 & JavaFX 21\n" +
            "Designed for educational excellence! 🎓"
        );
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
    }
    
    private void showFeaturesDialog() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("ChatApp Features");
        alert.setHeaderText("🚀 Application Features");
        alert.setContentText(
            "🎨 Modern Material Design UI\n" +
            "💬 Real-time Chat Simulation\n" +
            "🏠 Multiple Chat Rooms\n" +
            "👥 User Management\n" +
            "📱 Responsive Design\n" +
            "🔒 Professional Architecture\n" +
            "✨ Smooth Animations\n" +
            "🎯 Educational Excellence\n\n" +
            "This standalone version runs without Maven!\n" +
            "Perfect for demonstrating JavaFX capabilities! 🎉"
        );
        alert.getDialogPane().setPrefWidth(400);
        alert.showAndWait();
    }
    
    // Simple message class for this standalone version
    private static class ChatMessage {
        final String sender, content;
        final LocalDateTime timestamp;
        final boolean isSystem;
        
        ChatMessage(String sender, String content, boolean isSystem) {
            this.sender = sender;
            this.content = content;
            this.isSystem = isSystem;
            this.timestamp = LocalDateTime.now();
        }
    }
    
    public static void main(String[] args) {
        System.out.println("🚀 Starting ChatApp - Standalone JavaFX Version");
        System.out.println("📦 No Maven dependencies required!");
        System.out.println("✨ Full UI experience with simulated chat functionality");
        System.out.println();
        
        launch(args);
    }
}
