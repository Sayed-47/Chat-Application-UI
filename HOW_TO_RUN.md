# ChatApp - How to Run

## 🚀 Quick Start

### Method 1: Using Batch Files (Recommended)

1. **Double-click `restart-chatapp.bat`** - This will kill any existing ChatApp processes and restart the application
2. **Double-click `start-chatapp.bat`** - This will start the application normally
3. **Double-click `kill-chatapp.bat`** - This will kill all ChatApp processes

### Method 2: Manual Commands

Open two Command Prompt windows:

**Terminal 1 (Server):**
```batch
cd "d:\Code\Projects\cHAT APPLICATION"
mvn exec:java -Dexec.mainClass=com.chatapp.server.ChatServer
```

**Terminal 2 (Client):**
```batch
cd "d:\Code\Projects\cHAT APPLICATION"
mvn javafx:run
```

## 📝 Available Batch Files

| File | Description |
|------|-------------|
| `start-chatapp.bat` | Start server and client |
| `restart-chatapp.bat` | **Kill existing processes and restart** |
| `kill-chatapp.bat` | Kill all ChatApp processes |
| `start-server.bat` | Start server only |
| `start-client.bat` | Start client only |
| `create-shortcuts.bat` | Create desktop shortcuts |
| `start-chatapp-alt.bat` | Alternative launcher with error checking |

## 🛠️ Prerequisites

### Required:
- **Java 11 or higher** - Download from https://adoptium.net/
- **Maven** - Download from https://maven.apache.org/download.cgi

### Setup Maven:
1. Download Maven
2. Extract to a folder (e.g., `C:\Program Files\Apache\Maven`)
3. Add Maven's `bin` directory to your PATH environment variable
4. Restart Command Prompt/PowerShell

## 🔄 How to Restart the Application

### Option 1: Use the Restart Batch File
```batch
# Double-click this file or run:
restart-chatapp.bat
```

### Option 2: Kill and Start Manually
```batch
# Kill existing processes
kill-chatapp.bat

# Start the application
start-chatapp.bat
```

### Option 3: Task Manager
1. Open Task Manager (Ctrl+Shift+Esc)
2. End all `java.exe` processes related to ChatApp
3. Run `start-chatapp.bat`

## 🎯 Application Features

- **Dark Theme**: Fully dark UI across all components
- **Registration**: Full name, username, email, password
- **User Validation**: Username cannot be only numbers
- **Auto-Login Switch**: Automatically switches to login tab after registration
- **User Status**: Green circles for online users
- **Bangladeshi Names**: Sample users with Bangladeshi names
- **Modern UI**: Professional messaging app appearance

## 🐛 Troubleshooting

### Maven Not Found
```
Error: 'mvn' is not recognized
```
**Solution**: Install Maven and add to PATH

### Java Not Found
```
Error: 'java' is not recognized
```
**Solution**: Install Java 11+ and add to PATH

### Port Already in Use
```
Error: Address already in use
```
**Solution**: Run `kill-chatapp.bat` first

### JavaFX Runtime Issues
```
Error: JavaFX runtime components are missing
```
**Solution**: The project includes JavaFX dependencies, should work automatically

## 🚦 Usage Flow

1. **First Time**: Run `start-chatapp.bat`
2. **Register**: Create account with full name, username, password
3. **Login**: Use your credentials to log in
4. **Chat**: Start messaging!
5. **Restart**: Use `restart-chatapp.bat` anytime

## 📋 Desktop Shortcuts

Run `create-shortcuts.bat` to create desktop shortcuts for easy access:
- Start ChatApp.bat
- Restart ChatApp.bat
- Kill ChatApp.bat

## 💡 Tips

- **Always use `restart-chatapp.bat`** if you're unsure about existing processes
- **Server must be running** before starting the client
- **Multiple clients** can connect to the same server
- **Registration is required** before you can chat
- **Dark theme** is applied automatically
