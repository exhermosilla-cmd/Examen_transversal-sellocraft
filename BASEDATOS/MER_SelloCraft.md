# MER normalizado - SelloCraft

![MER](MER_SelloCraft.png)

## Diagrama (Mermaid)

```mermaid
erDiagram
    COMPRADOR ||--o{ ORDEN_SELLO : "realiza"
    ORDEN_SELLO ||--o| SELLO_MANUAL : "es un"
    ORDEN_SELLO ||--o| SELLO_AUTOMATICO : "es un"

    COMPRADOR {
        int id_comprador PK
        varchar codigo UK "ENT-0001"
        varchar nombre
        varchar correo
    }
    ORDEN_SELLO {
        int id_orden PK
        varchar codigo UK "SEL-0001"
        varchar tipo "SelloManual | SelloAutomatico"
        varchar descripcion
        int cantidad_unidades "1 a 100"
        varchar estado "Pendiente | En proceso | Finalizada"
        int id_comprador FK
    }
    SELLO_MANUAL {
        int id_orden PK, FK
        int caracteres "1 a 500"
        varchar material "goma | polímero"
    }
    SELLO_AUTOMATICO {
        int id_orden PK, FK
        varchar tamano "pequeño | grande"
        varchar tinta "negra | color"
    }
```

## Cómo se representa la herencia

La clase abstracta `OrdenSello` y sus subtipos se guardan con una tabla por clase:

- `orden_sello` guarda lo común (código, descripción, cantidad, estado, comprador) y el `tipo`, que indica qué subtipo es.
- `sello_manual` y `sello_automatico` guardan solo los dos atributos propios de cada subtipo. Su clave primaria es también clave foránea hacia `orden_sello`, así que cada solicitud tiene exactamente un detalle (relación 1 a 1).
- Una fila de `orden_sello` nunca arrastra columnas vacías del otro subtipo.

## Normalización

- **1FN:** todos los atributos son atómicos y no hay grupos repetidos.
- **2FN:** todas las tablas tienen clave primaria de un solo campo, así que ningún atributo depende de una parte de la clave.
- **3FN:** los datos del comprador viven solo en `comprador` y la solicitud los referencia con `id_comprador`. El valor de la solicitud **no se guarda**: se calcula con `calcularValor()`, así no puede quedar desactualizado.

## Restricciones en la base de datos

| Regla | Cómo se garantiza |
| --- | --- |
| Códigos únicos (comprador y solicitud) | `UNIQUE` en `codigo` |
| Estado válido | `CHECK (estado IN ('Pendiente', 'En proceso', 'Finalizada'))` |
| Tipo válido | `CHECK (tipo IN ('SelloManual', 'SelloAutomatico'))` |
| Cantidad de 1 a 100 | `CHECK (cantidad_unidades BETWEEN 1 AND 100)` |
| Caracteres de 1 a 500; material goma o polímero | `CHECK` en `sello_manual` |
| Tamaño pequeño o grande; tinta negra o color | `CHECK` en `sello_automatico` |
| Cada solicitud pertenece a un comprador | `id_comprador NOT NULL` + `FOREIGN KEY ... ON DELETE RESTRICT` |
| Al borrar una solicitud se borra su detalle | `ON DELETE CASCADE` en `sello_manual` y `sello_automatico` |

El formato de los códigos (`SEL-0001`, `ENT-0001`) y el resto de las validaciones lo controlan los setters de las clases del modelo.
