CREATE DATABASE IF NOT EXISTS gimnasio_utopia
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gimnasio_utopia;

-- 1. Catálogo de tipos de inscripción (patrón id_tipo visto en clases)
CREATE TABLE tipo_inscripcion (
                                  id INT PRIMARY KEY,
                                  nombre VARCHAR(30) NOT NULL UNIQUE
);

INSERT INTO tipo_inscripcion (id, nombre) VALUES
                                              (1, 'Plan mensual'),
                                              (2, 'Clase personalizada'),
                                              (3, 'Taller grupal');

-- 2. Entidad relacionada: Socio (1 socio -> muchas inscripciones)
CREATE TABLE socio (
                       rut VARCHAR(12) PRIMARY KEY,
                       nombre_completo VARCHAR(50) NOT NULL,
                       telefono VARCHAR(9) NOT NULL
);

-- 3. Tabla principal con herencia (Plan mensual, Clase personalizada, Taller grupal)
CREATE TABLE inscripcion (
                             codigo VARCHAR(10) PRIMARY KEY,
                             id_tipo INT NOT NULL,
                             rut_socio VARCHAR(12) NOT NULL,
                             fecha_inicio DATE NOT NULL,
                             duracion_meses INT NOT NULL,
                             horario VARCHAR(15) NOT NULL,
                             estado VARCHAR(15) NOT NULL,
    -- Campos propios de Plan mensual (id_tipo = 1)
                             dias_semana INT NULL,
                             acceso_piscina BOOLEAN NULL,
    -- Campos propios de Clase personalizada (id_tipo = 2)
                             sesiones_semana INT NULL,
                             nivel VARCHAR(20) NULL,
    -- Campos propios de Taller grupal (id_tipo = 3)
                             disciplina VARCHAR(20) NULL,
                             duracion_clase_min INT NULL,
                             CONSTRAINT fk_inscripcion_tipo FOREIGN KEY (id_tipo) REFERENCES tipo_inscripcion(id),
                             CONSTRAINT fk_inscripcion_socio FOREIGN KEY (rut_socio) REFERENCES socio(rut)
);

-- Datos ficticios iniciales de prueba
INSERT INTO socio (rut, nombre_completo, telefono) VALUES
                                                       ('18456321-5', 'Camila Rojas Muñoz', '987654321'),
                                                       ('19234876-K', 'Matías Soto Vera', '912345678');

INSERT INTO inscripcion (
    codigo, id_tipo, rut_socio, fecha_inicio, duracion_meses, horario, estado,
    dias_semana, acceso_piscina, sesiones_semana, nivel, disciplina, duracion_clase_min
) VALUES
      ('PM-0001', 1, '18456321-5', '2026-12-01', 3, 'Mañana', 'Activa', 4, TRUE, NULL, NULL, NULL, NULL),
      ('CP-0002', 2, '19234876-K', '2026-12-05', 2, 'Tarde', 'Pendiente', NULL, NULL, 3, 'Intermedio', NULL, NULL),
      ('TG-0003', 3, '18456321-5', '2026-12-10', 1, 'Noche', 'Activa', NULL, NULL, NULL, NULL, 'Spinning', 60);