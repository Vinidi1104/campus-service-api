# Smart Campus API

## Overview

This project is a JAX-RS REST API for a simple Smart Campus system.
It manages:

* rooms
* sensors
* sensor reading history
* custom error handling with JSON responses
* request and response logging

The API uses **in-memory data structures only** (`HashMap` and `ArrayList`) as required by the coursework. There is **no database**.

Base path:

```text
/api/v1
```

Main collections:

* `/api/v1/rooms`
* `/api/v1/sensors`
* `/api/v1/sensors/{sensorId}/readings`

---

## API Design Summary

### Main resources

* **RootResource** -> discovery endpoint
* **RoomResource** -> room list, create, get by id, delete
* **SensorResource** -> sensor list, create, get by id, filter by type
* **SensorReadingResource** -> reading history and new readings for one sensor

### In-memory stores

* **RoomStore** -> stores rooms
* **SensorStore** -> stores sensors
* **ReadingStore** -> stores reading history

### Error handling

Custom exceptions and mappers are used for clean JSON errors:

* `RoomNotEmptyException` -> **409 Conflict**
* `LinkedResourceNotFoundException` -> **422 Unprocessable Entity**
* `SensorUnavailableException` -> **403 Forbidden**
* `GlobalExceptionMapper` -> **500 Internal Server Error**

All error responses follow the same style:

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Room cannot be deleted because sensors are still assigned."
}
```

### Logging

`LoggingFilter` logs:

* HTTP method
* request URI
* final response status code

---

## Project Structure

```text
src/main/java/com/campus
├── api
│   └── CampusApplication.java
├── exceptions
│   ├── GlobalExceptionMapper.java
│   ├── LinkedResourceNotFoundException.java
│   ├── LinkedResourceNotFoundExceptionMapper.java
│   ├── LoggingFilter.java
│   ├── RoomNotEmptyException.java
│   ├── RoomNotEmptyExceptionMapper.java
│   ├── SensorUnavailableException.java
│   └── SensorUnavailableExceptionMapper.java
├── model
│   ├── Room.java
│   ├── Sensor.java
│   └── SensorReading.java
├── routes
│   ├── RootResource.java
│   ├── RoomResource.java
│   ├── SensorResource.java
│   └── SensorReadingResource.java
└── store
    ├── RoomStore.java
    ├── SensorStore.java
    └── ReadingStore.java
```

---

## Requirements

* Java 17
* Maven

---

## How to Build and Run

### 1. Clone the repository

```bash
git clone <your-public-github-repo-url>
cd <your-project-folder>
```

### 2. Build the project

```bash
mvn clean package
```

### 3. Run the server

```bash
mvn tomcat7:run
```

### 4. Open the API

```text
http://localhost:8080/api/v1/
```

---

## Default Sample Data

### Rooms

* `LIB-301` -> Library Quiet Study
* `ENG-201` -> Engineering Lab
* `HALL-1` -> Main Lecture Hall

### Sensors

* `TEMP-001` -> Temperature -> `LIB-301`
* `CO2-001` -> CO2 -> `LIB-301`
* `OCC-101` -> Occupancy -> `ENG-201` -> status `MAINTENANCE`

---

## Sample curl Commands

### 1. Discovery endpoint

```bash
curl -i http://localhost:8080/api/v1/
```

### 2. Get all rooms

```bash
curl -i http://localhost:8080/api/v1/rooms
```

### 3. Create a new room

```bash
curl -i -X POST http://localhost:8080/api/v1/rooms \
  -H "Content-Type: application/json" \
  -d '{
    "id": "SCI-101",
    "name": "Science Lab",
    "capacity": 40,
    "sensorIds": []
  }'
```

### 4. Get a room by id

```bash
curl -i http://localhost:8080/api/v1/rooms/SCI-101
```

### 5. Delete an empty room

```bash
curl -i -X DELETE http://localhost:8080/api/v1/rooms/HALL-1
```

### 6. Try to delete a room that still has sensors

```bash
curl -i -X DELETE http://localhost:8080/api/v1/rooms/LIB-301
```

### 7. Get all sensors

```bash
curl -i http://localhost:8080/api/v1/sensors
```

### 8. Filter sensors by type

```bash
curl -i "http://localhost:8080/api/v1/sensors?type=CO2"
```

### 9. Create a sensor with a valid room

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-777",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 22.5,
    "roomId": "SCI-101"
  }'
```

### 10. Create a sensor with an invalid room

```bash
curl -i -X POST http://localhost:8080/api/v1/sensors \
  -H "Content-Type: application/json" \
  -d '{
    "id": "TEMP-999",
    "type": "Temperature",
    "status": "ACTIVE",
    "currentValue": 21.0,
    "roomId": "NO-ROOM"
  }'
```

---

## What This Implementation Covers

### Part 1: Setup & Discovery

* JAX-RS application setup with versioned base path
* discovery endpoint returning API metadata and links

### Part 2: Room Management

* get all rooms
* create room
* get room by id
* delete room
* prevent deleting rooms that still contain sensors

### Part 3: Sensors & Filtering

* get all sensors
* create sensor
* validate room existence before sensor creation
* filter sensors using query parameter `type`

### Part 4: Sub-Resources

* sub-resource locator for `/sensors/{sensorId}/readings`
* get reading history
* add new reading
* update parent sensor `currentValue`

### Part 5: Error Handling & Logging

* custom exception mapping
* clean JSON error responses
* global 500 fallback
* request and response logging filter

---

## Report Answers

## 1.1 Architecture & Config

By default, a JAX-RS resource class is request-scoped. That means a new resource object is normally created for each incoming request, not shared as one singleton across all requests.

This matters because the resource objects themselves are not the main shared state in this project. The shared state is inside the static in-memory stores (`RoomStore`, `SensorStore`, and `ReadingStore`). Since many requests can hit the API at the same time, those shared collections could suffer race conditions if two threads modify them together.

To reduce that risk, the store methods are marked `synchronized`. That means only one thread can enter each store method at a time, which helps protect the `HashMap` and `ArrayList` data from inconsistent updates and accidental data loss.

## 1.2 Discovery Endpoint

Hypermedia is useful because it makes the API easier to explore from the response itself instead of forcing the client to rely fully on separate static documentation.

In this project, the discovery endpoint returns the API version, contact details, and links to the main collections. This gives clients a simple starting point and makes the API more self-describing.

Compared with static docs, hypermedia is better because the server can expose the current valid paths directly in responses. That reduces guesswork and makes client integration easier when the API grows.

## 2.1 Room Implementation

Returning only room IDs makes the payload smaller, so it saves bandwidth and is faster for large lists. But then the client must send more requests to fetch the full room details one by one.

Returning full room objects gives the client more data immediately, so the API is easier to use and reduces follow-up requests. The downside is that the response is larger.

For this coursework, returning full room objects is a practical choice because it keeps the API simpler and more useful for testing and demonstration.

## 2.2 Deletion & Logic

In this implementation, DELETE is idempotent in terms of final server state.

If the room is empty and the first DELETE succeeds, the room is removed and the server returns `204 No Content`. If the same DELETE is sent again, the room is already gone, so the server returns `404 Not Found`. The response code changes, but the final state is still the same: the room does not exist.

If the room still has sensors, the request is blocked with `409 Conflict`. Repeating the same DELETE keeps the room unchanged until the sensors are removed. So the request does not create new side effects.

## 3.1 Sensor Integrity

`@Consumes(MediaType.APPLICATION_JSON)` tells JAX-RS that the POST endpoint only accepts JSON.

If a client sends something like `text/plain` or `application/xml`, JAX-RS checks the request content type before the method is executed. Because the media type does not match what the method consumes, the runtime rejects the request and returns `415 Unsupported Media Type`.

So the request fails before the business logic runs, which protects the API from invalid payload formats.

## 3.2 Filtered Retrieval

`@QueryParam` is a better choice for filtering because filtering changes which items from the same collection are returned, but it does not create a completely different resource.

For example, `/sensors` means the sensor collection, while `/sensors?type=CO2` means the same collection with a filter applied.

A path such as `/sensors/type/CO2` is more rigid and makes the filter look like a separate resource path. Query parameters are cleaner for optional search conditions, easier to extend, and better suited for combining filters later.

## 4.1 Sub-Resource Locator

The sub-resource locator pattern helps keep the API organised by pushing nested logic into a dedicated class.

In this project, `SensorResource` handles top-level sensor operations, while `SensorReadingResource` handles reading history for one sensor. That separation keeps each class focused on one responsibility.

In a larger API, this is easier to maintain than placing every nested route inside one huge controller class. It improves readability, makes testing easier, and reduces the chance of mixing unrelated logic together.

## 5.2 Specific Exceptions

HTTP `422 Unprocessable Entity` is more accurate than `404 Not Found` when the endpoint itself exists and the JSON body is valid, but a referenced value inside the payload is wrong.

In this case, `POST /sensors` is a valid endpoint and the request body can still be valid JSON. The real problem is that the `roomId` inside the payload refers to a room that does not exist.

A `404` usually means the requested URL resource was not found. Here, the missing thing is not the endpoint path but a linked value inside the request body, so `422` is a better semantic fit.

## 5.4 Global Safety Net

Exposing raw stack traces is risky because they can reveal internal technical details that attackers should not see.

A stack trace can expose package names, class names, method names, source file names, line numbers, framework details, and hints about how the code is structured internally. That information can help an attacker understand the system and look for weak points.

Because of that, the global exception mapper returns a clean generic `500 Internal Server Error` JSON response instead of leaking internal details.

## 5.5 Logging Filters

Using JAX-RS filters for logging is better because logging is a cross-cutting concern. It applies to many endpoints, not just one.

If logging code is manually inserted into every method, the project becomes repetitive and harder to maintain. It is also easy to forget logging in one endpoint.

With filters, the logging is centralised in one place and automatically runs for every request and response. That keeps the resource classes cleaner and makes the behaviour consistent across the API.

---

## Notes

* Data is stored in memory only, so it resets when the server restarts.
* This project follows the coursework rule of using JAX-RS and in-memory collections instead of a database.
* The report answers are written to match the current implementation directly, not an imagined version of the system.
