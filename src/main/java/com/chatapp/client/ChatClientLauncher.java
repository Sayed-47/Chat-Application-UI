package com.chatapp.client;

/**
 * Launcher class for the JavaFX Chat Client Application
 * This class is needed when running JavaFX applications on the classpath
 */
public class ChatClientLauncher {
    public static void main(String[] args) {
        // Launch the JavaFX application
        ChatClientApp.launch(ChatClientApp.class, args);
    }
}
