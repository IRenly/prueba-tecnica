-- Agregar campo role a la tabla users
-- Script idempotente que puede ejecutarse múltiples veces

-- Verificar si la columna ya existe antes de hacer cualquier operación
IF NOT EXISTS (SELECT * FROM sys.columns WHERE object_id = OBJECT_ID('users') AND name = 'role')
BEGIN
    -- Agregar columna como NULL primero
    ALTER TABLE users ADD role NVARCHAR(20) NULL;
    
    -- Actualizar usuarios existentes
    UPDATE users SET role = 'USER' WHERE role IS NULL;
    
    -- Hacer la columna NOT NULL
    ALTER TABLE users ALTER COLUMN role NVARCHAR(20) NOT NULL;
    
    -- Agregar constraint para valores válidos
    IF NOT EXISTS (SELECT * FROM sys.check_constraints WHERE name = 'CK_users_role')
    BEGIN
        ALTER TABLE users ADD CONSTRAINT CK_users_role CHECK (role IN ('USER', 'ADMIN'));
    END
    
    -- Crear índice para búsquedas por rol
    IF NOT EXISTS (SELECT * FROM sys.indexes WHERE name = 'IX_users_role' AND object_id = OBJECT_ID('users'))
    BEGIN
        CREATE INDEX IX_users_role ON users(role);
    END
END
