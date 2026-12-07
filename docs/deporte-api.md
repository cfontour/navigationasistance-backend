# API de Entrenamientos — esquema `deporte`

Contrato de los servicios REST de entrenamientos deportivos (natación en aguas abiertas y deportes en tierra).
Base de datos: esquema `deporte` (ver `GeoTrackerWOS/docs/bd/01_deporte_estructura.sql`).

## Convenciones generales

| Tema | Regla |
|---|---|
| Prefijo | Todas las rutas empiezan con `/deporte` |
| Formato | JSON, `Content-Type: application/json`. Nombres en `camelCase` |
| Fechas y horas | **Hora local de Montevideo, sin zona**: `"yyyy-MM-dd'T'HH:mm:ss"` (ej. `"2026-11-25T12:17:48"`). Sin `Z`, sin offset, sin milisegundos. Un valor con offset o milisegundos se rechaza con `400` |
| Fechas (filtros) | `yyyy-MM-dd`, inclusive (`desde=2026-11-01&hasta=2026-11-30` incluye todo el día 30) |
| `recorridoId` | UUID generado por el reloj. Es el mismo `recorrido_id` de `public.nadadorhistoricorutas` (puntos GPS) |
| Errores | Cuerpo `{"error": "mensaje"}`. Excepción: un JSON mal formado, una fecha con formato inválido o un `recorridoId` que no es UUID devuelven el `400` estándar de Spring (`{"timestamp","status","error","path"}`) |
| Idempotencia | Todas las escrituras se pueden reenviar sin duplicar ni dar error |
| Unidades | `S` segundos, `M` metros, `Mps` m/s, `Bpm` latidos/min, `Kcal`, `C` °C, `Kmh` km/h |

Códigos HTTP usados: `200` OK · `400` datos inválidos (validación o CHECK de la base) · `404` no existe · `500` error del servidor.

---

## A) Escritura (reloj)

### 1. `POST /deporte/entrenamiento/guardar`

Alta o actualización (upsert) del resumen del entrenamiento + detalle opcional (`agua` **o** `tierra`). Todo en una transacción.

**Obligatorios:** `recorridoId`, `usuarioId`, `actividadTipoId`, `inicio`.

**Reglas**
- `actividadTipoId` debe existir en el catálogo (`GET /deporte/actividadtipo/listar`).
- `agua` solo si el `medio` de la actividad es `AGUA`; `tierra` solo si es `TIERRA`. No se pueden mandar ambos.
- `estado`: `EN_CURSO` | `FINALIZADO` | `DESCARTADO`. Si no se envía → `FINALIZADO`.
- Si ya existe (`recorridoId`), **se reemplazan todos los campos del resumen** con lo enviado (un campo omitido queda `null`). `creado` no cambia; `actualizado` = hora actual de Montevideo.
- Detalle: si se envía, se hace upsert. Si no se envía, el existente no se toca. Si la actividad cambió de medio (ej. de natación a carrera), se borra el detalle del otro medio.
- `creado`, `actualizado`, `actividadCodigo`, `actividadNombre`, `actividadMedio` son de solo lectura (se ignoran en el body).

**Campos del resumen**

| Campo | Tipo | Restricción (CHECK) |
|---|---|---|
| `recorridoId` | UUID | obligatorio |
| `usuarioId` | string | obligatorio (= `public.usuario.id`) |
| `actividadTipoId` | int | obligatorio |
| `estado` | string | `EN_CURSO`, `FINALIZADO`, `DESCARTADO` |
| `inicio` | fecha-hora | obligatorio |
| `fin` | fecha-hora | `>= inicio` |
| `duracionTotalS`, `duracionActivaS` | int | `>= 0` |
| `distanciaM` | número (1 decimal) | `>= 0` |
| `velocidadPromedioMps`, `velocidadMaxMps` | número (3 decimales) | `>= 0` |
| `caloriasKcal` | int | `>= 0` |
| `fcPromedioBpm`, `fcMinBpm`, `fcMaxBpm` | int | 20–250; `fcMinBpm <= fcMaxBpm` |
| `zona1S` … `zona5S` | int | `>= 0` |
| `esfuerzoPercibido` | int | 1–10 |
| `notas` | string | — |
| `dispositivo` | string | máx. 60 |
| `appVersion` | string | máx. 20 |

**Campos de `agua`**

| Campo | Tipo | Restricción |
|---|---|---|
| `brazadasTotal` | int | `>= 0` |
| `brazadasMinPromedio`, `brazadasMinMax` | número (1 dec.) | `>= 0` |
| `ritmo100mPromedioS`, `ritmo100mMejorS` | número (1 dec.) | `> 0` |
| `temperaturaAguaC` | número (1 dec.) | -2 a 40 |
| `neoprene` | boolean | — |
| `estadoMar` | string | `CALMO`, `LEVE`, `MODERADO`, `AGITADO` |
| `vientoKmh` | número (1 dec.) | `>= 0` |
| `vientoDireccion` | string | `N`, `NE`, `E`, `SE`, `S`, `SO`, `O`, `NO` |
| `corriente` | string | `NULA`, `LEVE`, `MODERADA`, `FUERTE` |

**Campos de `tierra`**

| Campo | Tipo | Restricción |
|---|---|---|
| `pasosTotal` | int | `>= 0` |
| `cadenciaPromedioSpm`, `cadenciaMaxSpm` | int | `>= 0` (pasos/min; rpm en bici) |
| `desnivelPositivoM`, `desnivelNegativoM` | número (1 dec.) | `>= 0` |
| `altitudMinM`, `altitudMaxM` | número (1 dec.) | — |
| `pisos` | int | `>= 0` |
| `superficie` | string | `ASFALTO`, `TIERRA`, `ARENA`, `PISTA`, `MONTANA`, `CINTA`, `OTRA` |

**Body de ejemplo**

```json
{
  "recorridoId": "4a90cb23-fa45-4dd0-950f-34d491435e72",
  "usuarioId": "18783783",
  "actividadTipoId": 1,
  "estado": "FINALIZADO",
  "inicio": "2026-11-25T12:17:48",
  "fin": "2026-11-25T13:02:10",
  "duracionTotalS": 2662,
  "duracionActivaS": 2590,
  "distanciaM": 2150.5,
  "velocidadPromedioMps": 0.83,
  "velocidadMaxMps": 1.21,
  "caloriasKcal": 410,
  "fcPromedioBpm": 138,
  "fcMinBpm": 92,
  "fcMaxBpm": 167,
  "zona1S": 120, "zona2S": 640, "zona3S": 1300, "zona4S": 480, "zona5S": 50,
  "esfuerzoPercibido": 7,
  "notas": "Playa Mansa, salida desde la parada 5",
  "dispositivo": "Galaxy Watch Ultra",
  "appVersion": "1.1",
  "agua": {
    "brazadasTotal": 1840,
    "brazadasMinPromedio": 42.6,
    "brazadasMinMax": 51.0,
    "ritmo100mPromedioS": 120.4,
    "ritmo100mMejorS": 104.0,
    "temperaturaAguaC": 19.5,
    "neoprene": true,
    "estadoMar": "LEVE",
    "vientoKmh": 12.0,
    "vientoDireccion": "SE",
    "corriente": "LEVE"
  }
}
```

**Respuesta `200`**: el entrenamiento guardado (mismo formato que `entrenamiento` en el punto 10):

```json
{
  "recorridoId": "4a90cb23-fa45-4dd0-950f-34d491435e72",
  "usuarioId": "18783783",
  "actividadTipoId": 1,
  "actividadCodigo": "NATACION_AGUAS_ABIERTAS",
  "actividadNombre": "Natación en aguas abiertas",
  "actividadMedio": "AGUA",
  "estado": "FINALIZADO",
  "inicio": "2026-11-25T12:17:48",
  "fin": "2026-11-25T13:02:10",
  "duracionTotalS": 2662,
  "duracionActivaS": 2590,
  "distanciaM": 2150.5,
  "velocidadPromedioMps": 0.83,
  "velocidadMaxMps": 1.21,
  "caloriasKcal": 410,
  "fcPromedioBpm": 138,
  "fcMinBpm": 92,
  "fcMaxBpm": 167,
  "zona1S": 120, "zona2S": 640, "zona3S": 1300, "zona4S": 480, "zona5S": 50,
  "esfuerzoPercibido": 7,
  "notas": "Playa Mansa, salida desde la parada 5",
  "dispositivo": "Galaxy Watch Ultra",
  "appVersion": "1.1",
  "creado": "2026-11-25T13:05:31",
  "actualizado": "2026-11-25T13:05:31",
  "agua": { "brazadasTotal": 1840, "...": "..." },
  "tierra": null
}
```

**Errores**

| Código | Cuándo | Ejemplo |
|---|---|---|
| 400 | falta un obligatorio | `{"error":"Campos obligatorios: recorridoId, usuarioId, actividadTipoId, inicio"}` |
| 400 | `estado` inválido | `{"error":"estado invalido: OTRO. Valores: [...]"}` |
| 400 | actividad inexistente | `{"error":"actividadTipoId no existe: 9"}` |
| 400 | `agua` con actividad de TIERRA (o al revés) | `{"error":"agua solo se admite para actividades con medio AGUA (...)"}` |
| 400 | viola un CHECK de la base | `{"error":"Datos invalidos: ERROR: new row ... violates check constraint ..."}` |

---

### 2. `POST /deporte/entrenamiento/{recorridoId}/muestras`

Lote de muestras de sensores (1 por segundo). **Máximo 1000 por lote** (una hora ≈ 4 lotes).
Idempotente: `ON CONFLICT (recorrido_id, ts) DO NOTHING` (una muestra repetida se ignora).

| Campo | Tipo | Restricción |
|---|---|---|
| `ts` | fecha-hora | **obligatorio**, redondeada al segundo |
| `fcBpm` | int | 20–250 |
| `cadencia` | int | `>= 0` (pasos/min en tierra, brazadas/min en agua) |
| `pasosAcum`, `brazadasAcum` | int | `>= 0` |
| `altitudM` | número (1 dec.) | — |

**Body**

```json
[
  {"ts": "2026-11-25T12:17:48", "fcBpm": 112, "cadencia": 40, "pasosAcum": null, "brazadasAcum": 1, "altitudM": 2.0},
  {"ts": "2026-11-25T12:17:49", "fcBpm": 113, "cadencia": 41, "pasosAcum": null, "brazadasAcum": 2, "altitudM": 2.0}
]
```

**Respuesta `200`**: `{"recibidas": 2, "insertadas": 2}`. Si se reenvía el mismo lote: `{"recibidas": 2, "insertadas": 0}`.

**Errores**: `400` más de 1000 (`{"error":"Maximo 1000 muestras por lote (llegaron 1001)"}`), muestra sin `ts`, CHECK violado · `404` el entrenamiento no existe (`{"error":"No existe el entrenamiento <id>"}`). **El resumen (punto 1) tiene que enviarse antes.**

---

### 3. `POST /deporte/entrenamiento/{recorridoId}/vueltas`

Array de vueltas/parciales. Upsert por `(recorrido_id, numero)`: reenviar una vuelta la actualiza. Máximo 1000 por lote.

| Campo | Tipo | Restricción |
|---|---|---|
| `numero` | int | **obligatorio**, `>= 1` |
| `tipo` | string | `MANUAL` \| `AUTO` (por defecto `AUTO`) |
| `inicio`, `fin` | fecha-hora | **obligatorios**, `fin >= inicio` |
| `duracionS` | int | `>= 0` |
| `distanciaM` | número (1 dec.) | `>= 0` |
| `velocidadPromedioMps` | número (3 dec.) | `>= 0` |
| `fcPromedioBpm`, `fcMaxBpm` | int | 20–250 |
| `brazadas`, `pasos` | int | `>= 0` |

**Body**

```json
[
  {"numero": 1, "tipo": "AUTO", "inicio": "2026-11-25T12:17:48", "fin": "2026-11-25T12:28:02",
   "duracionS": 614, "distanciaM": 500.0, "velocidadPromedioMps": 0.814,
   "fcPromedioBpm": 131, "fcMaxBpm": 150, "brazadas": 430, "pasos": null}
]
```

**Respuesta `200`**: `{"recibidas": 1, "guardadas": 1}`

**Errores**: `400` (falta `numero`/`inicio`/`fin`, `tipo` inválido, más de 1000, CHECK) · `404` entrenamiento inexistente.

---

### 4. `POST /deporte/entrenamiento/{recorridoId}/eventos`

Array de eventos. Idempotente: `ON CONFLICT (recorrido_id, ts, tipo) DO NOTHING`. Máximo 1000 por lote.

| Campo | Tipo | Restricción |
|---|---|---|
| `ts` | fecha-hora | **obligatorio** |
| `tipo` | string | **obligatorio**: `PAUSA`, `REANUDACION`, `AUTOPAUSA`, `SOS_ACTIVADO`, `SOS_CANCELADO`, `GPS_PERDIDO`, `GPS_RECUPERADO`, `BATERIA_BAJA` |
| `detalle` | string | máx. 200 |

**Body**

```json
[
  {"ts": "2026-11-25T12:40:10", "tipo": "PAUSA", "detalle": null},
  {"ts": "2026-11-25T12:41:20", "tipo": "REANUDACION", "detalle": null}
]
```

**Respuesta `200`**: `{"recibidos": 2, "insertados": 2}`

**Errores**: `400` (`{"error":"Evento 0: tipo invalido: XX. Valores: [...]"}`, falta `ts`/`tipo`, más de 1000) · `404` entrenamiento inexistente.

---

### 5. `POST /deporte/entrenamiento/eliminar/{recorridoId}`

Borra el entrenamiento y, en cascada, su detalle, muestras, vueltas y eventos. **Solo afecta al esquema `deporte`**: los puntos GPS de `public.nadadorhistoricorutas` no se tocan.

**Respuesta `200`**: `{"eliminado": true, "recorridoId": "4a90cb23-fa45-4dd0-950f-34d491435e72"}`

**Errores**: `404` `{"error":"No existe el entrenamiento <id>"}`.

---

### 6. `POST /deporte/perfil/guardar`

Upsert del perfil deportivo por `usuarioId`. Reemplaza todos los campos con lo enviado; `actualizado` = hora actual de Montevideo.

| Campo | Tipo | Restricción |
|---|---|---|
| `usuarioId` | string | **obligatorio** |
| `fechaNacimiento` | fecha `yyyy-MM-dd` | — |
| `sexo` | string | `M`, `F`, `X` |
| `pesoKg` | número (2 dec.) | 20–300 |
| `alturaCm` | int | 100–250 |
| `fcMaxBpm` | int | 100–250 (si es `null`, se usa 220 − edad) |
| `fcReposoBpm` | int | 25–120 |

**Body**

```json
{"usuarioId": "18783783", "fechaNacimiento": "1975-04-12", "sexo": "M",
 "pesoKg": 78.5, "alturaCm": 178, "fcMaxBpm": 182, "fcReposoBpm": 52}
```

**Respuesta `200`**: el perfil guardado (formato del punto 8).

**Errores**: `400` (falta `usuarioId`, `sexo` inválido, CHECK violado).

---

## B) Lectura (app de visualización)

### 7. `GET /deporte/actividadtipo/listar`

Catálogo de actividades activas, ordenado por `id`.

```json
[
  {"id": 1, "codigo": "NATACION_AGUAS_ABIERTAS", "nombre": "Natación en aguas abiertas", "medio": "AGUA", "activo": true},
  {"id": 2, "codigo": "CARRERA", "nombre": "Carrera", "medio": "TIERRA", "activo": true},
  {"id": 3, "codigo": "CAMINATA", "nombre": "Caminata", "medio": "TIERRA", "activo": true},
  {"id": 4, "codigo": "TREKKING", "nombre": "Trekking / senderismo", "medio": "TIERRA", "activo": true},
  {"id": 5, "codigo": "CICLISMO", "nombre": "Ciclismo", "medio": "TIERRA", "activo": true}
]
```

### 8. `GET /deporte/perfil/{usuarioId}`

```json
{"usuarioId": "18783783", "fechaNacimiento": "1975-04-12", "sexo": "M", "pesoKg": 78.5,
 "alturaCm": 178, "fcMaxBpm": 182, "fcReposoBpm": 52, "actualizado": "2026-11-25T10:00:00"}
```

**Errores**: `404` `{"error":"El usuario 18783783 no tiene perfil deportivo"}`.

### 9. `GET /deporte/entrenamiento/listar/{usuarioId}`

Resúmenes del usuario, ordenados por `inicio` descendente. Incluye código, nombre y medio de la actividad. **Sin muestras ni detalle** (`agua`/`tierra` vienen `null`).

| Query param | Tipo | Opcional |
|---|---|---|
| `desde` | `yyyy-MM-dd` | sí (inclusive) |
| `hasta` | `yyyy-MM-dd` | sí (inclusive) |
| `actividadTipoId` | int | sí |

Ejemplo: `GET /deporte/entrenamiento/listar/18783783?desde=2026-11-01&hasta=2026-11-30&actividadTipoId=1`

**Respuesta `200`**: array de entrenamientos (formato del punto 1, con `agua: null, tierra: null`).

**Errores**: `400` `desde` posterior a `hasta`, o fecha mal formada.

### 10. `GET /deporte/entrenamiento/{recorridoId}`

Resumen + `agua` o `tierra` + `vueltas` + `eventos`. Sin muestras ni puntos.

```json
{
  "entrenamiento": {
    "recorridoId": "4a90cb23-fa45-4dd0-950f-34d491435e72",
    "actividadCodigo": "NATACION_AGUAS_ABIERTAS",
    "...": "... (todos los campos del resumen, ver punto 1)",
    "agua": {"brazadasTotal": 1840, "...": "..."},
    "tierra": null
  },
  "vueltas": [
    {"numero": 1, "tipo": "AUTO", "inicio": "2026-11-25T12:17:48", "fin": "2026-11-25T12:28:02",
     "duracionS": 614, "distanciaM": 500.0, "velocidadPromedioMps": 0.814,
     "fcPromedioBpm": 131, "fcMaxBpm": 150, "brazadas": 430, "pasos": null}
  ],
  "eventos": [
    {"ts": "2026-11-25T12:40:10", "tipo": "PAUSA", "detalle": null}
  ]
}
```

Vueltas ordenadas por `numero`; eventos por `ts`.

**Errores**: `404` entrenamiento inexistente · `400` `recorridoId` no es UUID.

### 11. `GET /deporte/entrenamiento/{recorridoId}/muestras`

Todas las muestras ordenadas por `ts`.

```json
[
  {"ts": "2026-11-25T12:17:48", "fcBpm": 112, "cadencia": 40, "pasosAcum": null, "brazadasAcum": 1, "altitudM": 2.0}
]
```

**Errores**: `404` entrenamiento inexistente.

### 12. `GET /deporte/entrenamiento/{recorridoId}/completo`

Todo lo del punto 10 + `muestras` (punto 11) + `puntos`.

`puntos` son los registros de `public.nadadorhistoricorutas` con el mismo `recorrido_id`, ordenados por `secuencia` (solo lectura). **Las coordenadas se devuelven como texto**, igual que en el resto del proyecto (`/nadadorhistoricorutas`, `/nadadorposicion`).

```json
{
  "entrenamiento": { "...": "..." },
  "vueltas": [ "..." ],
  "eventos": [ "..." ],
  "muestras": [ {"ts": "2026-11-25T12:17:48", "fcBpm": 112, "...": "..."} ],
  "puntos": [
    {"secuencia": 1, "nadadorhora": "2026-11-25T12:17:50", "nadadorlat": "-34.9112", "nadadorlng": "-54.9601", "bateria": 87, "rssi": -71}
  ]
}
```

Para ubicar una muestra o evento en el mapa, se cruza `ts` con `puntos[].nadadorhora` (hora más cercana); las dos están en hora local de Montevideo.

**Errores**: `404` entrenamiento inexistente.

### 13. `GET /deporte/estadisticas/{usuarioId}`

Totales por actividad. **Solo entrenamientos con `estado = 'FINALIZADO'`**. Filtros opcionales `desde`, `hasta` (`yyyy-MM-dd`, inclusive, sobre `inicio`).

| Campo | Significado |
|---|---|
| `cantidad` | número de entrenamientos |
| `distanciaTotalM` | suma de `distanciaM` |
| `duracionActivaTotalS` | suma de `duracionActivaS` |
| `caloriasTotalKcal` | suma de `caloriasKcal` |
| `fcPromedioPonderadaBpm` | promedio de las `fcPromedioBpm` **medidas por el reloj**, ponderado por `duracionActivaS` (1 decimal). Solo cuenta entrenamientos que tienen ambos valores; `null` si ninguno los tiene |

Ejemplo: `GET /deporte/estadisticas/18783783?desde=2026-11-01&hasta=2026-11-30`

```json
[
  {"actividadTipoId": 1, "actividadCodigo": "NATACION_AGUAS_ABIERTAS", "actividadNombre": "Natación en aguas abiertas",
   "actividadMedio": "AGUA", "cantidad": 6, "distanciaTotalM": 12450.5, "duracionActivaTotalS": 15020,
   "caloriasTotalKcal": 2380, "fcPromedioPonderadaBpm": 137.4},
  {"actividadTipoId": 2, "actividadCodigo": "CARRERA", "actividadNombre": "Carrera",
   "actividadMedio": "TIERRA", "cantidad": 3, "distanciaTotalM": 21000.0, "duracionActivaTotalS": 6900,
   "caloriasTotalKcal": 1650, "fcPromedioPonderadaBpm": 151.2}
]
```

Solo aparecen las actividades con al menos un entrenamiento en el rango.

**Errores**: `400` `desde` posterior a `hasta`, o fecha mal formada.

---

## C) Links para compartir (portal)

Link público de solo lectura a un entrenamiento o a una comparación de dos, para mandar por WhatsApp.
Tabla `deporte.compartido` (script `docs/bd/02_deporte_compartido.sql`). Vence a los **30 días** o al anularlo.
El link (`detalle.html?t=…` o `comparar.html?t=…`) lleva un código al azar de 128 bits, **nunca el `recorridoId`**:
como la API es abierta, con el `recorridoId` cualquiera podría borrar el entrenamiento.

### 14. `POST /deporte/compartido/crear`

Body: `{"recorridoA": "uuid", "recorridoB": "uuid" | null, "usuarioId": "9119"}`. Con `recorridoB` es una comparación.
Los entrenamientos tienen que existir (`404`) y ser de `usuarioId` (`403`).
Respuesta: `{"token", "tipo": "ENTRENAMIENTO" | "COMPARACION", "recorridoA", "recorridoB", "usuarioId", "creado", "vence", "anulado"}`.

### 15. `GET /deporte/compartido/recorrido/{recorridoId}`

Links vigentes (no vencidos ni anulados) en los que participa el entrenamiento, como A o como B. Mismo formato que el 14.

### 16. `POST /deporte/compartido/anular/{token}`

Anula el link: deja de abrirse en el acto. `404` si no existe o ya estaba anulado.

### 17. `GET /deporte/compartido/{token}` (vista pública)

`404` si no existe, venció o fue anulado. Si no:
`{"tipo", "vence", "compartidoPor": "Nombre Apellido" | null, "entrenamientos": [ … ]}`, con uno o dos elementos en el formato de
`/completo` (12), **sin** `recorridoId`, `usuarioId`, `notas`, `dispositivo`, `appVersion`, `creado`, `actualizado`,
batería ni RSSI de los puntos, ni `detalle` de los eventos.

---

## Flujo recomendado para el reloj (al terminar un entrenamiento)

1. `POST /deporte/entrenamiento/guardar` (resumen + `agua`/`tierra`). **Siempre primero**: muestras, vueltas y eventos dan `404` si el entrenamiento no existe.
2. `POST /deporte/entrenamiento/{id}/muestras` en lotes de hasta 1000.
3. `POST /deporte/entrenamiento/{id}/vueltas`.
4. `POST /deporte/entrenamiento/{id}/eventos`.

Ante un corte de conexión, se puede reintentar cualquier paso: no duplica datos.
