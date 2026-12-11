-- Script para ejecutar en el SQL Editor de Supabase (producción usa JPA_DDL_AUTO=none)
CREATE TABLE IF NOT EXISTS public.visitas_web (
    id BIGSERIAL PRIMARY KEY,
    ruta VARCHAR(200) NOT NULL,
    visitor_id VARCHAR(64) NOT NULL,
    id_usuario BIGINT NULL REFERENCES public.usuarios(id) ON DELETE SET NULL,
    dispositivo VARCHAR(20) NOT NULL,
    navegador VARCHAR(60) NOT NULL,
    sistema_operativo VARCHAR(60) NULL,
    origen VARCHAR(80) NOT NULL,
    utm_source VARCHAR(80) NULL,
    referrer_url VARCHAR(300) NULL,
    fecha_creacion TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_visitas_web_fecha_creacion
    ON public.visitas_web (fecha_creacion);

CREATE INDEX IF NOT EXISTS idx_visitas_web_ruta_fecha
    ON public.visitas_web (ruta, fecha_creacion);

CREATE INDEX IF NOT EXISTS idx_visitas_web_visitor_id
    ON public.visitas_web (visitor_id);
