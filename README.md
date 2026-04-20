# Smart Campus Sensor & Room Management API

This project is a JAX-RS RESTful API for managing campus rooms, sensors, and sensor readings using in-memory data structures (`ConcurrentHashMap`, `CopyOnWriteArrayList`) only.

## Technology Stack

- Java 17
- Maven
- JAX-RS (Jersey)
- Grizzly HTTP server
- JSON (Jackson via Jersey)

## How to Build and Run

Running from IDE, run `Main.java` and keep the run process active. The console prints:
- `http://localhost:8080/api/v1`
- `http://localhost:8080/api/v1/rooms`

## API Overview

- `GET /api/v1` - discovery endpoint with API metadata and links
- `GET /api/v1/rooms` - list rooms
- `POST /api/v1/rooms` - create room
- `GET /api/v1/rooms/{roomId}` - get room by id
- `DELETE /api/v1/rooms/{roomId}` - delete room (blocked if sensors still linked)
- `GET /api/v1/sensors` - list sensors (optional `?type=...` filter)
- `POST /api/v1/sensors` - create sensor (requires valid `roomId`)
- `GET /api/v1/sensors/{sensorId}` - get sensor by id
- `GET /api/v1/sensors/{sensorId}/readings` - list reading history
- `POST /api/v1/sensors/{sensorId}/readings` - add a reading and update sensor `currentValue`
- `GET /api/v1/testing/errors/500` - intentionally trigger generic 500 mapper for demonstration

## Sample curl Commands

### 1) Discovery
```bash
curl -X GET http://localhost:8080/api/v1
```

### 2) Create a Room
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"LIB-301\",\"name\":\"Library Quiet Study\",\"capacity\":80}"
```

### 3) Create a Sensor Linked to Existing Room
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"TEMP-001\",\"type\":\"Temperature\",\"status\":\"ACTIVE\",\"currentValue\":22.4,\"roomId\":\"LIB-301\"}"
```

### 4) Add Sensor Reading
```bash
curl -X POST http://localhost:8080/api/v1/sensors/TEMP-001/readings \
  -H "Content-Type: application/json" \
  -d "{\"value\":23.1}"
```

### 5) Filter Sensors by Type
```bash
curl -X GET "http://localhost:8080/api/v1/sensors?type=Temperature"
```

### 6) Trigger 409 (Delete Room With Assigned Sensors)
```bash
curl -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 7) Trigger 422 (Sensor Points To Missing Room)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"CO2-404\",\"type\":\"CO2\",\"status\":\"ACTIVE\",\"currentValue\":400,\"roomId\":\"NO-SUCH-ROOM\"}"
```

### 8) Trigger 403 (Sensor In MAINTENANCE Posting Reading)
```bash
curl -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"TEMP-M01\",\"type\":\"Temperature\",\"status\":\"MAINTENANCE\",\"currentValue\":20.0,\"roomId\":\"LIB-301\"}"

curl -X POST http://localhost:8080/api/v1/sensors/TEMP-M01/readings \
  -H "Content-Type: application/json" \
  -d "{\"value\":21.0}"
```

### 9) Trigger 409 (Duplicate Room ID)
```bash
curl -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d "{\"id\":\"LIB-301\",\"name\":\"Duplicate Room\",\"capacity\":10}"
```

### 10) Trigger 500 (Global Safety Net Demo)
```bash
curl -X GET http://localhost:8080/api/v1/testing/errors/500
```

## Postman Quick Setup

1. Create a collection named `Smart Campus API`.
2. Add collection variable:
   - `baseUrl = http://localhost:8080/api/v1`
3. Build requests using `{{baseUrl}}`:
   - `GET {{baseUrl}}`
   - `POST {{baseUrl}}/rooms`
   - `POST {{baseUrl}}/sensors`
   - `POST {{baseUrl}}/sensors/TEMP-001/readings`
4. For every POST, set:
   - Header: `Content-Type: application/json`
   - Body mode: `raw` -> `JSON`

## Troubleshooting

- `localhost` not opening: verify `Main.java` is still running and terminal has no startup error.
- `415 Unsupported Media Type`: set `Content-Type: application/json`.
- `422 Linked resource not found`: create the room first, then create the sensor referencing that room.
- `409 Room not empty`: this is expected if you try to delete a room with assigned sensors.

