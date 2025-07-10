# ChatApp Local Network Testing Guide

## 🏠 Local WiFi Testing Setup

Your ChatApp is now configured for local network testing! You can test with 2-3 devices on your WiFi network.

## 📋 Quick Setup Steps

### 1. **Start the Server (Main PC)**
```batch
# Option 1: Use the batch script
start-local-server.bat

# Option 2: Use Maven directly
mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"

# Option 3: Use VS Code task
Run > Run Task > "Run Chat Server"
```

### 2. **Find Your WiFi IP Address**
On the server PC, run:
```cmd
ipconfig
```
Look for "IPv4 Address" under your WiFi adapter (usually starts with 192.168.x.x)

### 3. **Connect Other Devices**

**On the same PC (Server):**
```batch
# Connect to localhost
connect-to-server.bat
# When prompted, press Enter (uses localhost)
```

**On other devices (phones, laptops, etc.):**
```batch
# Copy the project to other devices and run:
connect-to-server.bat
# When prompted, enter the server's IP (e.g., 192.168.1.100)
```

## 🔧 Configuration Files

### Server Configuration (`server.properties`)
```properties
server.host=0.0.0.0      # Binds to all network interfaces
server.port=8080         # Standard port
environment=development  # Development mode
max.connections=10       # Good for testing
```

### Client Configuration (`client.properties`)
```properties
server.host=192.168.1.100  # Server's WiFi IP
server.port=8080           # Server port
connection.timeout=30000   # 30 second timeout
auto.reconnect=true        # Auto-reconnect on disconnect
remember.login=true        # Remember last username
```

## 🧪 Testing Scenarios

### Scenario 1: Same PC Testing
- Server: `localhost:8080`
- Client: `localhost:8080`
- Perfect for initial testing

### Scenario 2: Multiple Devices on WiFi
- Server PC: `192.168.1.100:8080` (your actual IP)
- Laptop: Connect to `192.168.1.100:8080`
- Phone: Connect to `192.168.1.100:8080`
- Tablet: Connect to `192.168.1.100:8080`

### Scenario 3: Different WiFi Networks (Advanced)
- Requires port forwarding on router
- External clients connect using your public IP

## 📱 Device-Specific Instructions

### Windows PC/Laptop
1. Install Java 17+
2. Install Maven
3. Copy the ChatApp project
4. Run `connect-to-server.bat`
5. Enter server IP when prompted

### Android (Using Termux)
```bash
# Install Java and Maven in Termux
pkg install openjdk-17 maven

# Copy project files
# Build and run
mvn javafx:run
```

### macOS/Linux
```bash
# Ensure Java 17+ and Maven are installed
java --version
mvn --version

# Run the client
mvn javafx:run
```

## 🔍 Troubleshooting

### Connection Issues
```bash
# Test server connectivity
java -cp target/classes com.chatapp.utils.HealthCheck <SERVER_IP> 8080

# Example:
java -cp target/classes com.chatapp.utils.HealthCheck 192.168.1.100 8080
```

### Common Problems & Solutions

**❌ "Connection refused"**
- ✅ Check if server is running
- ✅ Verify IP address is correct
- ✅ Ensure both devices on same WiFi

**❌ "Host unreachable"**
- ✅ Check Windows Firewall settings
- ✅ Allow Java through firewall
- ✅ Verify network connectivity

**❌ "Port already in use"**
- ✅ Close existing server instance
- ✅ Use different port (change in both server and client)

**❌ "JavaFX runtime not found"**
- ✅ Ensure JavaFX modules are on classpath
- ✅ Use Java 17+ with JavaFX included

### Windows Firewall Configuration
1. Go to **Windows Defender Firewall**
2. Click **Allow an app through firewall**
3. Click **Allow another app** → **Browse**
4. Navigate to Java: `C:\\Program Files\\Java\\jdk-17\\bin\\java.exe`
5. Check both **Private** and **Public** networks

### Finding Your IP Address
```cmd
# Windows
ipconfig

# macOS/Linux
ifconfig
ip addr show
```

## 🎯 Testing Checklist

- [ ] Server starts successfully
- [ ] Server displays correct WiFi IP
- [ ] Local client connects to localhost
- [ ] Remote client connects to WiFi IP
- [ ] User registration works
- [ ] User login works
- [ ] Multiple users can connect simultaneously
- [ ] Users can see each other online
- [ ] Chat messages work between users

## 📊 Monitoring

### Server Output
The server will show:
```
✅ Server started successfully
🌐 Host: 0.0.0.0
🔌 Port: 8080
📱 For local network testing:
   • This PC: localhost:8080
   • Other devices on WiFi: 192.168.1.100:8080

👤 New device connected: 192.168.1.101
📈 Connected devices: 2
```

### Client Output
Each client will show:
```
📡 Client configured for: 192.168.1.100:8080
✅ Connected to server at 192.168.1.100:8080
🔌 Socket Connection: Successful
```

## 🚀 Next Steps

After successful local testing:
1. **Scale Up**: Test with more devices
2. **Add Features**: Implement chat rooms, file sharing
3. **Security**: Add SSL/TLS encryption
4. **Deploy**: Move to cloud for global access

## 📞 Support

If you encounter issues:
1. Check the troubleshooting section
2. Verify all devices are on the same network
3. Test connectivity with the health check utility
4. Check server and client logs for error messages

---

**Happy Testing! 🎉**

Your ChatApp is ready for local network testing with multiple devices on your WiFi network!
