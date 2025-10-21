# CODEBUDDY.md This file provides guidance to CodeBuddy Code when working with code in this repository.

## Project Overview

This is a full-stack login and registration system built with:
- **Backend**: Spring Boot 3.2.4 with Java 21
- **Frontend**: Vue 3 with TypeScript and Vite
- **Database**: MySQL with JPA/Hibernate
- **Security**: Spring Security with JWT authentication
- **Session Management**: JWT-based stateless sessions

## Development Commands

### Backend (Spring Boot)
```bash
# Build and run with Java 21 preview features
mvn clean compile -Dmaven.compiler.enablePreview=true

# Run the application
mvn spring-boot:run -Dspring-boot.run.jvmArguments="--enable-preview"

# Run tests
mvn test

# Package for production
mvn clean package
```

### Frontend (Vue 3)
```bash
# Install dependencies
npm install

# Development server
npm run dev

# Build for production
npm run build

# Lint code
npm run lint

# Preview production build
npm run preview
```

## Architecture Overview

### Backend Architecture

**Security Flow:**
1. JWT-based authentication using Spring Security
2. Request → JwtAuthenticationFilter → SecurityContext → Controllers
3. Role-based authorization with `@PreAuthorize` annotations

**Key Components:**
- `SecurityConfig.java` - Main security configuration with CORS, JWT filters
- `JwtUtils.java` - JWT token generation, validation, and parsing
- `AuthService.java` - Core authentication logic with login attempts tracking
- `UserDetailsServiceImpl` - Spring Security user details service
- `JwtAuthenticationFilter` - Custom filter for JWT processing
- `JwtAuthenticationEntryPoint` - Handles authentication failures

**Database Schema:**
- Users table with encrypted passwords (BCrypt)
- Roles and permissions system with many-to-many relationships
- Login logs and captcha management tables
- Account locking after 5 failed attempts (30-minute lock)

**Technology Stack Details:**
- **ORM**: JPA/Hibernate with MyBatis support for complex queries
- **Validation**: Spring Boot Starter Validation
- **Captcha**: kaptcha library for image verification
- **API Documentation**: SpringDoc OpenAPI 3 (Swagger UI)

**API Endpoints:**
- Public: `/auth/login`, `/auth/register`, `/auth/captcha`
- Protected: `/user/**` (authenticated), `/admin/**` (ROLE_ADMIN)
- Base path: `/api` (configured in application.yml)

### Frontend Architecture

**Technology Stack:**
- Vue 3 Composition API with TypeScript
- Element Plus UI framework
- Vue Router for navigation
- Pinia for state management
- Axios for API calls

**Development Server:**
- Frontend runs on port 3000
- Proxy configured to backend on port 8080
- CORS configured for localhost:3000

## Configuration

### Backend Configuration (`application.yml`)
- Database: MySQL with connection pooling
- JWT: 24-hour token expiration with secret key
- Security: Login attempt limits and captcha expiration
- No Redis dependency - using stateless JWT sessions

### Frontend Configuration (`vite.config.ts`)
- TypeScript with Vue 3 support
- Path alias `@` for `src` directory
- Proxy to backend API on port 8080

## Key Development Notes

### Java 21 Features
- Project uses Java 21 with preview features enabled
- Virtual threads support for improved concurrency
- Records and pattern matching available for new code

### Security Implementation
- Passwords are encrypted using BCrypt
- JWT tokens contain user ID and authorities
- Automatic token refresh mechanism
- Comprehensive login attempt tracking using database

### Database Setup
- Initialize database using `database/init.sql`
- Configure connection in `application.yml`
- JPA auto-ddl set to `update` for development

## Testing

### Backend Testing
- Spring Boot Test framework with Security test support
- Test profiles can be configured in application.yml

### Frontend Testing
- ESLint configuration for code quality
- TypeScript type checking during build

## Deployment Considerations

- Backend packaged as executable JAR
- Frontend builds to static files
- Requires MySQL instance only (no Redis dependency)
- JWT secret should be secured in production
- CORS origins need to be updated for production domains