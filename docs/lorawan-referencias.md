# Referencias LoRaWAN del proyecto

Índice de las funciones del backend relacionadas con LoRaWAN / The Things Network (TTN) y para qué se usa cada una.
Ruta base del código: `src/main/java/com/navigationasistance/`.

## Resumen

| Grupo | Ruta base | Tabla | Dispositivo |
|---|---|---|---|
| [Webhook TTN del nadador](#1-webhook-ttn-del-nadador-nadadorposicion) | `/nadadorposicion` | `nadadorposicion`, `nadadorhistoricorutas` | Tracker del nadador (cualquier `device_id`) |
| [Sensor S2100](#2-sensor-s2100-sensor_measurement) | `/sensor_measurement` | `sensor_measurement` (+ vista `v_flujo_s2100`) | `geotraser-s2100*` |
| [Tracker T2000](#3-tracker-t2000-sensor_measurement_t2000_raw) | `/sensor_measurement_t2000_raw` | `sensor_measurement_t2000_raw` | `geotraser-t2*` |
| [Uplinks crudos](#4-uplinks-crudos-lorawan_uplink_raw) | `/lorawan_uplink_raw` | `lorawan_uplink_raw` | Cualquiera |

Los tres webhooks reciben el JSON de uplink de TTN y toman los mismos datos LoRaWAN: `end_device_ids` (`device_id`, `dev_eui`, `join_eui`), `uplink_message.decoded_payload` y `uplink_message.rx_metadata` (RSSI, SNR, `gateway_id`).

---

## 1. Webhook TTN del nadador (`/nadadorposicion`)

Archivo: `controler/NadadorposicionControler.java`

| Endpoint | Método Java | Para qué se usa |
|---|---|---|
| `POST /nadadorposicion/webhook-ttn` | `procesarWebhookTTN(Map)` | Recibe el uplink del tracker del nadador y actualiza su posición en vivo y su histórico de ruta |

**Comportamiento**
- Lee de `decoded_payload`: `frame_id`, `bearing`, `emergency`, `battery`.
- RSSI: toma el **mejor** RSSI entre todos los gateways de `rx_metadata`.
- Si `emergency = true` → marca la emergencia (`service.updEmergency(deviceId, true)`) y termina, haya GPS o no.
- Si no hay emergencia, solo procesa frames con GPS (`frame_id == 6`). Las coordenadas salen de `uplink_message.locations["frm-payload"]`; si son nulas o `0.0` se ignoran.
- Con coordenadas válidas:
  - `service.upsertNadador(...)` → posición actual en `nadadorposicion` (lat, lng, bearing, batería, RSSI) y `updEmergency(deviceId, false)`.
  - `historicoService.insertarRuta(...)` → punto en `nadadorhistoricorutas`. El `recorridoId` es un UUID derivado de `deviceId + fecha` (un recorrido por dispositivo por día) y la hora es la de Montevideo.
- El `device_id` de TTN se usa como `usuarioid`.
- Siempre responde `200` con `{"success": ..., "message"/"error": ...}`.

---

## 2. Sensor S2100 (`/sensor_measurement`)

Archivos: `controler/SensorMeasurementControler.java`, `service/SensorMeasurementService.java`, `modeloDAO/SensorMeasurementDAO.java`, `interfaces/SensorMeasurementInterface.java`, `mapper/SensorMeasurementRowMapper.java`, `modelo/SensorMeasurement.java`

| Endpoint | Método Java | Para qué se usa |
|---|---|---|
| `POST /sensor_measurement/webhook-s2100-ttn` | `procesarWebhookTTN(Map)` | Recibe el uplink TTN del data logger S2100 y guarda una fila por cada medición |
| `GET /sensor_measurement/listar` | `listar()` | Lista las mediciones de `geotraser-s2100-1` y `geotraser-s2100-2` |
| `GET /sensor_measurement/listarClave/{devEui}` | `listarClave(devEui)` | Mediciones de un dispositivo por DevEUI, más recientes primero |
| `GET /sensor_measurement/flujo-s2100` | `getFlujo()` | Lee la vista `v_flujo_s2100` (flujo del S2100) |
| `GET /sensor_measurement/listarUltimo/{devEui}/{measurementName}` | `listarUltimoPorDevEuiYMeasurementName(...)` | Última medición de un tipo concreto para un DevEUI (`404` si no hay) |
| `POST /sensor_measurement/agregar` | `add(SensorMeasurement)` | Alta manual de una medición |
| `POST /sensor_measurement/actualizar/{devEui}` | `save(...)` | Actualiza las mediciones del DevEUI |
| `POST /sensor_measurement/eliminar/{devEui}` | `delete(devEui)` | Borra las mediciones del DevEUI |

**Comportamiento del webhook**
- Acepta el payload directo o envuelto en `data`.
- Solo procesa `device_id` que empiecen con `geotraser-s2100`; el resto se ignora (`success: false`).
- Toma RSSI, SNR y `gateway_id` del primer gateway de `rx_metadata`, y la batería de `uplink_message.last_battery_percentage.value`.
- Recorre `decoded_payload.messages` (lista de grupos). Cada elemento con `measurementId` y `measurementValue` se inserta en `sensor_measurement` con `measurementName = type` y `unit`. Si el valor es numérico va a `value_numeric`; si no, a `value_text`.
- Responde con el conteo: `insertados`, `ignorados`, `errores`.

**Modelo `SensorMeasurement`**: columnas LoRaWAN `dev_eui`, `join_eui`, `gateway_id`, `rssi`, `snr`, `battery`, y la relación `uplinkRaw` (`uplink_raw_id`) hacia `LorawanUplinkRaw`.

---

## 3. Tracker T2000 (`/sensor_measurement_t2000_raw`)

Archivos: `controler/SensorMeasurementT2000RawControler.java`, `service/SensorMeasurementT2000RawService.java`, `modeloDAO/SensorMeasurementT2000RawDAO.java`, `interfaces/SensorMeasurementT2000RawInterface.java`, `mapper/SensorMeasurementT2000RawRowMapper.java`, `modelo/SensorMeasurementT2000Raw.java`

| Endpoint | Método Java | Para qué se usa |
|---|---|---|
| `POST /sensor_measurement_t2000_raw/webhook-ttn-t2000` | `webhookTtnT2000(Map)` | Recibe el uplink TTN del tracker T2000, guarda el registro crudo y sincroniza la posición del nadador |
| `GET /sensor_measurement_t2000_raw/listar` | `listar()` | Lista todos los registros T2000 |
| `GET /sensor_measurement_t2000_raw/listarClave/{deviceId}` | `listarClave(deviceId)` | Último registro de un `deviceId` |
| `POST /sensor_measurement_t2000_raw/agregar` | `add(...)` | Alta manual de un registro (`201`) |
| `POST /sensor_measurement_t2000_raw/eliminarTodos` | `eliminarTodos()` | Vacía la tabla |
| — (privado) | `sincronizarNadadorPosicion(deviceId, lat, lng)` | Reenvía la posición a `POST /nadadorposicion/agregar` en el backend de Render |

**Comportamiento del webhook**
- Acepta el payload directo o envuelto en `data`.
- Solo procesa `device_id` que empiecen con `geotraser-t2`.
- Guarda en `sensor_measurement_t2000_raw`: `device_id`, `dev_eui`, `join_eui`, `dev_addr`, `received_at`, `f_port`, `f_cnt`, `frm_payload`, `decoded_payload`, `frequency` (de `settings`), RSSI, SNR y `gateway_id` (primer gateway), y el payload completo en `payload`.
- Busca en `decoded_payload.messages` las mediciones `4197` (longitud) y `4198` (latitud). Si encuentra ambas, llama a `sincronizarNadadorPosicion`.
- Responde `{"success", "resultado", "deviceId", "latitud", "longitud"}`; `500` si hay excepción.

---

## 4. Uplinks crudos (`/lorawan_uplink_raw`)

Archivos: `controler/LorawanUplinkRawControler.java`, `service/LorawanUplinkRawService.java`, `modeloDAO/LorawanUplinkRawDAO.java`, `interfaces/LorawanUplinkRawInterface.java`, `mapper/LorawanUplinkRawRowMapper.java`, `modelo/LorawanUplinkRaw.java`

CRUD de la tabla `lorawan_uplink_raw`, que guarda el uplink LoRaWAN tal cual llega. Ningún webhook escribe en ella hoy; se carga por estos endpoints.

| Endpoint | Método Java | Para qué se usa |
|---|---|---|
| `GET /lorawan_uplink_raw/listar` | `listar()` | Lista todos los uplinks crudos |
| `GET /lorawan_uplink_raw/listarClave/{devEui}` | `listarClave(devEui)` | Un uplink del DevEUI (`LIMIT 1`, sin orden) |
| `POST /lorawan_uplink_raw/agregar` | `add(LorawanUplinkRaw)` | Inserta un uplink |
| `POST /lorawan_uplink_raw/actualizar/{devEui}` | `save(...)` | Actualiza los uplinks del DevEUI |
| `POST /lorawan_uplink_raw/eliminar/{devEui}` | `delete(devEui)` | Borra los uplinks del DevEUI |

**Capas**
- `LorawanUplinkRawInterface`: contrato `listar`, `listarClave`, `add`, `upd`, `del`.
- `LorawanUplinkRawService`: delega en el DAO.
- `LorawanUplinkRawDAO`: SQL con `JdbcTemplate`.
- `LorawanUplinkRawRowMapper`: pasa una fila de `ResultSet` a `LorawanUplinkRaw` (`f_port` queda `null` si viene nulo).

**Modelo `LorawanUplinkRaw`**

| Campo | Columna | Descripción |
|---|---|---|
| `id` | `id` | PK autoincremental |
| `receivedAt` | `received_at` | Momento de recepción en TTN (obligatorio) |
| `deviceId` | `device_id` | ID del dispositivo en TTN |
| `devEui` | `dev_eui` | DevEUI (obligatorio, clave de búsqueda) |
| `joinEui` | `join_eui` | JoinEUI / AppEUI |
| `applicationId` | `application_id` | Aplicación TTN |
| `gatewayId` | `gateway_id` | Gateway que recibió el uplink |
| `fPort` | `f_port` | Puerto LoRaWAN |
| `frmPayload` | `frm_payload` | Payload en Base64 |
| `decodedPayloadJson` | `decoded_payload_json` | Payload decodificado (JSON en texto) |
| `rawJson` | `raw_json` | Mensaje TTN completo (obligatorio) |
| `createdAt` | `created_at` | Fecha de alta (se completa en `@PrePersist`) |
| `measurements` | — | `@OneToMany` hacia `SensorMeasurement.uplinkRaw` |
