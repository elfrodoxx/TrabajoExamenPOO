# MER normalizado - TecnoFix

## Modelo conceptual

```mermaid
erDiagram
    TIPO_EQUIPO ||--o{ REPARACION : clasifica
    CLIENTE ||--o{ REPARACION : solicita

    TIPO_EQUIPO {
        INT id_tipo PK
        VARCHAR descripcion UK
    }

    CLIENTE {
        INT id_cliente PK
        VARCHAR nombre
        VARCHAR telefono
        VARCHAR correo
    }

    REPARACION {
        INT id PK
        VARCHAR codigo UK
        INT id_tipo FK
        INT id_cliente FK
        VARCHAR marca
        VARCHAR modelo
        VARCHAR descripcion_falla
        VARCHAR estado
        DECIMAL pulgadas_pantalla "null para PC"
        VARCHAR estado_bateria "null para PC"
        INT potencia_fuente "null para Notebook"
        VARCHAR tipo_gabinete "null para Notebook"
    }
```

## Normalizacion aplicada

- **1FN:** todos los atributos contienen valores atomicos y no existen listas o columnas repetidas.
- **2FN:** las tablas tienen claves primarias y los atributos no clave dependen completamente de ellas.
- **3FN:** no existen dependencias transitivas entre atributos no clave. Los datos de clientes y tipos se separaron de las reparaciones.
- Las restricciones de integridad relacional se implementan con claves primarias, claves foraneas, claves alternas, dominios `CHECK` y tipos apropiados.
