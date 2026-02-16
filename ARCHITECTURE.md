# 🏗️ Trade API Architecture

## Request-Response Flow Diagram

```
┌─────────────────────────────────────────────────────────────────────────┐
│                         HTTP Client                                      │
│                    (Postman, curl, Frontend)                             │
└──────────────────────────────┬──────────────────────────────────────────┘
                               │
                    POST /api/trades
                   CreateTradeRequest
                               │
                               ▼
┌─────────────────────────────────────────────────────────────────────────┐
│                    TradeController                                        │
│  ┌─────────────────────────────────────────────────────────────────┐   │
│  │  @PostMapping createTrade()                                      │   │
│  │  - Validates input with @Valid annotation                        │   │
│  │  - Delegates to service                                          │   │
│  │  - Returns 201 CREATED or passes exception                       │   │
│  └─────────────────────────────────────────────────────────────────┘   │
└──────────────────────────────┬──────────────────────────────────────────┘
                               │
                               ▼
        ┌──────────────────────────────────────────────────────┐
        │              TradeService                            │
        │  ┌──────────────────────────────────────────────┐   │
        │  │  createTrade(CreateTradeRequest)             │   │
        │  │  1. Validate tradeRef uniqueness             │   │
        │  │     ├─ Query database via repository         │   │
        │  │     └─ Throw DuplicateTradeReferenceEx ❌   │   │
        │  │  2. Validate instrument type                 │   │
        │  │     ├─ Enum.valueOf()                        │   │
        │  │     └─ Throw InvalidInstrumentTypeEx ❌      │   │
        │  │  3. Calculate tradeAmount = qty * price ✅  │   │
        │  │  4. Create Trade entity with status=NEW ✅   │   │
        │  │  5. Set createdAt timestamp ✅               │   │
        │  │  6. Save to database via repository          │   │
        │  │  7. Map to TradeResponse ✅                  │   │
        │  └──────────────────────────────────────────────┘   │
        └──────────────────────────────────────────────────────┘
                               │
                    ┌──────────┴──────────┐
                    │                     │
                    ▼ (Success)           ▼ (Exception)
        ┌─────────────────────┐    ┌────────────────────────┐
        │ TradeRepository     │    │ GlobalExceptionHandler │
        │ save(Trade)         │    │ @ControllerAdvice      │
        └──────────┬──────────┘    │                        │
                   │               │ Handles:              │
                   ▼               │ - Duplicate (409)     │
        ┌─────────────────────┐    │ - Invalid Type (400)  │
        │   Database (H2)      │    │ - Validation (400)    │
        │   trades table       │    │ - NotFound (404)      │
        │   - Unique constraint│    │ - Generic (500)       │
        │     on trade_ref     │    │                       │
        └─────────────────────┘    └──────────┬────────────┘
                                              │
        ┌─────────────────────────────────────┴──────────────────┐
        │                                                         │
        ▼                                                         ▼
  ┌──────────────────┐                                  ┌────────────────────┐
  │ TradeResponse    │                                  │ ErrorResponse or   │
  │ (201 CREATED)    │                                  │ ValidationError    │
  │ - id             │                                  │ Response (4xx/5xx) │
  │ - tradeRef       │                                  │ - status           │
  │ - instrumentType │                                  │ - error            │
  │ - quantity       │                                  │ - message          │
  │ - price          │                                  │ - errorCode        │
  │ - tradeAmount ✅ │                                  │ - fieldErrors      │
  │ - status=NEW ✅  │                                  │ - timestamp        │
  │ - createdAt ✅   │                                  │ - path             │
  │ - version        │                                  └────────────────────┘
  └──────────────────┘
        │
        ▼
  ┌────────────────────────┐
  │   HTTP Response        │
  │   JSON Serialization   │
  └──────────────┬─────────┘
                 │
                 ▼
        ┌─────────────────┐
        │  HTTP Client    │
        │  (Success/Error)│
        └─────────────────┘
```

---

## Component Interaction

### 1. **HTTP Request Processing**
```
HTTP POST /api/trades with JSON body
           ↓
  Spring DispatcherServlet
           ↓
  TradeController.createTrade()
           ↓
  @Valid triggers Bean Validation
           ↓
  CreateTradeRequest object created
```

### 2. **Validation Layers**

```
Input Request
    ↓
[Layer 1] Field-Level Validation (@Valid)
    ├─ @NotBlank on tradeRef ✅
    ├─ @NotBlank on instrumentType ✅
    ├─ @Positive on quantity ✅
    └─ @Positive on price ✅
    ↓ (passes to service)
[Layer 2] Business Logic Validation (Service)
    ├─ Uniqueness: existsByTradeRef() ✅
    ├─ Enum validation: InstrumentType.valueOf() ✅
    └─ All validations passed → Create Trade
    ↓
[Layer 3] Database Constraints
    ├─ Unique constraint on trade_ref ✅
    └─ Non-nullable columns ✅
```

### 3. **Exception Handling Flow**

```
Exception Thrown
    ↓
GlobalExceptionHandler catches
    ↓
├─ DuplicateTradeReferenceException
│  └─ 409 CONFLICT
│     └─ ErrorResponse with errorCode="DUPLICATE_TRADE_REF"
│
├─ InvalidInstrumentTypeException
│  └─ 400 BAD_REQUEST
│     └─ ErrorResponse with errorCode="INVALID_INSTRUMENT_TYPE"
│
├─ MethodArgumentNotValidException
│  └─ 400 BAD_REQUEST
│     └─ ValidationErrorResponse with fieldErrors map
│
├─ TradeNotFoundException
│  └─ 404 NOT_FOUND
│     └─ ErrorResponse with errorCode="TRADE_NOT_FOUND"
│
└─ Generic Exception
   └─ 500 INTERNAL_SERVER_ERROR
      └─ ErrorResponse with errorCode="INTERNAL_ERROR"
```

### 4. **Data Flow**

```
CreateTradeRequest
    {
      tradeRef: "TRD001",
      instrumentType: "EQUITY",
      quantity: 100,
      price: 50
    }
    ↓
TradeService.createTrade()
    ↓
Create Trade entity
    {
      id: null (auto-generated),
      tradeRef: "TRD001",
      instrumentType: EQUITY (enum),
      quantity: 100,
      price: 50,
      tradeAmount: 5000 (calculated),
      status: NEW (default),
      createdAt: LocalDateTime.now(),
      version: 0
    }
    ↓
Repository.save()
    ↓
Database Insert
    ↓
Retrieved Trade with id=1, version=0
    ↓
Map to TradeResponse
    {
      id: 1,
      tradeRef: "TRD001",
      instrumentType: "EQUITY",
      quantity: 100,
      price: 50,
      tradeAmount: 5000,
      status: "NEW",
      createdAt: 2026-02-16T10:30:45,
      version: 0
    }
    ↓
Return 201 CREATED
```

---

## Package Structure

```
com.gp.trdapi/
│
├── controller/
│   └── TradeController           [HTTP Layer]
│       ├─ @RestController
│       ├─ @PostMapping
│       └─ Delegates to service
│
├── service/
│   └── TradeService              [Business Logic Layer]
│       ├─ Validation logic
│       ├─ Calculations
│       ├─ DTO mapping
│       └─ @Transactional
│
├── repository/
│   └── TradeRepository           [Data Access Layer]
│       ├─ Database queries
│       ├─ findByTradeRef()
│       └─ existsByTradeRef()
│
├── entity/
│   └── Trade                     [Domain Model]
│       ├─ @Entity
│       ├─ @Table with constraints
│       ├─ JPA annotations
│       └─ Business logic methods
│
├── enum/
│   ├── InstrumentType            [Value Objects]
│   │   └─ EQUITY, FX
│   └── TradeStatus
│       └─ NEW, VALIDATED, SETTLED, FAILED
│
├── dto/
│   ├── request/
│   │   └── CreateTradeRequest    [Input DTO]
│   │       ├─ Input validation
│   │       └─ Only request fields
│   │
│   └── response/
│       ├── TradeResponse          [Output DTO]
│       │   ├─ All trade fields
│       │   └─ System-generated fields
│       │
│       └── ErrorResponse          [Error DTOs]
│           ├─ ErrorResponse
│           └─ ValidationErrorResponse
│
├── exception/
│   ├── TradeExceptions           [Custom Exceptions]
│   │   ├─ TradeException (base)
│   │   ├─ DuplicateTradeReferenceException
│   │   ├─ InvalidInstrumentTypeException
│   │   └─ TradeNotFoundException
│   │
│   └── GlobalExceptionHandler    [Error Handler]
│       ├─ @ControllerAdvice
│       ├─ Centralized handling
│       └─ Consistent responses
│
└── documentation/
    └── APIDocumentation          [Documentation]
        └─ Complete API reference
```

---

## Request-Response Examples

### Success Path (201)
```
Request:
POST /api/trades HTTP/1.1
Content-Type: application/json

{
  "tradeRef": "TRD001",
  "instrumentType": "EQUITY",
  "quantity": 100,
  "price": 50
}

Response:
HTTP/1.1 201 Created
Content-Type: application/json

{
  "id": 1,
  "tradeRef": "TRD001",
  "instrumentType": "EQUITY",
  "quantity": 100,
  "price": 50,
  "tradeAmount": 5000,
  "status": "NEW",
  "createdAt": "2026-02-16T10:30:45.123456",
  "version": 0
}
```

### Error Path (409 Conflict)
```
Request:
POST /api/trades HTTP/1.1
Content-Type: application/json

{
  "tradeRef": "TRD001",      // Already exists
  "instrumentType": "FX",
  "quantity": 200,
  "price": 75
}

Response:
HTTP/1.1 409 Conflict
Content-Type: application/json

{
  "timestamp": "2026-02-16T10:31:00.654321",
  "status": 409,
  "error": "Conflict",
  "message": "Trade reference 'TRD001' already exists",
  "path": "/api/trades",
  "errorCode": "DUPLICATE_TRADE_REF"
}
```

### Error Path (400 Validation)
```
Request:
POST /api/trades HTTP/1.1
Content-Type: application/json

{
  "tradeRef": "TRD002",
  "instrumentType": "EQUITY",
  "quantity": 0,              // Invalid: must be > 0
  "price": 50
}

Response:
HTTP/1.1 400 Bad Request
Content-Type: application/json

{
  "timestamp": "2026-02-16T10:31:15.987654",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/trades",
  "errorCode": "VALIDATION_ERROR",
  "fieldErrors": {
    "quantity": "Quantity must be greater than zero"
  }
}
```

---

## Key Design Principles Applied

| Principle | Implementation | Benefit |
|-----------|----------------|---------|
| **SRP** | Separate Request/Response DTOs | Each class has one reason to change |
| **DRY** | Global Exception Handler | No exception handling in controller |
| **SOLID** | Dependency Injection | Loose coupling, testable code |
| **Clean Code** | Clear method names, comments | Maintainable and understandable |
| **API Standards** | Proper HTTP status codes | Predictable client behavior |
| **Validation** | Multi-layer validation | Robust input handling |
| **Logging** | Appropriate log levels | Better debugging and monitoring |
| **Transactions** | @Transactional | Data consistency |
| **Immutability** | Non-data class entity | JPA compatibility |
| **Documentation** | JavaDoc + comments | Self-documenting code |
