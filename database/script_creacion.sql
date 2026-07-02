-- ============================================================
-- KevGestion - Script de creacion de Base de Datos (SQL Server 2019)
-- Ejecutar en SQL Server Management Studio 19
-- ============================================================

CREATE DATABASE KevGestionDB;
GO

USE KevGestionDB;
GO

-- ------------------------------------------------------------
-- Tabla USUARIO (login del sistema, RF05/RF08)
-- ------------------------------------------------------------
CREATE TABLE Usuario (
    id_usuario         INT IDENTITY(1,1) PRIMARY KEY,
    username           VARCHAR(50)  NOT NULL UNIQUE,
    password_hash      VARCHAR(64)  NOT NULL,     -- SHA-256 en hexadecimal
    nombre_completo    VARCHAR(120) NOT NULL,
    rol                VARCHAR(20)  NOT NULL CHECK (rol IN ('ADMINISTRADOR','MEDICO','ASISTENTE')),
    activo              BIT NOT NULL DEFAULT 1,
    intentos_fallidos   INT NOT NULL DEFAULT 0,
    bloqueado           BIT NOT NULL DEFAULT 0,
    fecha_creacion      DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- ------------------------------------------------------------
-- Tabla PACIENTE (RF01, RF02, RF03)
-- ------------------------------------------------------------
CREATE TABLE Paciente (
    id_paciente        INT IDENTITY(1,1) PRIMARY KEY,
    dni                CHAR(8) NOT NULL UNIQUE,
    nombres            VARCHAR(100) NOT NULL,
    apellidos          VARCHAR(100) NOT NULL,
    fecha_nacimiento   DATE NOT NULL,
    sexo               CHAR(1) NOT NULL CHECK (sexo IN ('M','F')),
    telefono           VARCHAR(20)  NULL,
    direccion          VARCHAR(200) NULL,
    correo             VARCHAR(100) NULL,
    activo             BIT NOT NULL DEFAULT 1,     -- eliminacion logica
    fecha_registro     DATETIME NOT NULL DEFAULT GETDATE()
);
GO

-- ------------------------------------------------------------
-- Tabla DIAGNOSTICO
-- ------------------------------------------------------------
CREATE TABLE Diagnostico (
    id_diagnostico     INT IDENTITY(1,1) PRIMARY KEY,
    codigo_cie10       VARCHAR(10)  NULL,
    descripcion        VARCHAR(250) NOT NULL,
    observaciones      VARCHAR(250) NULL
);
GO

-- ------------------------------------------------------------
-- Tabla TRATAMIENTO
-- ------------------------------------------------------------
CREATE TABLE Tratamiento (
    id_tratamiento     INT IDENTITY(1,1) PRIMARY KEY,
    medicamento        VARCHAR(150) NOT NULL,
    dosis              VARCHAR(50)  NULL,
    frecuencia         VARCHAR(50)  NULL,
    duracion           VARCHAR(50)  NULL,
    indicaciones       VARCHAR(250) NULL
);
GO

-- ------------------------------------------------------------
-- Tabla HISTORIA CLINICA (RF04)
-- ------------------------------------------------------------
CREATE TABLE HistoriaClinica (
    id_historia            INT IDENTITY(1,1) PRIMARY KEY,
    id_paciente            INT NOT NULL,
    fecha_atencion         DATETIME NOT NULL DEFAULT GETDATE(),
    motivo_consulta        VARCHAR(300) NOT NULL,
    medico_responsable     VARCHAR(120) NOT NULL,
    id_diagnostico         INT NULL,
    id_tratamiento         INT NULL,
    observaciones_generales VARCHAR(300) NULL,

    CONSTRAINT FK_Historia_Paciente FOREIGN KEY (id_paciente) REFERENCES Paciente(id_paciente),
    CONSTRAINT FK_Historia_Diagnostico FOREIGN KEY (id_diagnostico) REFERENCES Diagnostico(id_diagnostico),
    CONSTRAINT FK_Historia_Tratamiento FOREIGN KEY (id_tratamiento) REFERENCES Tratamiento(id_tratamiento)
);
GO

-- ------------------------------------------------------------
-- DATOS DE PRUEBA
-- ------------------------------------------------------------

-- Usuario administrador de prueba
-- username: admin   /  password: admin123
-- (el hash corresponde a SHA-256 de "admin123")
INSERT INTO Usuario (username, password_hash, nombre_completo, rol)
VALUES ('admin', '240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9', 'Administrador General', 'ADMINISTRADOR');

-- Usuario medico de prueba
-- username: medico1  /  password: medico123
INSERT INTO Usuario (username, password_hash, nombre_completo, rol)
VALUES ('medico1', '673ab82a6530ee3bd9b04ee72a4d66afa7fa059aedc685cf44e35d29d90ebafa', 'Dr. Jorge Baldoceda', 'MEDICO');

-- Pacientes de prueba
INSERT INTO Paciente (dni, nombres, apellidos, fecha_nacimiento, sexo, telefono, direccion, correo)
VALUES
('45678912', 'Maria Fernanda', 'Torres Quispe', '1990-05-14', 'F', '987654321', 'Av. Los Proceres 123, Lima', 'mtorres@mail.com'),
('78945612', 'Carlos Andres', 'Ramirez Soto', '1985-11-02', 'M', '912345678', 'Jr. Union 456, Callao', 'cramirez@mail.com');

GO
