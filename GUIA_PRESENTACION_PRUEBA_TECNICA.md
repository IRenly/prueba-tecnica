# 📋 GUÍA DE PRESENTACIÓN - PRUEBA TÉCNICA CARHUB

## 🎯 RESUMEN EJECUTIVO

**CarHub** es una aplicación full-stack para la gestión de vehículos que implementa:
- ✅ **Arquitectura Hexagonal** en el backend (Spring Boot)
- ✅ **JWT Authentication** completa con refresh tokens
- ✅ **CRUD completo** de vehículos y usuarios
- ✅ **Angular** con buenas prácticas (Guards, Interceptors, Reactive Programming)
- ✅ **Session Storage** para gestión de tokens
- ✅ **Role-Based Access Control (RBAC)** con roles USER y ADMIN
- ✅ **Manejo de errores** centralizado y profesional
- ✅ **Validaciones de negocio** y reglas de dominio

---

## 🏗️ 1. ARQUITECTURA HEXAGONAL (Backend)

### ¿Qué es Arquitectura Hexagonal?

La arquitectura hexagonal (también conocida como **Ports & Adapters**) separa el código en capas independientes para que el dominio de negocio no dependa de tecnologías específicas.

### Estructura del Proyecto

```
carhub/
├── domain/                    # 🟢 CORE - Lógica de Negocio Pura
│   ├── model/                 # Modelos de dominio (User, Car, Role)
│   ├── ports/
│   │   ├── in/               # Casos de uso (Use Cases)
│   │   └── out/              # Puertos de salida (interfaces)
│   └── exception/            # Excepciones de dominio
│
├── application/               # 🟡 CAPA DE APLICACIÓN
│   └── service/              # Servicios que implementan casos de uso
│
└── infrastructure/            # 🔴 CAPA DE INFRAESTRUCTURA
    ├── persistence/          # Adaptadores de BD (JPA)
    ├── security/             # Adaptadores de seguridad (JWT)
    ├── web/                  # Adaptadores web (Controllers, DTOs)
    └── exception/            # Manejo de excepciones HTTP
```

### Ejemplo de Desacoplamiento

**Dominio (domain/model/Car.java):**
```java
public class Car {
    private String licensePlate;  // Nombre en dominio
    // ... sin dependencias de JPA, Spring, etc.
}
```

**Base de Datos (infrastructure/persistence/entity/CarEntity.java):**
```java
@Entity
@Table(name = "cars")
public class CarEntity {
    @Column(name = "plate_number")  // Nombre diferente en BD
    private String plateNumber;
}
```

**Mapper (infrastructure/persistence/mapper/DomainEntityMapper.java):**
```java
@Mapper(componentModel = "spring")
public interface DomainEntityMapper {
    @Mapping(target = "plateNumber", source = "licensePlate")
    CarEntity toEntity(Car car);
    
    @Mapping(target = "licensePlate", source = "plateNumber")
    Car toDomain(CarEntity entity);
}
```

**✅ Ventaja:** Si cambias la estructura de BD, solo modificas el mapper, NO el dominio.

### Puertos y Adaptadores

**Puerto (domain/ports/in/cars/CreateCarUseCase.java):**
```java
public interface CreateCarUseCase {
    Car create(Long userId, String brand, String model, int year, 
               String licensePlate, String color);
}
```

**Implementación (application/service/CarsService.java):**
```java
public class CarsService implements CreateCarUseCase {
    private final CarRepositoryPort cars;  // Puerto, no implementación
    
    @Override
    public Car create(...) {
        // Lógica de negocio pura
        if (cars.existsByLicensePlate(licensePlate)) {
            throw new BusinessValidationException("License plate already exists");
        }
        return cars.save(new Car(...));
    }
}
```

**Adaptador (infrastructure/web/controller/CarController.java):**
```java
@RestController
@RequestMapping("/cars")
public class CarController {
    private final CarsService carsService;  // Usa el servicio, no el repositorio
    
    @PostMapping
    public ResponseEntity<CarDtos.CarResponse> create(...) {
        Car created = carsService.create(userId, ...);
        return ResponseEntity.ok(mapper.toResponse(created));
    }
}
```

**✅ Ventaja:** El dominio no sabe si vives en REST, GraphQL, gRPC, etc.

---

## 🔐 2. IMPLEMENTACIÓN DE JWT

### Flujo de Autenticación

1. **Registro/Login** → Backend genera JWT con claims (uid, role)
2. **Frontend** → Almacena token en SessionStorage
3. **Requests** → Interceptor agrega `Authorization: Bearer {token}`
4. **Backend** → Filtro valida token y establece autenticación

### Backend: Generación de JWT

**JwtTokenProvider (infrastructure/security/JwtTokenProvider.java):**
```java
@Component
public class JwtTokenProvider implements TokenProviderPort {
    @Override
    public String createToken(String subject, Map<String, Object> claims) {
        return Jwts.builder()
                .setIssuer(issuer)
                .setSubject(subject)  // Email del usuario
                .addClaims(claims)     // uid, role
                .setIssuedAt(Date.from(now))
                .setExpiration(Date.from(exp))
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
}
```

**AuthService (application/service/AuthService.java):**
```java
@Override
public String login(String email, String rawPassword) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
    
    if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
        throw new AuthenticationException("Invalid credentials");
    }
    
    Map<String, Object> claims = new HashMap<>();
    claims.put("uid", user.getId().toString());
    claims.put("role", user.getRole().name());  // USER o ADMIN
    
    return tokenProvider.createToken(user.getEmail(), claims);
}
```

### Backend: Validación de JWT

**JwtAuthenticationFilter (infrastructure/security/JwtAuthenticationFilter.java):**
```java
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, 
                                  HttpServletResponse response,
                                  FilterChain filterChain) {
        String header = request.getHeader("Authorization");
        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (tokenProvider.isValid(token)) {
                String subject = tokenProvider.getSubject(token);
                UserDetails principal = User.withUsername(subject)
                    .password("")
                    .authorities(Collections.emptyList())
                    .build();
                
                SecurityContextHolder.getContext()
                    .setAuthentication(
                        new UsernamePasswordAuthenticationToken(principal, null, ...)
                    );
            }
        }
        filterChain.doFilter(request, response);
    }
}
```

### Frontend: Gestión de Tokens

**TokenStorage (core/services/token-storage.ts):**
```typescript
export class TokenStorage {
  private static readonly KEY = 'token';

  static setToken(token: string) {
    sessionStorage.setItem(TokenStorage.KEY, token);  // ✅ SessionStorage
  }

  static getToken(): string | null {
    return sessionStorage.getItem(TokenStorage.KEY);
  }

  static clear() {
    sessionStorage.removeItem(TokenStorage.KEY);
  }
}
```

**¿Por qué SessionStorage y no LocalStorage?**
- ✅ **SessionStorage** se limpia al cerrar la pestaña (más seguro)
- ✅ Previene ataques XSS de larga duración
- ✅ Los tokens JWT tienen expiración de 120 minutos

### Frontend: Interceptor HTTP

**auth-token-interceptor.ts:**
```typescript
export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  const token = TokenStorage.getToken();
  
  if (token) {
    req = req.clone({ 
      setHeaders: { Authorization: `Bearer ${token}` } 
    });
  }
  
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      if (err.status === 401 || err.status === 403) {
        // Intentar refresh token
        return auth.refresh().pipe(
          switchMap(r => {
            session.setAuthenticated(r.token);
            return next(attachAuth(req, r.token));
          }),
          catchError(() => {
            session.clear();
            router.navigate(['/auth/login']);
            return throwError(() => err);
          })
        );
      }
      return throwError(() => err);
    })
  );
};
```

**✅ Ventajas:**
- Agrega token automáticamente a todas las peticiones
- Maneja refresh token automáticamente
- Redirige a login si el refresh falla

---

## 📝 3. CRUD COMPLETO

### Operaciones CRUD de Vehículos

**Create (POST /cars):**
```java
@PostMapping
public ResponseEntity<CarDtos.CarResponse> create(
        @Valid @RequestBody CarDtos.CreateCarRequest body, 
        HttpServletRequest request) {
    Long userId = AuthUtils.extractUserId(request, tokenProvider);
    
    Car created = carsService.create(
        userId, body.brand, body.model, body.year, 
        body.licensePlate, body.color
    );
    
    return ResponseEntity.ok(mapper.toResponse(created));
}
```

**Read (GET /cars y GET /cars/{id}):**
```java
@GetMapping
public ResponseEntity<List<CarDtos.CarResponse>> list(HttpServletRequest request) {
    Long userId = AuthUtils.extractUserId(request, tokenProvider);
    boolean admin = AuthUtils.isAdmin(request, tokenProvider);
    
    List<Car> cars;
    if (admin) {
        cars = carsService.listAll();  // Admin ve todos
    } else {
        cars = carsService.listByUser(userId);  // Usuario ve solo los suyos
    }
    
    return ResponseEntity.ok(cars.stream()
        .map(mapper::toResponse)
        .collect(Collectors.toList()));
}
```

**Update (PUT /cars/{id}):**
```java
@PutMapping("/{id}")
public ResponseEntity<CarDtos.CarResponse> update(...) {
    boolean admin = AuthUtils.isAdmin(request, tokenProvider);
    
    Car updated;
    if (admin) {
        updated = carsService.updateAdmin(id, ...);  // Admin puede editar cualquier auto
    } else {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        updated = carsService.update(userId, id, ...);  // Usuario solo los suyos
    }
    
    return ResponseEntity.ok(mapper.toResponse(updated));
}
```

**Delete (DELETE /cars/{id}):**
```java
@DeleteMapping("/{id}")
public ResponseEntity<CarDtos.DeleteCarResponse> delete(...) {
    if (admin) {
        carsService.deleteById(id);
    } else {
        Long userId = AuthUtils.extractUserId(request, tokenProvider);
        carsService.delete(userId, id);
    }
    
    return ResponseEntity.ok(new CarDtos.DeleteCarResponse(id));
}
```

### Validaciones de Negocio

**Validación de Placa Única:**
```java
@Override
public Car create(Long userId, String brand, String model, int year, 
                 String licensePlate, String color) {
    // ✅ Validación de negocio: placa debe ser única globalmente
    if (cars.existsByLicensePlate(licensePlate)) {
        throw new BusinessValidationException("License plate already exists");
    }
    
    Car car = new Car(null, userId, brand, model, year, licensePlate, color, Instant.now());
    return cars.save(car);
}
```

**✅ Ventaja:** Las reglas de negocio están en el servicio, no en el controlador ni en la BD.

---

## 🛡️ 4. ROLE-BASED ACCESS CONTROL (RBAC)

### Roles Implementados

**Role (domain/model/Role.java):**
```java
public enum Role {
    USER,   // Usuario normal: solo puede gestionar sus propios autos
    ADMIN   // Administrador: puede gestionar todos los usuarios y autos
}
```

### Autorización en Backend

**AdminController:**
```java
@RestController
@RequestMapping("/admin/users")
public class AdminController {
    private void requireAdmin(HttpServletRequest request) {
        Role role = AuthUtils.extractUserRole(request, tokenProvider);
        if (role != Role.ADMIN) {
            throw new AuthenticationException("Admin access required");
        }
    }
    
    @GetMapping
    public ResponseEntity<List<AdminDtos.UserResponse>> listAll(...) {
        requireAdmin(request);  // ✅ Verificación de rol
        return ResponseEntity.ok(adminService.listAll().stream()...);
    }
}
```

**CarController:**
```java
@GetMapping
public ResponseEntity<List<CarDtos.CarResponse>> list(...) {
    Long userId = AuthUtils.extractUserId(request, tokenProvider);
    boolean admin = AuthUtils.isAdmin(request, tokenProvider);
    
    List<Car> cars;
    if (admin) {
        cars = carsService.listAll();  // Admin ve todos
    } else {
        cars = carsService.listByUser(userId);  // Usuario solo los suyos
    }
    // ...
}
```

### Autorización en Frontend

**AuthSessionService (core/services/auth-session.ts):**
```typescript
@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  readonly isAuthenticated$ = new BehaviorSubject<boolean>(!!TokenStorage.getToken());
  readonly role$ = new BehaviorSubject<Role | null>(null);
  readonly isAdmin$ = new BehaviorSubject<boolean>(false);

  setAuthenticated(token: string) {
    TokenStorage.setToken(token);
    this.isAuthenticated$.next(true);
    this.updateRole();  // Actualiza rol desde JWT
  }

  get isCurrentUserAdmin(): boolean {
    return this.isAdmin$.value;
  }
}
```

**Admin Guard (core/guards/admin.ts):**
```typescript
export const adminGuard: CanActivateFn = (route, state) => {
  const session = inject(AuthSessionService);
  
  if (!session.isCurrentUserAdmin) {
    inject(Router).navigate(['/dashboard']);
    return false;
  }
  
  return true;
};
```

**Uso en Rutas (app.routes.ts):**
```typescript
{
  path: 'admin',
  canActivate: [authGuard, adminGuard],  // ✅ Doble protección
  children: [
    {
      path: 'users',
      loadComponent: () => import('./features/admin/pages/users-list/users-list')
    }
  ]
}
```

**Condicional en Templates (app.html):**
```html
@if (session.isAuthenticated$ | async) {
  <nav>
    <a routerLink="/dashboard">Dashboard</a>
    <a routerLink="/cars">Autos</a>
    
    @if (session.isCurrentUserAdmin) {
      <a routerLink="/admin/users">Administración</a>  <!-- Solo para ADMIN -->
    }
    
    <a routerLink="/auth/profile">Perfil</a>
  </nav>
}
```

---

## 🎨 5. BUENAS PRÁCTICAS EN ANGULAR

### 1. Guards para Protección de Rutas

**Auth Guard (core/guards/auth.ts):**
```typescript
export const authGuard: CanActivateFn = (route, state) => {
  const session = inject(AuthSessionService);
  const router = inject(Router);
  
  if (!session.isAuthenticated$.value) {
    router.navigate(['/auth/login']);
    return false;
  }
  
  return true;
};
```

**✅ Ventaja:** Protege rutas automáticamente antes de cargar componentes.

### 2. Reactive Programming con RxJS

**BehaviorSubject para Estado Reactivo:**
```typescript
export class AuthSessionService {
  readonly isAuthenticated$ = new BehaviorSubject<boolean>(!!TokenStorage.getToken());
  readonly role$ = new BehaviorSubject<Role | null>(null);
  readonly isAdmin$ = new BehaviorSubject<boolean>(false);
  
  // Los componentes se suscriben y se actualizan automáticamente
}
```

**Uso en Templates:**
```html
@if (session.isAuthenticated$ | async) {
  <!-- Contenido solo para usuarios autenticados -->
}
```

### 3. Lazy Loading de Módulos

**app.routes.ts:**
```typescript
{
  path: 'dashboard',
  canActivate: [authGuard],
  loadComponent: () => import('./features/dashboard/dashboard')
    .then(m => m.Dashboard)  // ✅ Carga solo cuando se necesita
}
```

**✅ Ventaja:** Reduce el tamaño inicial del bundle, mejora tiempo de carga.

### 4. Servicios Inyectables

**Patrón Singleton:**
```typescript
@Injectable({ providedIn: 'root' })  // ✅ Una sola instancia en toda la app
export class AuthSessionService {
  // ...
}
```

### 5. Interceptors HTTP

**Intercepta todas las peticiones:**
```typescript
export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  // Agrega token automáticamente
  // Maneja errores 401/403
  // Implementa refresh token
};
```

**Registro en app.config.ts:**
```typescript
export const appConfig: ApplicationConfig = {
  providers: [
    provideHttpClient(withInterceptors([authTokenInterceptor])),
    // ...
  ]
};
```

---

## 🔧 6. BUENAS PRÁCTICAS EN SPRING BOOT

### 1. Manejo Centralizado de Excepciones

**GlobalExceptionHandler (infrastructure/exception/GlobalExceptionHandler.java):**
```java
@ControllerAdvice
public class GlobalExceptionHandler {
    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(UserNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleUserNotFound(UserNotFoundException ex) {
        logger.debug("User not found: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.NOT_FOUND, "Not Found", ex.getMessage());
    }

    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessValidation(BusinessValidationException ex) {
        logger.warn("Business validation error: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }

    // Respuestas consistentes para toda la API
    private ResponseEntity<Map<String, Object>> buildErrorResponse(...) {
        Map<String, Object> body = new HashMap<>();
        body.put("error", error);
        body.put("message", message);
        body.put("timestamp", Instant.now());
        body.put("status", status.value());
        return ResponseEntity.status(status).body(body);
    }
}
```

**✅ Ventaja:** Todas las excepciones se manejan de forma consistente.

### 2. Excepciones de Dominio Específicas

**Jerarquía de Excepciones:**
```
DomainException (base)
├── UserNotFoundException
├── CarNotFoundException
├── AuthenticationException
└── BusinessValidationException
```

**✅ Ventaja:** Manejo granular de errores según el tipo.

### 3. Logging Profesional con SLF4J

**En lugar de System.out.println:**
```java
private static final Logger logger = LoggerFactory.getLogger(CarController.class);

@GetMapping
public ResponseEntity<List<CarDtos.CarResponse>> list(...) {
    logger.debug("GET /cars - userId={}, isAdmin={}", userId, admin);
    // ...
    logger.info("Car created: id={}, userId={}", created.getId(), userId);
}
```

**✅ Ventaja:** Control de nivel de logs, mejor para debugging y producción.

### 4. Validaciones con Bean Validation

**DTOs con Validaciones:**
```java
public static class CreateCarRequest {
    @NotBlank(message = "Brand is required")
    private String brand;
    
    @Min(value = 1900, message = "Year must be at least 1900")
    @Max(value = 2100, message = "Year must be at most 2100")
    private int year;
    
    @NotBlank(message = "License plate is required")
    @Pattern(regexp = "^[A-Z0-9]{3,8}$", message = "Invalid license plate format")
    private String licensePlate;
}
```

**✅ Ventaja:** Validaciones automáticas en el controlador.

### 5. Utilidades para Reducir Duplicación

**AuthUtils (infrastructure/web/util/AuthUtils.java):**
```java
public class AuthUtils {
    public static Long extractUserId(HttpServletRequest request, TokenProviderPort tokenProvider) {
        String token = extractToken(request);
        return Long.parseLong(tokenProvider.getClaim(token, "uid", String.class));
    }
    
    public static boolean isAdmin(HttpServletRequest request, TokenProviderPort tokenProvider) {
        String token = extractToken(request);
        String role = tokenProvider.getClaim(token, "role", String.class);
        return Role.ADMIN.name().equals(role);
    }
}
```

**✅ Ventaja:** Código reutilizable, más fácil de mantener.

### 6. Transacciones para Operaciones Atómicas

**AdminService:**
```java
@Override
@Transactional  // ✅ Operación atómica
public void delete(Long userId) {
    if (!userRepository.findById(userId).isPresent()) {
        throw new UserNotFoundException(userId);
    }
    
    // Eliminar todos los carros del usuario antes de eliminar el usuario
    carRepository.deleteByUserId(userId);
    
    // Ahora eliminar el usuario
    userRepository.deleteById(userId);
    
    // Si algo falla, todo se revierte (rollback)
}
```

**✅ Ventaja:** Consistencia de datos garantizada.

### 7. Migraciones de Base de Datos con Flyway

**V1__init.sql:**
```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    email NVARCHAR(255) UNIQUE NOT NULL,
    password_hash NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(255) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

CREATE TABLE cars (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    user_id BIGINT NOT NULL,
    brand NVARCHAR(100) NOT NULL,
    model NVARCHAR(100) NOT NULL,
    year INT NOT NULL,
    plate_number NVARCHAR(20) UNIQUE NOT NULL,
    color NVARCHAR(50) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE(),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

**V2__add_roles.sql:**
```sql
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('users') AND name = 'role')
BEGIN
    ALTER TABLE users ADD role NVARCHAR(20) NOT NULL DEFAULT 'USER';
END
GO

IF NOT EXISTS (SELECT * FROM sys.check_constraints WHERE name = 'CK_users_role')
BEGIN
    ALTER TABLE users ADD CONSTRAINT CK_users_role CHECK (role IN ('USER', 'ADMIN'));
END
GO
```

**✅ Ventaja:** Versionado de esquema de BD, fácil de reproducir en otros entornos.

---

## 🔒 7. SEGURIDAD

### 1. Contraseñas Hasheadas con BCrypt

**PasswordHasherPort (domain/ports/out/PasswordHasherPort.java):**
```java
public interface PasswordHasherPort {
    String hash(String rawPassword);
    boolean matches(String rawPassword, String hash);
}
```

**Implementación con BCrypt:**
```java
@Component
public class BcryptPasswordHasher implements PasswordHasherPort {
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
    
    @Override
    public String hash(String rawPassword) {
        return encoder.encode(rawPassword);
    }
    
    @Override
    public boolean matches(String rawPassword, String hash) {
        return encoder.matches(rawPassword, hash);
    }
}
```

**✅ Ventaja:** Las contraseñas nunca se almacenan en texto plano.

### 2. Configuración de Seguridad

**SecurityConfig:**
```java
@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable())  // Para desarrollo, CORS maneja seguridad
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // ✅ Sin sesiones
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**", "/error").permitAll()  // Rutas públicas
                .anyRequest().authenticated()  // Resto requiere autenticación
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
```

**✅ Ventaja:** Autenticación stateless con JWT, escalable.

### 3. CORS Configurado

```java
@Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.addAllowedOriginPattern("http://localhost:4200");
    config.addAllowedHeader("*");
    config.addAllowedMethod("*");
    config.setAllowCredentials(true);
    
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
```

---

## 📊 8. ARQUITECTURA DEL FRONTEND

### Estructura de Carpetas

```
carhub-frontend/src/app/
├── core/                      # 🟢 Código compartido/core
│   ├── guards/               # Protección de rutas
│   ├── interceptors/        # Interceptores HTTP
│   └── services/            # Servicios compartidos
│
└── features/                 # 🟡 Funcionalidades por dominio
    ├── auth/                # Módulo de autenticación
    │   └── pages/
    │       ├── login/
    │       ├── register/
    │       └── profile/
    ├── cars/                # Módulo de vehículos
    │   └── pages/
    │       ├── cars-list/
    │       └── car-form/
    ├── admin/               # Módulo de administración
    │   └── pages/
    │       └── users-list/
    └── dashboard/           # Dashboard
```

**✅ Ventaja:** Separación clara por funcionalidad, fácil de escalar.

---

## 🎯 PUNTOS CLAVE PARA LA PRESENTACIÓN

### 1. **Arquitectura Hexagonal**
- ✅ Separación clara de capas (Domain, Application, Infrastructure)
- ✅ Dominio independiente de tecnologías
- ✅ Puertos y adaptadores bien definidos
- ✅ Fácil de testear y mantener

### 2. **JWT Completo**
- ✅ Generación con claims (uid, role)
- ✅ Validación en cada request
- ✅ Refresh tokens para renovación automática
- ✅ SessionStorage para almacenamiento seguro

### 3. **CRUD Robusto**
- ✅ Validaciones de negocio (placa única)
- ✅ Autorización por roles (USER vs ADMIN)
- ✅ Respuestas consistentes
- ✅ Manejo de errores centralizado

### 4. **Angular Moderno**
- ✅ Guards para protección de rutas
- ✅ Interceptors para HTTP
- ✅ Reactive Programming (RxJS)
- ✅ Lazy loading de componentes
- ✅ SessionStorage para estado

### 5. **Spring Boot Profesional**
- ✅ Manejo de excepciones centralizado
- ✅ Logging con SLF4J
- ✅ Validaciones con Bean Validation
- ✅ Transacciones para consistencia
- ✅ Flyway para migraciones

### 6. **Seguridad**
- ✅ Contraseñas hasheadas (BCrypt)
- ✅ Autenticación stateless (JWT)
- ✅ CORS configurado
- ✅ Validaciones de acceso por roles

---

## 💡 PREGUNTAS FRECUENTES Y RESPUESTAS

### ¿Por qué Arquitectura Hexagonal?
**Respuesta:** Permite cambiar tecnologías (BD, frameworks) sin afectar la lógica de negocio. El dominio es independiente y testeable.

### ¿Por qué SessionStorage y no LocalStorage?
**Respuesta:** SessionStorage se limpia al cerrar la pestaña, reduciendo el riesgo de ataques XSS. Los tokens JWT tienen expiración corta (120 min).

### ¿Cómo manejas el refresh token?
**Respuesta:** El interceptor HTTP detecta errores 401/403 e intenta renovar el token automáticamente usando el refresh token. Si falla, redirige al login.

### ¿Cómo validas que un usuario solo vea sus autos?
**Respuesta:** En el servicio `CarsService.listByUser(userId)`, filtro por `userId`. Los admins tienen acceso especial a través de `listAll()`.

### ¿Cómo garantizas la unicidad de las placas?
**Respuesta:** Validación en el servicio usando `existsByLicensePlate()` antes de crear/actualizar. Si existe, lanzo `BusinessValidationException`.

### ¿Cómo manejas errores de forma consistente?
**Respuesta:** Con `GlobalExceptionHandler` que captura todas las excepciones y retorna respuestas JSON consistentes con estructura `{error, message, timestamp, status}`.

---

## 📈 MEJORAS FUTURAS (Opcional mencionar)

1. **Tests Unitarios y de Integración**
   - JUnit para backend
   - Jasmine/Karma para frontend

2. **Documentación API**
   - Swagger/OpenAPI

3. **Optimizaciones**
   - Caché de consultas frecuentes
   - Paginación en listados grandes

4. **Monitoreo**
   - Logging estructurado (JSON)
   - Métricas de rendimiento

---

## ✅ CHECKLIST DE PRESENTACIÓN

- [ ] Demostrar registro y login
- [ ] Mostrar CRUD de vehículos
- [ ] Explicar arquitectura hexagonal con diagrama
- [ ] Mostrar código de dominio puro (sin dependencias)
- [ ] Explicar JWT y cómo se genera/valida
- [ ] Mostrar SessionStorage en DevTools
- [ ] Demostrar roles (USER vs ADMIN)
- [ ] Mostrar manejo de errores (404, 401, validaciones)
- [ ] Explicar Guards en Angular
- [ ] Mostrar Interceptor HTTP
- [ ] Explicar transacciones en eliminación de usuarios
- [ ] Mostrar migraciones de Flyway

---

**¡Éxito en tu presentación! 🚀**

