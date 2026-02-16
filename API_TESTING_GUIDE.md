# 🧪 API Testing Guide

## Quick Test Commands

### ✅ **Success Case - Valid Trade Creation (201 Created)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD001",
    "instrumentType": "EQUITY",
    "quantity": 100,
    "price": 50
  }'
```

**Expected Response:**
```json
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

---

### ❌ **Validation Error - Zero Quantity (400 Bad Request)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD002",
    "instrumentType": "EQUITY",
    "quantity": 0,
    "price": 50
  }'
```

**Expected Response (400):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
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

### ❌ **Validation Error - Negative Price (400 Bad Request)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD003",
    "instrumentType": "EQUITY",
    "quantity": 100,
    "price": -50
  }'
```

**Expected Response (400):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/trades",
  "errorCode": "VALIDATION_ERROR",
  "fieldErrors": {
    "price": "Price must be greater than zero"
  }
}
```

---

### ❌ **Validation Error - Blank Trade Ref (400 Bad Request)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "",
    "instrumentType": "EQUITY",
    "quantity": 100,
    "price": 50
  }'
```

**Expected Response (400):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/trades",
  "errorCode": "VALIDATION_ERROR",
  "fieldErrors": {
    "tradeRef": "Trade reference cannot be blank"
  }
}
```

---

### ❌ **Invalid Instrument Type (400 Bad Request)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD004",
    "instrumentType": "CRYPTO",
    "quantity": 100,
    "price": 50
  }'
```

**Expected Response (400):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid instrument type 'CRYPTO'. Valid values are: EQUITY, FX",
  "path": "/api/trades",
  "errorCode": "INVALID_INSTRUMENT_TYPE"
}
```

---

### ❌ **Duplicate Trade Reference (409 Conflict)**

First request:
```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD005",
    "instrumentType": "EQUITY",
    "quantity": 100,
    "price": 50
  }'
```

Response: 201 Created ✅

Then repeat the same request:
```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD005",
    "instrumentType": "FX",
    "quantity": 200,
    "price": 75
  }'
```

**Expected Response (409):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
  "status": 409,
  "error": "Conflict",
  "message": "Trade reference 'TRD005' already exists",
  "path": "/api/trades",
  "errorCode": "DUPLICATE_TRADE_REF"
}
```

---

### ❌ **Multiple Validation Errors (400 Bad Request)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "",
    "instrumentType": "BONDS",
    "quantity": -100,
    "price": -50
  }'
```

**Expected Response (400):**
```json
{
  "timestamp": "2026-02-16T10:30:45.123456",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed for one or more fields",
  "path": "/api/trades",
  "errorCode": "VALIDATION_ERROR",
  "fieldErrors": {
    "tradeRef": "Trade reference cannot be blank",
    "quantity": "Quantity must be greater than zero",
    "price": "Price must be greater than zero"
  }
}
```

---

### ✅ **Valid Trade with FX Instrument (201 Created)**

```bash
curl -X POST http://localhost:8080/api/trades \
  -H "Content-Type: application/json" \
  -d '{
    "tradeRef": "TRD006",
    "instrumentType": "FX",
    "quantity": 10000,
    "price": 1.25
  }'
```

**Expected Response:**
```json
{
  "id": 2,
  "tradeRef": "TRD006",
  "instrumentType": "FX",
  "quantity": 10000,
  "price": 1.25,
  "tradeAmount": 12500.00,
  "status": "NEW",
  "createdAt": "2026-02-16T10:35:20.654321",
  "version": 0
}
```

---

## PowerShell Examples

### Success Case
```powershell
$body = @{
    tradeRef = "TRD007"
    instrumentType = "EQUITY"
    quantity = 500
    price = 100
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/trades" `
  -Method POST `
  -ContentType "application/json" `
  -Body $body
```

### Duplicate Trade
```powershell
$body = @{
    tradeRef = "TRD007"
    instrumentType = "FX"
    quantity = 1000
    price = 2.5
} | ConvertTo-Json

Invoke-WebRequest -Uri "http://localhost:8080/api/trades" `
  -Method POST `
  -ContentType "application/json" `
  -Body $body
```

---

## Using Postman/Insomnia

### Request Details

**Method:** POST
**URL:** `http://localhost:8080/api/trades`

**Headers:**
```
Content-Type: application/json
```

**Body (JSON):**
```json
{
  "tradeRef": "TRD008",
  "instrumentType": "EQUITY",
  "quantity": 250,
  "price": 75
}
```

---

## Database Verification (H2 Console)

Access H2 Console at: `http://localhost:8080/h2-console`

**Query to verify trades:**
```sql
SELECT * FROM trades;
```

**Query to check unique constraint:**
```sql
SELECT * FROM trades WHERE trade_ref = 'TRD001';
```

---

## Expected Trade Amount Calculations

| Quantity | Price | Trade Amount | Status |
|----------|-------|--------------|--------|
| 100 | 50 | 5,000.00 | ✅ Valid |
| 10,000 | 1.25 | 12,500.00 | ✅ Valid |
| 500 | 100 | 50,000.00 | ✅ Valid |
| 0 | 50 | N/A | ❌ Fails validation |
| 100 | 0 | N/A | ❌ Fails validation |
| -100 | 50 | N/A | ❌ Fails validation |
| 100 | -50 | N/A | ❌ Fails validation |

---

## Validation Summary

| Field | Rules | Example Valid | Example Invalid |
|-------|-------|---------------|-----------------|
| **tradeRef** | @NotBlank | "TRD001" | "" or null |
| **instrumentType** | @NotBlank, Enum (EQUITY, FX) | "EQUITY" | "CRYPTO" or "" |
| **quantity** | @NotNull, @Positive | 100 | 0, -50, null |
| **price** | @NotNull, @Positive | 50 | 0, -25, null |

---

## Error Code Reference

| Error Code | HTTP Status | Cause |
|-----------|-------------|-------|
| `VALIDATION_ERROR` | 400 | Field validation failed |
| `INVALID_INSTRUMENT_TYPE` | 400 | Invalid enum value |
| `DUPLICATE_TRADE_REF` | 409 | Trade reference already exists |
| `TRADE_NOT_FOUND` | 404 | Trade ID doesn't exist |
| `INTERNAL_ERROR` | 500 | Unexpected server error |
