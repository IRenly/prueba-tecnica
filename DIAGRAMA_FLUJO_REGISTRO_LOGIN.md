# 🔄 DIAGRAMA DE FLUJO - REGISTRO Y LOGIN DE USUARIO

## 📋 ÍNDICE

1. [Flujo de Registro](#flujo-de-registro)
2. [Flujo de Login](#flujo-de-login)
3. [Archivos que Intervienen](#archivos-que-intervienen)
4. [Diagrama Visual](#diagrama-visual)

---

## 🔐 FLUJO DE REGISTRO

### Diagrama de Flujo (Texto)

```
┌─────────────────────────────────────────────────────────────────┐
│                    FRONTEND (Angular)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  1. Usuario llena formulario                                    │
│     📄 register.html                                            │
│     - email, password, fullName                                  │
│                                                                  │
│  2. Usuario hace click en "Registrarme"                          │
│     📄 register.ts                                              │
│     submit() → llama auth.register()                             │
│                                                                  │
│  3. Servicio Auth hace petición HTTP                             │
│     📄 core/services/auth.ts                                     │
│     POST /auth/register                                          │
│     baseUrl = environment.apiBaseUrl + "/auth"                   │
│                                                                  │
│  4. Interceptor HTTP agrega headers (si hay token)              │
│     📄 core/interceptors/auth-token-interceptor.ts              │
│     → No agrega token (registro es público)                      │
│                                                                  │
└───────────────────────┬─────────────────────────────────────────┘
                         │ HTTP POST
                         │ {email, password, fullName}
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                    BACKEND (Spring Boot)                        │
├─────────────────────────────────────────────────────────────────┤
│                                                                 │
│  5. Security Filter                                             │
│     📄 infrastructure/security/SecurityConfig.java              │
│     → /auth/** es permitido sin autenticación                   │
│                                                                 │
│  6. JWT Authentication Filter                                   │
│     📄 infrastructure/security/JwtAuthenticationFilter.java     │
│     → No hay token, pasa sin autenticación                      │
│                                                                 │
│  7. Controller recibe request                                   │
│     📄 infrastructure/web/controller/AuthController.java       │
│     @PostMapping("/register")                                   │
│     → Valida DTO con @Valid                                     │
│                                                                 │
│  8. Validación de Bean Validation                               │
│     📄 infrastructure/web/dto/AuthDtos.java                     │
│     RegisterRequest:                                             │
│     - @Email, @NotBlank (email)                                  │
│     - @NotBlank, @Size(min=6), @Pattern (password)              │
│     - @NotBlank, @Size(min=2, max=100) (fullName)               │
│     → Si falla → GlobalExceptionHandler retorna 400             │
│                                                                  │
│  9. Controller llama al servicio                                │
│     📄 application/service/AuthService.java                      │
│     authService.register(email, password, fullName)             │
│                                                                  │
│  10. Servicio valida reglas de negocio                         │
│      📄 application/service/AuthService.java                    │
│      → Verifica si email ya existe                               │
│      userRepository.findByEmail(email)                           │
│      → Si existe → BusinessValidationException                   │
│                                                                  │
│  11. Servicio crea usuario en dominio                           │
│      📄 application/service/AuthService.java                    │
│      → Hash de contraseña con BCrypt                             │
│      passwordHasher.hash(rawPassword)                            │
│      → Crea objeto User del dominio                              │
│      new User(null, email, hash, fullName, Role.USER, now)      │
│                                                                  │
│  12. Servicio guarda usuario                                    │
│      📄 application/service/AuthService.java                    │
│      userRepository.save(user)                                   │
│                                                                  │
│  13. Adaptador de persistencia                                  │
│      📄 infrastructure/persistence/adapter/UserRepositoryAdapter│
│      → Convierte User (dominio) → UserEntity (BD)                │
│      mapper.toEntity(user)                                       │
│                                                                  │
│  14. JPA Repository guarda en BD                               │
│      📄 infrastructure/persistence/repository/UserJpaRepository │
│      jpa.save(entity)                                            │
│      → INSERT INTO users (...)                                   │
│                                                                  │
│  15. Mapper convierte de vuelta                                │
│      📄 infrastructure/persistence/mapper/DomainEntityMapper     │
│      UserEntity → User (dominio)                                 │
│                                                                  │
│  16. Servicio retorna User del dominio                         │
│      📄 application/service/AuthService.java                    │
│      return user;                                                │
│                                                                  │
│  17. Controller crea respuesta DTO                              │
│      📄 infrastructure/web/controller/AuthController.java       │
│      → Convierte User (dominio) → RegisterResponse (DTO)         │
│      new RegisterResponse(user.getId(), user.getEmail(), ...)    │
│                                                                  │
│  18. Controller retorna HTTP 201 Created                       │
│      ResponseEntity.status(201).body(response)                   │
│                                                                  │
└───────────────────────┬─────────────────────────────────────────┘
                         │ HTTP 201
                         │ {id, email, fullName, message}
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                    FRONTEND (Angular)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  19. Servicio Auth recibe respuesta                             │
│      📄 core/services/auth.ts                                   │
│      → Observable completa                                       │
│                                                                  │
│  20. Component maneja respuesta                                │
│      📄 features/auth/pages/register/register.ts                │
│      next: () => {                                               │
│        toast.success('Registro exitoso');                       │
│        router.navigate(['/auth/login']);                         │
│      }                                                           │
│                                                                  │
│  21. Usuario es redirigido a login                              │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔑 FLUJO DE LOGIN

### Diagrama de Flujo (Texto)

```
┌─────────────────────────────────────────────────────────────────┐
│                    FRONTEND (Angular)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  1. Usuario llena formulario                                    │
│     📄 login.html                                               │
│     - email, password                                            │
│                                                                  │
│  2. Usuario hace click en "Iniciar sesión"                      │
│     📄 login.ts                                                 │
│     submit() → llama auth.login()                                │
│                                                                  │
│  3. Servicio Auth hace petición HTTP                             │
│     📄 core/services/auth.ts                                    │
│     POST /auth/login                                             │
│     {email, password}                                            │
│                                                                  │
│  4. Interceptor HTTP (no agrega token en login)                 │
│     📄 core/interceptors/auth-token-interceptor.ts               │
│                                                                  │
└───────────────────────┬─────────────────────────────────────────┘
                         │ HTTP POST
                         │ {email, password}
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                    BACKEND (Spring Boot)                          │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  5. Security Filter (permite /auth/**)                          │
│                                                                  │
│  6. Controller recibe request                                    │
│     📄 infrastructure/web/controller/AuthController.java        │
│     @PostMapping("/login")                                       │
│     → Valida DTO con @Valid                                      │
│                                                                  │
│  7. Controller llama al servicio                                │
│     📄 application/service/AuthService.java                      │
│     authService.login(email, password)                           │
│                                                                  │
│  8. Servicio busca usuario                                      │
│      📄 application/service/AuthService.java                    │
│      userRepository.findByEmail(email)                           │
│      → Si no existe → AuthenticationException                    │
│                                                                  │
│  9. Servicio verifica contraseña                                │
│      📄 application/service/AuthService.java                    │
│      passwordHasher.matches(rawPassword, user.getPasswordHash()) │
│      → Si no coincide → AuthenticationException                  │
│                                                                  │
│  10. Servicio genera tokens JWT                                 │
│      📄 application/service/AuthService.java                    │
│      → Crea claims: {uid, role}                                  │
│      → Genera access token (120 min)                              │
│      tokenProvider.createToken(email, claims)                    │
│      → Genera refresh token (30 días)                            │
│      tokenProvider.createRefreshToken(email, claims)             │
│                                                                  │
│  11. Controller crea cookie HttpOnly                            │
│      📄 infrastructure/web/controller/AuthController.java       │
│      ResponseCookie.from("refreshToken", refresh)                │
│        .httpOnly(true)                                            │
│        .sameSite("Lax")                                           │
│                                                                  │
│  12. Controller retorna HTTP 200 OK                            │
│      ResponseEntity.ok()                                         │
│        .header(HttpHeaders.SET_COOKIE, cookie)                   │
│        .body(new TokenResponse(accessToken))                     │
│                                                                  │
└───────────────────────┬─────────────────────────────────────────┘
                         │ HTTP 200
                         │ Set-Cookie: refreshToken=...
                         │ {token: "eyJhbGc..."}
                         ▼
┌─────────────────────────────────────────────────────────────────┐
│                    FRONTEND (Angular)                            │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  13. Servicio Auth recibe respuesta                             │
│      📄 core/services/auth.ts                                   │
│      → Observable con {token}                                   │
│                                                                  │
│  14. Component maneja respuesta                               │
│      📄 features/auth/pages/login/login.ts                       │
│      next: (r) => {                                              │
│        session.setAuthenticated(r.token);                        │
│        toast.success('Bienvenido');                             │
│        router.navigate(['/cars']);                              │
│      }                                                           │
│                                                                  │
│  15. AuthSessionService guarda token                            │
│      📄 core/services/auth-session.ts                           │
│      setAuthenticated(token):                                    │
│        → TokenStorage.setToken(token) [SessionStorage]          │
│        → isAuthenticated$.next(true)                             │
│        → Actualiza role desde JWT                                │
│                                                                  │
│  16. Usuario es redirigido a /cars                              │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## 📁 ARCHIVOS QUE INTERVIENEN

### Frontend (Angular)

#### 1. **Componente de Registro**
```
carhub-frontend/src/app/features/auth/pages/register/
├── register.ts      → Lógica del componente (submit())
├── register.html    → Template del formulario
└── register.css     → Estilos
```

**Responsabilidad:** Capturar datos del formulario y llamar al servicio.

#### 2. **Componente de Login**
```
carhub-frontend/src/app/features/auth/pages/login/
├── login.ts         → Lógica del componente (submit())
├── login.html       → Template del formulario
└── login.css        → Estilos
```

**Responsabilidad:** Capturar credenciales y guardar token en SessionStorage.

#### 3. **Servicio de Autenticación**
```
carhub-frontend/src/app/core/services/
├── auth.ts          → Métodos HTTP (register, login, logout, refresh)
└── auth-session.ts  → Gestión de estado de autenticación (BehaviorSubject)
```

**Responsabilidad:** Comunicarse con el backend mediante HTTP.

#### 4. **Almacenamiento de Token**
```
carhub-frontend/src/app/core/services/
└── token-storage.ts → Wrapper de SessionStorage
```

**Responsabilidad:** Guardar/obtener/limpiar token del SessionStorage.

#### 5. **Interceptor HTTP**
```
carhub-frontend/src/app/core/interceptors/
└── auth-token-interceptor.ts → Agrega token a requests
```

**Responsabilidad:** Agregar token automáticamente a todas las peticiones HTTP.

#### 6. **Configuración de Ambiente**
```
carhub-frontend/src/environments/
└── environment.ts → apiBaseUrl: 'http://localhost:8080'
```

**Responsabilidad:** Configurar URL base del backend.

---

### Backend (Spring Boot)

#### 1. **Controlador REST**
```
carhub/src/main/java/irenly/carhub/infrastructure/web/controller/
└── AuthController.java
```

**Responsabilidad:** Recibir requests HTTP y retornar respuestas.

**Métodos:**
- `POST /auth/register` → Registra usuario
- `POST /auth/login` → Inicia sesión y retorna tokens
- `POST /auth/logout` → Cierra sesión
- `POST /auth/refresh` → Renueva access token

#### 2. **DTOs (Data Transfer Objects)**
```
carhub/src/main/java/irenly/carhub/infrastructure/web/dto/
└── AuthDtos.java
```

**Clases:**
- `RegisterRequest` → Validaciones con Bean Validation
- `LoginRequest` → Validaciones con Bean Validation
- `TokenResponse` → {token}
- `RegisterResponse` → {id, email, fullName, message}

**Responsabilidad:** Estructurar datos de entrada/salida HTTP.

#### 3. **Servicio de Aplicación**
```
carhub/src/main/java/irenly/carhub/application/service/
└── AuthService.java
```

**Responsabilidad:** Implementar lógica de negocio de autenticación.

**Métodos:**
- `register()` → Valida email único, hashea contraseña, crea usuario
- `login()` → Valida credenciales, genera tokens JWT
- `refresh()` → Renueva access token usando refresh token

#### 4. **Puerto de Caso de Uso**
```
carhub/src/main/java/irenly/carhub/domain/ports/in/
├── RegisterUserUseCase.java
└── LoginUseCase.java
```

**Responsabilidad:** Definir contratos/interfaces del dominio.

#### 5. **Modelo de Dominio**
```
carhub/src/main/java/irenly/carhub/domain/model/
├── User.java    → Modelo puro (sin dependencias)
└── Role.java    → Enum {USER, ADMIN}
```

**Responsabilidad:** Representar entidades de negocio puras.

#### 6. **Adaptador de Persistencia**
```
carhub/src/main/java/irenly/carhub/infrastructure/persistence/adapter/
└── UserRepositoryAdapter.java
```

**Responsabilidad:** Convertir entre dominio y entidades JPA.

#### 7. **Repositorio JPA**
```
carhub/src/main/java/irenly/carhub/infrastructure/persistence/repository/
└── UserJpaRepository.java
```

**Responsabilidad:** Acceso a base de datos mediante JPA.

#### 8. **Entidad JPA**
```
carhub/src/main/java/irenly/carhub/infrastructure/persistence/entity/
└── UserEntity.java
```

**Responsabilidad:** Mapear tabla de base de datos.

#### 9. **Mapper Domain ↔ Entity**
```
carhub/src/main/java/irenly/carhub/infrastructure/persistence/mapper/
└── DomainEntityMapper.java
```

**Responsabilidad:** Convertir entre User (dominio) y UserEntity (BD).

#### 10. **Manejador de Excepciones**
```
carhub/src/main/java/irenly/carhub/infrastructure/exception/
└── GlobalExceptionHandler.java
```

**Responsabilidad:** Manejar todas las excepciones y retornar respuestas consistentes.

#### 11. **Configuración de Seguridad**
```
carhub/src/main/java/irenly/carhub/infrastructure/security/
├── SecurityConfig.java              → Configuración Spring Security
├── JwtAuthenticationFilter.java     → Filtro que valida JWT
└── JwtTokenProvider.java            → Genera y valida tokens
```

**Responsabilidad:** Seguridad y autenticación JWT.

---

## 🔄 FLUJO COMPLETO PASO A PASO

### Registro de Usuario

#### **Paso 1: Usuario llena formulario**
- **Archivo:** `register.html`
- **Acción:** Usuario ingresa email, password, fullName
- **Validación:** HTML5 (required, type="email")

#### **Paso 2: Usuario hace submit**
- **Archivo:** `register.ts`
- **Método:** `submit()`
- **Acción:** Llama `auth.register({email, password, fullName})`

#### **Paso 3: Servicio hace petición HTTP**
- **Archivo:** `auth.ts`
- **Método:** `register()`
- **HTTP:** `POST http://localhost:8080/auth/register`
- **Body:** `{email, password, fullName}`

#### **Paso 4: Interceptor procesa request**
- **Archivo:** `auth-token-interceptor.ts`
- **Acción:** No agrega token (registro es público)

#### **Paso 5: Backend recibe request**
- **Archivo:** `AuthController.java`
- **Método:** `register()`
- **Validación:** `@Valid` valida DTO con Bean Validation

#### **Paso 6: Validación de Bean Validation**
- **Archivo:** `AuthDtos.java` (RegisterRequest)
- **Validaciones:**
  - Email: `@Email`, `@NotBlank`
  - Password: `@NotBlank`, `@Size(min=6)`, `@Pattern`
  - FullName: `@NotBlank`, `@Size(min=2, max=100)`
- **Si falla:** `GlobalExceptionHandler` retorna 400

#### **Paso 7: Controller llama servicio**
- **Archivo:** `AuthController.java`
- **Llamada:** `authService.register(email, password, fullName)`

#### **Paso 8: Servicio valida reglas de negocio**
- **Archivo:** `AuthService.java`
- **Validación:** `userRepository.findByEmail(email)`
- **Si existe:** Lanza `BusinessValidationException` → 400

#### **Paso 9: Servicio hashea contraseña**
- **Archivo:** `AuthService.java`
- **Llamada:** `passwordHasher.hash(rawPassword)`
- **Implementación:** BCrypt (infrastructure)

#### **Paso 10: Servicio crea usuario en dominio**
- **Archivo:** `AuthService.java`
- **Creación:** `new User(null, email, hash, fullName, Role.USER, Instant.now())`

#### **Paso 11: Servicio guarda usuario**
- **Archivo:** `AuthService.java`
- **Llamada:** `userRepository.save(user)`

#### **Paso 12: Adaptador convierte dominio → entidad**
- **Archivo:** `UserRepositoryAdapter.java`
- **Llamada:** `mapper.toEntity(user)`

#### **Paso 13: JPA guarda en BD**
- **Archivo:** `UserJpaRepository.java`
- **Acción:** `jpa.save(entity)` → INSERT INTO users

#### **Paso 14: Adaptador convierte entidad → dominio**
- **Archivo:** `UserRepositoryAdapter.java`
- **Llamada:** `mapper.toDomain(savedEntity)`

#### **Paso 15: Controller crea respuesta**
- **Archivo:** `AuthController.java`
- **Creación:** `new RegisterResponse(id, email, fullName)`
- **HTTP:** `201 Created`

#### **Paso 16: Frontend recibe respuesta**
- **Archivo:** `register.ts`
- **Acción:** `toast.success()` y `router.navigate(['/auth/login'])`

---

### Login de Usuario

#### **Paso 1-4:** Similar a registro (formulario, submit, HTTP)

#### **Paso 5: Servicio valida credenciales**
- **Archivo:** `AuthService.java`
- **Validación 1:** `userRepository.findByEmail(email)`
- **Validación 2:** `passwordHasher.matches(rawPassword, hash)`
- **Si falla:** `AuthenticationException` → 401

#### **Paso 6: Servicio genera tokens**
- **Archivo:** `AuthService.java`
- **Claims:** `{uid: userId, role: "USER"}`
- **Access Token:** `tokenProvider.createToken(email, claims)` (120 min)
- **Refresh Token:** `tokenProvider.createRefreshToken(email, claims)` (30 días)

#### **Paso 7: Controller crea cookie**
- **Archivo:** `AuthController.java`
- **Cookie:** `refreshToken` (HttpOnly, SameSite=Lax)

#### **Paso 8: Controller retorna respuesta**
- **HTTP:** `200 OK`
- **Headers:** `Set-Cookie: refreshToken=...`
- **Body:** `{token: "eyJhbGc..."}`

#### **Paso 9: Frontend guarda token**
- **Archivo:** `login.ts`
- **Acción:** `session.setAuthenticated(r.token)`

#### **Paso 10: TokenStorage guarda en SessionStorage**
- **Archivo:** `token-storage.ts`
- **Acción:** `sessionStorage.setItem('token', token)`

#### **Paso 11: AuthSessionService actualiza estado**
- **Archivo:** `auth-session.ts`
- **Acción:** 
  - `isAuthenticated$.next(true)`
  - Extrae rol del JWT y actualiza `role$` y `isAdmin$`

---

## 🔐 FLUJO DE AUTENTICACIÓN EN REQUESTS POSTERIORES

Después del login, cuando el usuario hace requests:

```
1. Usuario hace request → CarController.list()
2. Interceptor HTTP detecta token en SessionStorage
3. Interceptor agrega header: Authorization: Bearer {token}
4. Request llega al backend
5. JwtAuthenticationFilter valida token
6. Si válido → Establece autenticación en SecurityContext
7. Controller extrae userId del token
8. Controller procesa request con userId
```

---

## 📊 RESUMEN DE CAPAS

### Frontend
```
Component (register.ts)
    ↓
Service (auth.ts)
    ↓
Interceptor (auth-token-interceptor.ts)
    ↓
HTTP Request
```

### Backend
```
HTTP Request
    ↓
Security Filter (SecurityConfig)
    ↓
JWT Filter (JwtAuthenticationFilter)
    ↓
Controller (AuthController)
    ↓
Application Service (AuthService)
    ↓
Domain Model (User)
    ↓
Repository Port (UserRepositoryPort)
    ↓
Repository Adapter (UserRepositoryAdapter)
    ↓
JPA Repository (UserJpaRepository)
    ↓
Database (SQL Server)
```

---

## ✅ PUNTOS CLAVE

1. **Arquitectura Hexagonal:** El dominio no sabe de HTTP ni JPA
2. **Validaciones:** Doble validación (Bean Validation + lógica de negocio)
3. **Seguridad:** Contraseñas hasheadas con BCrypt
4. **Tokens:** Access token en SessionStorage, refresh token en cookie HttpOnly
5. **Manejo de Errores:** Centralizado en GlobalExceptionHandler
6. **Separación de Concerns:** Cada capa tiene su responsabilidad

---

**¡Espero que esto te ayude a entender el flujo completo! 🚀**

