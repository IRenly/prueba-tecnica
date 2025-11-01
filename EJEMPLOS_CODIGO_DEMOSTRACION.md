# 📋 EJEMPLOS DE CÓDIGO PARA DEMOSTRAR

## 🏗️ ARQUITECTURA HEXAGONAL

### 1. Dominio Puro (Sin Dependencias)

```java
// domain/model/Car.java
public class Car {
    private Long id;
    private Long userId;
    private String licensePlate;  // ← Nombre en dominio
    // NO hay anotaciones @Entity, @Column, etc.
    // NO depende de Spring, JPA, nada
}
```

**🎯 Punto a destacar:** "Este modelo es 100% puro Java, sin dependencias externas. Puedo testearlo sin necesidad de Spring Boot."

---

### 2. Caso de Uso (Interfaz)

```java
// domain/ports/in/cars/CreateCarUseCase.java
public interface CreateCarUseCase {
    Car create(Long userId, String brand, String model, int year, 
               String licensePlate, String color);
}
```

**🎯 Punto a destacar:** "Esta interfaz define QUÉ necesito hacer, no CÓMO lo hago. Es un contrato del dominio."

---

### 3. Implementación del Caso de Uso

```java
// application/service/CarsService.java
public class CarsService implements CreateCarUseCase {
    private final CarRepositoryPort cars;  // ← Puerto, no implementación
    
    @Override
    public Car create(Long userId, String brand, String model, int year, 
                     String licensePlate, String color) {
        // ✅ Validación de negocio
        if (cars.existsByLicensePlate(licensePlate)) {
            throw new BusinessValidationException("License plate already exists");
        }
        
        Car car = new Car(null, userId, brand, model, year, licensePlate, color, Instant.now());
        return cars.save(car);
    }
}
```

**🎯 Punto a destacar:** "El servicio usa `CarRepositoryPort`, que es una interfaz. No sabe si es JPA, MongoDB, o archivos. Solo sabe que necesita guardar un Car."

---

### 4. Adaptador de Persistencia

```java
// infrastructure/persistence/adapter/CarRepositoryAdapter.java
@Component
public class CarRepositoryAdapter implements CarRepositoryPort {
    private final CarJpaRepository jpa;  // ← Implementación específica de JPA
    private final DomainEntityMapper mapper;
    
    @Override
    public Car save(Car car) {
        CarEntity entity = mapper.toEntity(car);  // ← Convierte dominio a entidad
        CarEntity saved = jpa.save(entity);
        return mapper.toDomain(saved);  // ← Convierte entidad a dominio
    }
}
```

**🎯 Punto a destacar:** "Este adaptador es el único que conoce JPA. Si cambio de JPA a otro ORM, solo modifico este archivo."

---

### 5. Mapper (Desacoplamiento de Nombres)

```java
// infrastructure/persistence/mapper/DomainEntityMapper.java
@Mapper(componentModel = "spring")
public interface DomainEntityMapper {
    // Dominio usa "licensePlate", BD usa "plateNumber"
    @Mapping(target = "plateNumber", source = "licensePlate")
    CarEntity toEntity(Car car);
    
    @Mapping(target = "licensePlate", source = "plateNumber")
    Car toDomain(CarEntity entity);
}
```

**🎯 Punto a destacar:** "El dominio puede usar nombres diferentes a la BD. Si cambio la estructura de BD, solo modifico el mapper."

---

## 🔐 JWT AUTHENTICATION

### 1. Generación de Token (Backend)

```java
// application/service/AuthService.java
@Override
public String login(String email, String rawPassword) {
    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new AuthenticationException("Invalid credentials"));
    
    if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
        throw new AuthenticationException("Invalid credentials");
    }
    
    // ✅ Crear claims con información del usuario
    Map<String, Object> claims = new HashMap<>();
    claims.put("uid", user.getId().toString());
    claims.put("role", user.getRole().name());  // USER o ADMIN
    
    return tokenProvider.createToken(user.getEmail(), claims);
}
```

**🎯 Punto a destacar:** "El token incluye el ID y el rol del usuario. Esto evita consultar la BD en cada request."

---

### 2. Validación en Cada Request

```java
// infrastructure/security/JwtAuthenticationFilter.java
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
                String subject = tokenProvider.getSubject(token);  // Email
                UserDetails principal = User.withUsername(subject)
                    .password("")
                    .authorities(Collections.emptyList())
                    .build();
                
                // ✅ Establecer autenticación en Spring Security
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

**🎯 Punto a destacar:** "Este filtro se ejecuta en cada request. Valida el token y establece la autenticación en Spring Security."

---

### 3. SessionStorage (Frontend)

```typescript
// core/services/token-storage.ts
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

**🎯 Punto a destacar:** "SessionStorage es más seguro que LocalStorage porque se limpia al cerrar la pestaña."

**💡 Demo:** Abrir DevTools → Application → Session Storage → Mostrar el token almacenado.

---

### 4. Interceptor HTTP (Frontend)

```typescript
// core/interceptors/auth-token-interceptor.ts
export const authTokenInterceptor: HttpInterceptorFn = (req, next) => {
  const token = TokenStorage.getToken();
  
  // ✅ Agregar token automáticamente a todas las peticiones
  if (token) {
    req = req.clone({ 
      setHeaders: { Authorization: `Bearer ${token}` } 
    });
  }
  
  return next(req).pipe(
    catchError((err: HttpErrorResponse) => {
      // ✅ Manejar refresh token automáticamente
      if (err.status === 401 || err.status === 403) {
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

**🎯 Punto a destacar:** "El interceptor agrega el token automáticamente y maneja el refresh cuando expira. Todo es transparente para los componentes."

---

## 📝 CRUD Y VALIDACIONES

### 1. Validación de Negocio

```java
// application/service/CarsService.java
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

**🎯 Punto a destacar:** "Las validaciones están en el servicio, no en el controlador ni en la BD. Esto mantiene la lógica de negocio centralizada."

**💡 Demo:** Intentar crear dos autos con la misma placa → Mostrar error 400.

---

### 2. Filtrado por Usuario vs Admin

```java
// infrastructure/web/controller/CarController.java
@GetMapping
public ResponseEntity<List<CarDtos.CarResponse>> list(HttpServletRequest request) {
    Long userId = AuthUtils.extractUserId(request, tokenProvider);
    boolean admin = AuthUtils.isAdmin(request, tokenProvider);
    
    List<Car> cars;
    if (admin) {
        cars = carsService.listAll();  // ✅ Admin ve todos
    } else {
        cars = carsService.listByUser(userId);  // ✅ Usuario solo los suyos
    }
    
    return ResponseEntity.ok(cars.stream()
        .map(mapper::toResponse)
        .collect(Collectors.toList()));
}
```

**🎯 Punto a destacar:** "El userId viene del JWT, así que no puede ser manipulado. Los admins tienen acceso especial."

**💡 Demo:** Mostrar lista como usuario normal → Mostrar lista como admin.

---

### 3. Manejo de Errores Centralizado

```java
// infrastructure/exception/GlobalExceptionHandler.java
@ControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessValidationException.class)
    public ResponseEntity<Map<String, Object>> handleBusinessValidation(
            BusinessValidationException ex) {
        logger.warn("Business validation error: {}", ex.getMessage());
        return buildErrorResponse(HttpStatus.BAD_REQUEST, "Bad Request", ex.getMessage());
    }
    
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

**🎯 Punto a destacar:** "Todas las excepciones retornan respuestas JSON consistentes. No necesito manejar errores en cada controlador."

**💡 Demo:** Mostrar respuesta de error en Postman → Estructura consistente.

---

## 🛡️ ROLE-BASED ACCESS CONTROL

### 1. Verificación de Rol en Backend

```java
// infrastructure/web/util/AuthUtils.java
public class AuthUtils {
    public static boolean isAdmin(HttpServletRequest request, TokenProviderPort tokenProvider) {
        String token = extractToken(request);
        String role = tokenProvider.getClaim(token, "role", String.class);
        return Role.ADMIN.name().equals(role);
    }
}
```

**🎯 Punto a destacar:** "El rol viene del JWT, así que no necesito consultar la BD en cada request."

---

### 2. Protección de Endpoints Admin

```java
// infrastructure/web/controller/AdminController.java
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
        return ResponseEntity.ok(...);
    }
}
```

**🎯 Punto a destacar:** "Cada endpoint admin verifica el rol antes de procesar."

---

### 3. Guard en Angular (Frontend)

```typescript
// core/guards/admin.ts
export const adminGuard: CanActivateFn = (route, state) => {
  const session = inject(AuthSessionService);
  
  if (!session.isCurrentUserAdmin) {
    inject(Router).navigate(['/dashboard']);
    return false;
  }
  
  return true;
};
```

**🎯 Punto a destacar:** "El guard protege la ruta antes de cargar el componente. Si no es admin, redirige al dashboard."

---

### 4. Estado Reactivo de Roles

```typescript
// core/services/auth-session.ts
@Injectable({ providedIn: 'root' })
export class AuthSessionService {
  readonly isAuthenticated$ = new BehaviorSubject<boolean>(!!TokenStorage.getToken());
  readonly role$ = new BehaviorSubject<Role | null>(null);
  readonly isAdmin$ = new BehaviorSubject<boolean>(false);

  setAuthenticated(token: string) {
    TokenStorage.setToken(token);
    this.isAuthenticated$.next(true);
    this.updateRole();  // ✅ Actualiza rol desde JWT
  }
  
  get isCurrentUserAdmin(): boolean {
    return this.isAdmin$.value;
  }
}
```

**🎯 Punto a destacar:** "El estado es reactivo. Cuando cambia el token, automáticamente se actualiza el rol."

---

## 🎨 ANGULAR BUENAS PRÁCTICAS

### 1. Guards para Protección

```typescript
// core/guards/auth.ts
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

**🎯 Punto a destacar:** "El guard protege rutas automáticamente antes de cargar componentes."

---

### 2. Lazy Loading

```typescript
// app.routes.ts
{
  path: 'dashboard',
  canActivate: [authGuard],
  loadComponent: () => import('./features/dashboard/dashboard')
    .then(m => m.Dashboard)  // ✅ Carga solo cuando se necesita
}
```

**🎯 Punto a destacar:** "El componente se carga solo cuando se accede a la ruta. Reduce el tamaño inicial del bundle."

---

### 3. Reactive Programming

```typescript
// core/services/auth-session.ts
readonly isAuthenticated$ = new BehaviorSubject<boolean>(!!TokenStorage.getToken());
readonly role$ = new BehaviorSubject<Role | null>(null);

// Los componentes se suscriben y se actualizan automáticamente
```

**🎯 Punto a destacar:** "Los componentes se actualizan automáticamente cuando cambia el estado de autenticación."

---

## 🔧 SPRING BOOT BUENAS PRÁCTICAS

### 1. Logging Profesional

```java
// infrastructure/web/controller/CarController.java
private static final Logger logger = LoggerFactory.getLogger(CarController.class);

@GetMapping
public ResponseEntity<List<CarDtos.CarResponse>> list(...) {
    logger.debug("GET /cars - userId={}, isAdmin={}", userId, admin);
    // ...
    logger.info("Car created: id={}, userId={}", created.getId(), userId);
}
```

**🎯 Punto a destacar:** "Uso SLF4J en lugar de System.out.println. Permite controlar niveles de log."

---

### 2. Transacciones

```java
// application/service/AdminService.java
@Override
@Transactional  // ✅ Operación atómica
public void delete(Long userId) {
    if (!userRepository.findById(userId).isPresent()) {
        throw new UserNotFoundException(userId);
    }
    
    // Eliminar todos los carros del usuario
    carRepository.deleteByUserId(userId);
    
    // Eliminar el usuario
    userRepository.deleteById(userId);
    
    // Si algo falla, todo se revierte (rollback)
}
```

**🎯 Punto a destacar:** "Si falla la eliminación de autos, no se elimina el usuario. Todo o nada."

---

### 3. Migraciones con Flyway

```sql
-- V1__init.sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY IDENTITY(1,1),
    email NVARCHAR(255) UNIQUE NOT NULL,
    password_hash NVARCHAR(255) NOT NULL,
    full_name NVARCHAR(255) NOT NULL,
    created_at DATETIME2 NOT NULL DEFAULT GETDATE()
);

-- V2__add_roles.sql
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('users') AND name = 'role')
BEGIN
    ALTER TABLE users ADD role NVARCHAR(20) NOT NULL DEFAULT 'USER';
END
```

**🎯 Punto a destacar:** "Flyway versiona el esquema de BD. Fácil de reproducir en otros entornos."

---

## 💡 DEMOS SUGERIDOS

### Demo 1: Arquitectura Hexagonal
1. Mostrar `domain/model/Car.java` (sin anotaciones)
2. Mostrar `infrastructure/persistence/entity/CarEntity.java` (con @Entity)
3. Explicar que el dominio no sabe de JPA

### Demo 2: JWT
1. Login en Postman
2. Copiar token
3. Decodificar en jwt.io
4. Mostrar claims (uid, role)

### Demo 3: SessionStorage
1. Login en Angular
2. Abrir DevTools → Application → Session Storage
3. Mostrar token almacenado

### Demo 4: Validaciones
1. Intentar crear auto con placa duplicada
2. Mostrar error 400 con mensaje claro

### Demo 5: Roles
1. Login como usuario normal
2. Intentar acceder a /admin/users → Redirige
3. Login como admin
4. Acceder a /admin/users → Funciona

### Demo 6: Manejo de Errores
1. Intentar acceder a auto inexistente
2. Mostrar respuesta JSON consistente
3. Mostrar código del GlobalExceptionHandler

---

**¡Éxito en tu presentación! 🚀**

