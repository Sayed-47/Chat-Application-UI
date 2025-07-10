<!-- Use this file to provide workspace-specific custom instructions to Copilot. For more details, visit https://code.visualstudio.com/docs/copilot/copilot-customization#_use-a-githubcopilotinstructionsmd-file -->

# ChatApp - Java OOP Chat Application Instructions

## Project Overview
This is a modern Java chat application built using JavaFX with a centralized server architecture and 2-factor authentication. The project follows Object-Oriented Programming principles and is designed for university coursework.

## Architecture Guidelines
- Follow OOP principles: Encapsulation, Inheritance, Polymorphism, and Abstraction
- Use design patterns where appropriate (Builder, Observer, Factory, MVC)
- Implement thread-safe operations for concurrent users
- Maintain clean separation between client, server, and common components

## Code Style Guidelines
- Use Java 17 features and modern syntax
- Follow Java naming conventions (camelCase for variables/methods, PascalCase for classes)
- Add comprehensive JavaDoc comments for all public methods and classes
- Use meaningful variable and method names
- Keep methods focused and follow Single Responsibility Principle

## JavaFX Specific Guidelines
- Use FXML for complex UI layouts when appropriate
- Implement responsive design with proper layout containers
- Follow Material Design principles for modern UI appearance
- Use CSS for styling and maintain consistency across components
- Handle UI updates on JavaFX Application Thread using Platform.runLater()

## Security Considerations
- Always hash passwords with salt before storage
- Implement proper 2FA verification flows
- Validate all user inputs on both client and server sides
- Use secure communication protocols
- Follow least privilege principle for user permissions

## Network Programming Guidelines
- Implement proper error handling for network operations
- Use JSON for structured client-server communication
- Handle connection timeouts and reconnection logic
- Implement heartbeat mechanism for connection monitoring
- Use thread pools for handling multiple client connections

## Testing Guidelines
- Write unit tests for all business logic
- Include integration tests for server components
- Test UI components with proper mocking
- Implement security-focused tests for authentication
- Use meaningful test names that describe the scenario

## Dependencies Management
- Use Maven for dependency management
- Keep dependencies up to date but stable versions
- Document any new dependencies added
- Prefer well-maintained libraries with good documentation

## Documentation Guidelines
- Update README.md when adding new features
- Include setup instructions for both development and deployment
- Document API endpoints and message formats
- Provide troubleshooting guides for common issues

## Performance Considerations
- Implement efficient data structures for chat history and user management
- Use connection pooling for database operations
- Optimize UI rendering for smooth user experience
- Implement proper memory management to prevent leaks

## Deployment Considerations
- Support both local development and cloud deployment (Digital Ocean)
- Use environment variables for configuration
- Implement proper logging for production monitoring
- Include Docker support for containerized deployment
