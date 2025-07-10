# ChatApp - Modern Java Chat Application

A modern, feature-rich chat application built with JavaFX and Java OOP principles, featuring centralized server architecture and 2-factor authentication security.

## 🚀 Features

### Core Features
- **Multi-user Chat Rooms**: Support for multiple users in different chat rooms
- **Real-time Messaging**: Instant message delivery and updates
- **User Management**: User registration, login, and session management
- **Room Management**: Create, join, and leave chat rooms
- **Modern UI**: Clean, responsive JavaFX interface with contemporary design

### Security Features
- **2-Factor Authentication (2FA)**: TOTP-based authentication using Google Authenticator
- **Password Security**: SHA-256 hashing with salt for secure password storage
- **Session Management**: Secure user sessions and authentication tokens
- **QR Code Generation**: Easy 2FA setup with QR codes

### Technical Features
- **Centralized Server**: Socket-based server architecture for scalability
- **JSON Communication**: Structured client-server communication
- **Thread-Safe Operations**: Concurrent user handling with thread safety
- **Extensible Architecture**: Clean OOP design for easy feature additions

## 🏗️ Architecture

### Project Structure
```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── chatapp/
│   │           ├── client/          # Client-side components
│   │           │   ├── ChatClientApp.java
│   │           │   ├── ChatController.java
│   │           │   └── NetworkClient.java
│   │           ├── server/          # Server-side components
│   │           │   ├── ChatServer.java
│   │           │   └── ClientHandler.java
│   │           ├── model/           # Data models
│   │           │   ├── User.java
│   │           │   ├── ChatRoom.java
│   │           │   └── Message.java
│   │           ├── security/        # Security utilities
│   │           │   ├── PasswordManager.java
│   │           │   └── TwoFactorAuthManager.java
│   │           └── common/          # Shared components
│   │               └── NetworkMessage.java
│   └── resources/
│       ├── styles/
│       │   └── application.css      # UI styling
│       └── icons/                   # Application icons
└── test/                           # Unit tests
```

### Design Patterns Used
- **MVC (Model-View-Controller)**: Separation of concerns in UI
- **Builder Pattern**: User object creation with optional parameters
- **Observer Pattern**: Real-time UI updates
- **Singleton Pattern**: Server configuration management
- **Factory Pattern**: Message creation and handling

## 🛠️ Technologies

- **Java 17**: Modern Java features and performance improvements
- **JavaFX 21**: Rich desktop application framework
- **Maven**: Dependency management and build automation
- **Jackson**: JSON serialization/deserialization
- **SLF4J + Logback**: Comprehensive logging framework
- **ZXing**: QR code generation for 2FA
- **TOTP Library**: Time-based One-Time Password implementation

## 📦 Dependencies

Key dependencies included in `pom.xml`:
- JavaFX Controls, FXML, and Base modules
- Jackson for JSON processing
- Apache Commons Codec for Base32 encoding
- ZXing for QR code generation
- JavaMail for email notifications
- SLF4J and Logback for logging

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6+
- IDE with JavaFX support (IntelliJ IDEA, Eclipse, VS Code)

### Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd "cHAT APPLICATION"
   ```

2. **Install dependencies**
   ```bash
   mvn clean install
   ```

3. **Run the server**
   ```bash
   mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"
   ```

4. **Run the client application**
   ```bash
   mvn javafx:run
   ```

### Alternative Running Methods

**Using Maven JavaFX Plugin:**
```bash
mvn javafx:run
```

**Using Java directly:**
```bash
java --module-path /path/to/javafx/lib --add-modules javafx.controls,javafx.fxml -cp target/classes com.chatapp.client.ChatClientApp
```

## 🔧 Configuration

### Server Configuration
- Default port: 8080
- Maximum concurrent users: 1000
- Message history limit: 1000 messages per room
- Default rooms: General, Technology, Random

### Client Configuration
- Auto-reconnection attempts: 3
- Connection timeout: 30 seconds
- UI refresh rate: 60 FPS
- Message input limit: 500 characters

## 🔒 Security Features

### 2-Factor Authentication Setup
1. Register a new account
2. Scan the QR code with Google Authenticator
3. Enter the 6-digit code to verify setup
4. Use the authenticator code for subsequent logins

### Password Requirements
- Minimum 8 characters
- Must contain uppercase and lowercase letters
- Must contain at least one digit
- Must contain at least one special character

## 🌐 Deployment

### Local Deployment
1. Run the server on your local machine
2. Connect multiple clients to localhost:8080
3. Test with multiple user accounts

### Digital Ocean Deployment
1. Create a Digital Ocean droplet with Java 17
2. Upload the compiled JAR file
3. Configure firewall to allow port 8080
4. Run the server with production settings:
   ```bash
   java -jar chat-server.jar --port=8080 --host=0.0.0.0
   ```

### Docker Deployment (Optional)
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/javafx-chat-application-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 🧪 Testing

### Running Tests
```bash
mvn test
```

### Test Coverage
- Unit tests for all model classes
- Integration tests for server components
- UI tests for JavaFX components
- Security tests for authentication

## 📝 Usage

### For Users
1. **Registration**: Create account with email verification
2. **Login**: Enter credentials and 2FA code
3. **Join Rooms**: Select from available rooms or create new ones
4. **Chat**: Send messages, view online users, and chat history
5. **Settings**: Configure preferences and manage 2FA

### For Developers
1. **Extend Models**: Add new message types or user properties
2. **Custom Rooms**: Implement room-specific features
3. **Plugins**: Create plugins for additional functionality
4. **Themes**: Customize UI with CSS modifications

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch: `git checkout -b feature/new-feature`
3. Commit changes: `git commit -am 'Add new feature'`
4. Push to branch: `git push origin feature/new-feature`
5. Submit a pull request

## 📄 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 👥 Authors

- **Your Name** - *Initial work* - [@yourusername](https://github.com/yourusername)

## 🙏 Acknowledgments

- JavaFX community for excellent documentation
- Spring Boot for architectural inspiration
- Google Authenticator for 2FA standards
- Digital Ocean for deployment guidance

## 📞 Support

For support and questions:
- Create an issue on GitHub
- Email: your.email@example.com
- Documentation: [Project Wiki](https://github.com/yourusername/chatapp/wiki)

---

**Built with ❤️ for Object-Oriented Programming Course**
