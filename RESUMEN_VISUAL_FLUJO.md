# 🎯 RESUMEN VISUAL - FLUJO DE REGISTRO

## 📍 FLUJO SIMPLIFICADO

```
┌─────────────────────────────────────────────────────────────┐
│                    USUARIO EN NAVEGADOR                     │
│  Llena formulario: email, password, fullName                │
└───────────────────────┬─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│              FRONTEND: register.ts                          │
│  submit() → auth.register({email, password, fullName})      │
└───────────────────────┬─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│          FRONTEND: auth.ts (Service)                        │
│  POST /auth/register                                        │
│  Base URL: environment.apiBaseUrl = "http://localhost:8080" │
└───────────────────────┬─────────────────────────────────────┘
                        │ HTTP POST
                        │ {email, password, fullName}
                        ▼
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthController.java                        │
│  @PostMapping("/register")                                  │
│  → Valida DTO con @Valid                                    │
│  → Llama authService.register()                             │
└───────────────────────┬─────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthService.java                           │
│  1. Valida email único: userRepository.findByEmail()       │
│  2. Hashea contraseña: passwordHasher.hash()                │
│  3. Crea User: new User(null, email, hash, fullName, ...)   │
│  4. Guarda: userRepository.save(user)                        │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│    BACKEND: UserRepositoryAdapter.java                      │
│  1. Convierte dominio → entidad: mapper.toEntity(user)      │
│  2. Guarda en BD: jpa.save(entity)                           │
│  3. Convierte entidad → dominio: mapper.toDomain(saved)     │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│              BASE DE DATOS (SQL Server)                      │
│  INSERT INTO users (email, password_hash, full_name, ...)   │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼ (Usuario guardado)
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthController.java                        │
│  Retorna: HTTP 201 Created                                    │
│  Body: {id, email, fullName, message}                        │
└───────────────────────┬───────────────────────────────────────┘
                        │ HTTP 201
                        ▼
┌─────────────────────────────────────────────────────────────┐
│              FRONTEND: register.ts                           │
│  → toast.success('Registro exitoso')                         │
│  → router.navigate(['/auth/login'])                          │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔑 FLUJO DE LOGIN (SIMPLIFICADO)

```
┌─────────────────────────────────────────────────────────────┐
│                    USUARIO EN NAVEGADOR                      │
│  Llena formulario: email, password                           │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│              FRONTEND: login.ts                               │
│  submit() → auth.login({email, password})                    │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│          FRONTEND: auth.ts (Service)                        │
│  POST /auth/login                                            │
└───────────────────────┬───────────────────────────────────────┘
                        │ HTTP POST
                        │ {email, password}
                        ▼
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthController.java                        │
│  @PostMapping("/login")                                      │
│  → Llama authService.login()                                 │
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthService.java                           │
│  1. Busca usuario: userRepository.findByEmail(email)       │
│  2. Valida contraseña: passwordHasher.matches()             │
│  3. Genera access token: tokenProvider.createToken()         │
│  4. Genera refresh token: tokenProvider.createRefreshToken()│
└───────────────────────┬───────────────────────────────────────┘
                        │
                        ▼
┌─────────────────────────────────────────────────────────────┐
│         BACKEND: AuthController.java                        │
│  Retorna: HTTP 200 OK                                        │
│  Headers: Set-Cookie: refreshToken=... (HttpOnly)           │
│  Body: {token: "eyJhbGc..."}                                │
└───────────────────────┬───────────────────────────────────────┘
                        │ HTTP 200
                        │ {token}
                        ▼
┌─────────────────────────────────────────────────────────────┐
│              FRONTEND: login.ts                              │
│  session.setAuthenticated(r.token)                          │
│  → Guarda token en SessionStorage                            │
│  → Actualiza estado de autenticación                        │
│  → Extrae rol del JWT                                        │
│  → router.navigate(['/cars'])                                │
└─────────────────────────────────────────────────────────────┘
```

---

## 📂 ARCHIVOS POR CAPA

### FRONTEND (Angular)

```
carhub-frontend/src/
├── app/
│   ├── features/auth/pages/
│   │   ├── register/
│   │   │   ├── register.ts      ← Componente (submit)
│   │   │   ├── register.html    ← Formulario
│   │   │   └── register.css
│   │   └── login/
│   │       ├── login.ts         ← Componente (submit)
│   │       ├── login.html       ← Formulario
│   │       └── login.css
│   └── core/
│       ├── services/
│       │   ├── auth.ts          ← HTTP requests
│       │   ├── auth-session.ts  ← Estado reactivo
│       │   └── token-storage.ts ← SessionStorage wrapper
│       └── interceptors/
│           └── auth-token-interceptor.ts ← Agrega token
└── environments/
    └── environment.ts           ← URL base del backend
```

### BACKEND (Spring Boot)

```
carhub/src/main/java/irenly/carhub/
├── infrastructure/              ← Capa de Infraestructura
│   ├── web/
│   │   ├── controller/
│   │   │   └── AuthController.java      ← REST API
│   │   └── dto/
│   │       └── AuthDtos.java            ← DTOs (Request/Response)
│   ├── persistence/
│   │   ├── adapter/
│   │   │   └── UserRepositoryAdapter.java ← Convierte dominio ↔ BD
│   │   ├── entity/
│   │   │   └── UserEntity.java          ← Entidad JPA
│   │   ├── repository/
│   │   │   └── UserJpaRepository.java    ← JPA Repository
│   │   └── mapper/
│   │       └── DomainEntityMapper.java   ← Mapper MapStruct
│   ├── security/
│   │   ├── SecurityConfig.java          ← Config Spring Security
│   │   ├── JwtAuthenticationFilter.java  ← Valida JWT
│   │   └── JwtTokenProvider.java        ← Genera/valida tokens
│   └── exception/
│       └── GlobalExceptionHandler.java   ← Manejo de errores
│
├── application/                 ← Capa de Aplicación
│   └── service/
│       └── AuthService.java      ← Lógica de negocio
│
└── domain/                      ← Capa de Dominio
    ├── model/
    │   ├── User.java            ← Modelo puro (sin dependencias)
    │   └── Role.java            ← Enum {USER, ADMIN}
    ├── ports/
    │   ├── in/
    │   │   ├── RegisterUserUseCase.java ← Caso de uso
    │   │   └── LoginUseCase.java
    │   └── out/
    │       ├── UserRepositoryPort.java   ← Puerto de salida
    │       ├── PasswordHasherPort.java
    │       └── TokenProviderPort.java
    └── exception/
        ├── BusinessValidationException.java
        └── AuthenticationException.java
```

---

## 🔄 INTERACCIÓN ENTRE CAPAS

```
┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (Angular)                        │
│                                                              │
│  Component (register.ts)                                    │
│       ↓                                                      │
│  Service (auth.ts)                                           │
│       ↓                                                      │
│  Interceptor (auth-token-interceptor.ts)                    │
│       ↓                                                      │
│  HTTP Request                                                │
└───────────────────────┬───────────────────────────────────────┘
                        │ HTTP REST
                        ▼
┌─────────────────────────────────────────────────────────────┐
│                    BACKEND (Spring Boot)                     │
│                                                              │
│  Security Filter (SecurityConfig)                          │
│       ↓                                                      │
│  JWT Filter (JwtAuthenticationFilter)                      │
│       ↓                                                      │
│  Controller (AuthController)                               │
│       ↓                                                      │
│  Application Service (AuthService)                         │
│       ↓                                                      │
│  Domain Model (User)                                        │
│       ↓                                                      │
│  Repository Port (UserRepositoryPort)                      │
│       ↓                                                      │
│  Repository Adapter (UserRepositoryAdapter)               │
│       ↓                                                      │
│  JPA Repository (UserJpaRepository)                        │
│       ↓                                                      │
│  Database (SQL Server)                                      │
└─────────────────────────────────────────────────────────────┘
```

---

## 📝 DATOS QUE SE PASAN EN CADA PASO

### Registro

1. **Frontend → Backend (Request)**
   ```json
   {
     "email": "usuario@ejemplo.com",
     "password": "miPassword123",
     "fullName": "Juan Pérez"
   }
   ```

2. **Backend → Frontend (Response)**
   ```json
   {
     "id": 1,
     "email": "usuario@ejemplo.com",
     "fullName": "Juan Pérez",
     "message": "Usuario registrado exitosamente"
   }
   ```
   Status: `201 Created`

### Login

1. **Frontend → Backend (Request)**
   ```json
   {
     "email": "usuario@ejemplo.com",
     "password": "miPassword123"
   }
   ```

2. **Backend → Frontend (Response)**
   ```json
   {
     "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
   }
   ```
   Headers: `Set-Cookie: refreshToken=...` (HttpOnly)
   Status: `200 OK`

---

## ✅ CHECKLIST DE ARCHIVOS CLAVE

### Frontend
- [x] `register.ts` - Componente de registro
- [x] `login.ts` - Componente de login
- [x] `auth.ts` - Servicio HTTP
- [x] `auth-session.ts` - Gestión de estado
- [x] `token-storage.ts` - SessionStorage wrapper
- [x] `auth-token-interceptor.ts` - Interceptor HTTP
- [x] `environment.ts` - Configuración de URL

### Backend
- [x] `AuthController.java` - REST Controller
- [x] `AuthService.java` - Lógica de negocio
- [x] `AuthDtos.java` - DTOs
- [x] `User.java` - Modelo de dominio
- [x] `UserRepositoryAdapter.java` - Adaptador de persistencia
- [x] `UserRepositoryPort.java` - Puerto de salida
- [x] `RegisterUserUseCase.java` - Caso de uso
- [x] `GlobalExceptionHandler.java` - Manejo de errores
- [x] `SecurityConfig.java` - Configuración de seguridad
- [x] `JwtTokenProvider.java` - Generación de tokens

---

**¡Con esto tienes una visión completa del flujo! 🚀**

