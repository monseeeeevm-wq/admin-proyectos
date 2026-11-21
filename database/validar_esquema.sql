-- Validacion del esquema de la base de datos dbgestor (PostgreSQL).
-- Falla (RAISE EXCEPTION) si falta alguna tabla, columna o llave primaria que usa el Gestor.

-- 1. Tablas esperadas
DO $$
DECLARE
    faltantes text;
BEGIN
    SELECT string_agg(esperada.tabla, ', ')
    INTO faltantes
    FROM (VALUES ('asignaciones'), ('comentarios'), ('proyectos'), ('tareas'), ('usuario')) AS esperada (tabla)
    WHERE NOT EXISTS (
        SELECT 1
        FROM information_schema.tables AS t
        WHERE t.table_schema = 'public' AND t.table_name = esperada.tabla
    );

    IF faltantes IS NOT NULL THEN
        RAISE EXCEPTION 'Faltan tablas: %', faltantes;
    END IF;
END
$$;

-- 2. Columnas esperadas por tabla
DO $$
DECLARE
    faltantes text;
BEGIN
    SELECT string_agg(esperada.tabla || '.' || esperada.columna, ', ')
    INTO faltantes
    FROM (VALUES
        ('asignaciones', 'id_asignacion'), ('asignaciones', 'id_usuario'),
        ('asignaciones', 'id_tarea'), ('asignaciones', 'fecha_asignacion'),
        ('comentarios', 'id_comentario'), ('comentarios', 'id_usuario'),
        ('comentarios', 'id_tarea'), ('comentarios', 'texto_comentario'), ('comentarios', 'fecha_hora'),
        ('proyectos', 'id_proyecto'), ('proyectos', 'nombre'), ('proyectos', 'descripcion'),
        ('proyectos', 'fecha_inicio'), ('proyectos', 'fecha_finalizacion'),
        ('proyectos', 'estado_proyecto'), ('proyectos', 'fondo'),
        ('tareas', 'id_tarea'), ('tareas', 'nombre'), ('tareas', 'descripcion'),
        ('tareas', 'fecha_vencimiento'), ('tareas', 'lista'), ('tareas', 'estado'), ('tareas', 'id_proyecto'),
        ('usuario', 'id_usuario'), ('usuario', 'nombre'), ('usuario', 'correo_electronico'),
        ('usuario', 'contrasena'), ('usuario', 'rol'), ('usuario', 'imagen_usuario')
    ) AS esperada (tabla, columna)
    WHERE NOT EXISTS (
        SELECT 1
        FROM information_schema.columns AS c
        WHERE
            c.table_schema = 'public'
            AND c.table_name = esperada.tabla
            AND c.column_name = esperada.columna
    );

    IF faltantes IS NOT NULL THEN
        RAISE EXCEPTION 'Faltan columnas: %', faltantes;
    END IF;
END
$$;

-- 3. Cada tabla debe tener llave primaria
DO $$
DECLARE
    sin_llave text;
BEGIN
    SELECT string_agg(t.table_name, ', ')
    INTO sin_llave
    FROM information_schema.tables AS t
    WHERE
        t.table_schema = 'public'
        AND t.table_name IN ('asignaciones', 'comentarios', 'proyectos', 'tareas', 'usuario')
        AND NOT EXISTS (
            SELECT 1
            FROM information_schema.table_constraints AS c
            WHERE
                c.table_schema = t.table_schema
                AND c.table_name = t.table_name
                AND c.constraint_type = 'PRIMARY KEY'
        );

    IF sin_llave IS NOT NULL THEN
        RAISE EXCEPTION 'Tablas sin llave primaria: %', sin_llave;
    END IF;
END
$$;

-- 4. Reporte de registros por tabla (informativo)
SELECT
    'asignaciones' AS tabla,
    count(*) AS registros
FROM asignaciones
UNION ALL
SELECT
    'comentarios' AS tabla,
    count(*) AS registros
FROM comentarios
UNION ALL
SELECT
    'proyectos' AS tabla,
    count(*) AS registros
FROM proyectos
UNION ALL
SELECT
    'tareas' AS tabla,
    count(*) AS registros
FROM tareas
UNION ALL
SELECT
    'usuario' AS tabla,
    count(*) AS registros
FROM usuario;
