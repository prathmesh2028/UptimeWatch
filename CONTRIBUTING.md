# Contributing to UptimeWatch

Thank you for your interest in contributing to UptimeWatch! This document provides guidelines and instructions for contributing.

## 🤝 How to Contribute

### Reporting Bugs

Before creating bug reports, please check the existing issues to avoid duplicates.

When creating a bug report:
- Use a clear and descriptive title
- Provide steps to reproduce the issue
- Include expected and actual behavior
- Add screenshots if applicable
- Specify your environment (OS, browser, versions)

### Suggesting Enhancements

Enhancement suggestions are welcome!

When suggesting an enhancement:
- Use a clear and descriptive title
- Provide a detailed description of the enhancement
- Explain why this enhancement would be useful
- Provide examples of how the enhancement would be used

### Pull Requests

1. **Fork the repository**
   ```bash
   # On GitHub, click the "Fork" button
   ```

2. **Clone your fork**
   ```bash
   git clone https://github.com/YOUR_USERNAME/uptimewatch.git
   cd uptimewatch
   ```

3. **Create a branch**
   ```bash
   git checkout -b feature/your-feature-name
   # or
   git checkout -b fix/your-bug-fix
   ```

4. **Make your changes**
   - Follow the existing code style
   - Add tests for new features
   - Update documentation as needed

5. **Commit your changes**
   ```bash
   git add .
   git commit -m "feat: add your feature description"
   ```

   Use conventional commit messages:
   - `feat:` for new features
   - `fix:` for bug fixes
   - `docs:` for documentation changes
   - `style:` for code style changes
   - `refactor:` for code refactoring
   - `test:` for adding tests
   - `chore:` for maintenance tasks

6. **Push to your fork**
   ```bash
   git push origin feature/your-feature-name
   ```

7. **Create a Pull Request**
   - Go to the original repository on GitHub
   - Click "New Pull Request"
   - Provide a clear description of your changes
   - Link to related issues

## 📋 Development Guidelines

### Code Style

#### Frontend (React)
- Use functional components with hooks
- Follow React best practices
- Use Tailwind CSS for styling
- Keep components small and focused
- Use meaningful variable names

#### Backend (Spring Boot)
- Follow Java naming conventions
- Use dependency injection
- Keep methods small and focused
- Add Javadoc comments for public APIs
- Follow Spring Boot best practices

### Testing

#### Frontend
- Write tests for new components
- Use React Testing Library
- Aim for high test coverage
- Test user interactions

#### Backend
- Write unit tests for services
- Write integration tests for controllers
- Mock external dependencies
- Aim for high test coverage

### Documentation

- Update README.md for major changes
- Update inline code comments
- Add documentation for new features
- Keep deployment guides up to date

## 🚀 Getting Started

### Prerequisites
- Node.js 18+
- Java 23+
- Maven
- Docker & Docker Compose

### Setup
```bash
# Clone the repository
git clone https://github.com/yourusername/uptimewatch.git
cd uptimewatch

# Install frontend dependencies
npm install

# Set up environment variables
cp .env.example .env
cd backend
cp .env.example .env

# Start Redis
docker-compose up -d

# Start backend
cd backend
./start-backend.sh

# Start frontend
npm run dev
```

## 📝 Project Structure

```
uptimewatch/
├── backend/                 # Spring Boot backend
│   ├── src/main/java/      # Java source code
│   ├── src/main/resources/ # Configuration files
│   └── src/test/           # Test files
├── src/                    # React frontend
│   ├── components/         # React components
│   ├── pages/              # Page components
│   ├── services/           # API services
│   └── utils/              # Utility functions
└── docs/                   # Documentation
```

## 🎯 Areas to Contribute

We welcome contributions in:
- Bug fixes
- New features
- Documentation improvements
- Performance optimizations
- UI/UX improvements
- Test coverage
- Security enhancements

## ⚠️ Guidelines

### Do
- Write clear, descriptive commit messages
- Add tests for new features
- Update documentation
- Follow existing code style
- Be respectful in discussions

### Don't
- Commit secrets or sensitive data
- Break existing tests
- Make large, monolithic changes
- Ignore code review feedback
- Submit PRs without testing

## 📧 Contact

For questions or discussions:
- Open an issue on GitHub
- Join our community discussions
- Email: contributors@yourdomain.com

## 📄 License

By contributing, you agree that your contributions will be licensed under the MIT License.
