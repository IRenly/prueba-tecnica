# CarHub - API REST para Gestión de Vehículos

## Descripción
API RESTful para la gestión de vehículos, construida con Spring Boot y arquitectura hexagonal. Incluye autenticación basada en JWT y CRUD completo de autos.

## Arquitectura Hexagonal
- **Domain**: Modelos puros (`User`, `Car`) y puertos de entrada/salida
- **Application**: Servicios que implementan casos de uso (`AuthService`, `CarsService`)
- **Infrastructure**: Adaptadores (persistence, security, web, config)

## Tecnologías
- Spring Boot 3.5.7
- Spring Security + JWT
- Spring Data JPA
- SQL Server
- Flyway (migraciones)
- MapStruct (mappers)
- Lombok

## Requisitos Previos
1. SQL Server 2019+ instalado y corriendo
2. Java 21 o superior
3. Maven (incluido como wrapper)

## Configuración de Base de Datos

### Opción 1: Variables de Entorno (Recomendado)

1. Crea la base de datos:
```sql
CREATE DATABASE carhub;
```

2. Configura las variables de entorno según tu sistema:

**En Windows (PowerShell):**
```powershell
$env:DB_HOST="localhost"
$env:DB_PORT="1433"
$env:DB_NAME="carhub"
$env:DB_USERNAME="sa"
$env:DB_PASSWORD="tu_password_seguro"
$env:JWT_SECRET="tu-secret-key-super-larga-minimo-256-bits"
```

**En Linux/Mac:**
```bash
export DB_HOST=localhost
export DB_PORT=1433
export DB_NAME=carhub
export DB_USERNAME=sa
export DB_PASSWORD=tu_password_seguro
export JWT_SECRET=tu-secret-key-super-larga-minimo-256-bits
```

3. Ver el archivo `env.example.txt` para todas las variables disponibles.

### Opción 2: Archivo .env

1. Copia el archivo `env.example.txt` y renómbralo como `.env`
2. Edita las variables con tus credenciales
3. Carga las variables antes de ejecutar:
```bash
# Linux/Mac
export $(cat .env | xargs)

# Windows (PowerShell)
Get-Content .env | ForEach-Object { $name, $value = $_.split('='); Set-Item -Path env:$name -Value $value }
```

## Ejecución

### Opción 1: Usando Maven Wrapper
```bash
# Compilar
.\mvnw clean compile

# Ejecutar
.\mvnw spring-boot:run
```

### Opción 2: Usando Maven
```bash
# Compilar
mvn clean compile

# Ejecutar
mvn spring-boot:run
```

La aplicación estará disponible en: `http://localhost:8080`

## Endpoints

### Autenticación (Públicos)

#### Registrar Usuario
```http
POST /auth/register
Content-Type: application/json

{
  "email": "usuario@example.com",
  "password": "password123",
  "fullName": "Juan Pérez"
}
```

#### Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "usuario@example.com",
  "password": "password123"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

### Autos (Protegidos - Requieren JWT)

#### Listar Autos
```http
GET /cars
Authorization: Bearer {token}
```

#### Crear Auto
```http
POST /cars
Authorization: Bearer {token}
Content-Type: application/json

{
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2020,
  "licensePlate": "ABC123",
  "color": "Rojo"
}
```

#### Actualizar Auto
```http
PUT /cars/{id}
Authorization: Bearer {token}
Content-Type: application/json

{
  "brand": "Toyota",
  "model": "Corolla",
  "year": 2021,
  "licensePlate": "ABC123",
  "color": "Azul"
}
```

#### Eliminar Auto
```http
DELETE /cars/{id}
Authorization: Bearer {token}
```

## Ejemplo de Uso con cURL

1. Registrar usuario:
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123","fullName":"Test User"}'
```

2. Login y obtener token:
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@test.com","password":"test123"}'
```

3. Guarda el token recibido y usa it para operaciones CRUD:
```bash
# Listar autos
curl -X GET http://localhost:8080/cars \
  -H "Authorization: Bearer {TU_TOKEN_AQUI}"

# Crear auto
curl -X POST http://localhost:8080/cars \
  -H "Authorization: Bearer {TU_TOKEN_AQUI}" \
  -H "Content-Type: application/json" \
  -d '{"brand":"Toyota","model":"Corolla","year":2020,"licensePlate":"ABC123","color":"Rojo"}'
```

## Colección Postman
Incluye una colección Postman con ejemplos de todos los endpoints en la carpeta `postman/` (opcional).

## Notas de Seguridad
- Las contraseñas se almacenan hasheadas con BCrypt
- JWT tokens expiran en 120 minutos (configurable)
- Todos los endpoints de autos requieren autenticación JWT válida
- Los usuarios solo pueden ver/modificar sus propios autos
- **IMPORTANTE**: Cambia el `JWT_SECRET` por defecto en producción

## Despliegue en Producción

### Configurar Variables de Entorno

**Heroku:**
```bash
heroku config:set DB_HOST=your-host
heroku config:set DB_PASSWORD=your-password
heroku config:set JWT_SECRET=your-production-secret-key
```

**Docker:**
```dockerfile
ENV JWT_SECRET=your-production-secret-key
ENV DB_PASSWORD=your-password
```

**AWS/Azure/GCP:**
Configura las variables en la consola de administración de tu servicio (EC2, App Service, Cloud Run, etc.)

### Generar JWT Secret Seguro
```bash
# Usa un generador de claves seguro (min 256 bits)
openssl rand -base64 32
```

## Desacoplamiento de Nombres
- **Dominio**: `licensePlate`
- **Backend DTO**: `licensePlate`
- **Base de Datos**: `plate_number`

Este desacoplamiento permite cambiar la estructura de BD sin afectar el dominio ni los contratos externos.

## Archivos Importantes
- `application.yml`: Configuración base (usa variables de entorno)
- `env.example.txt`: Ejemplo de variables de entorno
- `.gitignore`: Excluye archivos `.env` con credenciales
- `db/migration/V1__init.sql`: Schema de base de datos

