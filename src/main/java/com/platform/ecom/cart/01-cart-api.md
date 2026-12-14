# Cart API Documentation

**Base path:** `/api/v1/cart`  
**Module:** Cart  
**Purpose:** Allows an authenticated marketplace user to view and manage their opportunity cart.

> **Implementation note:** The controller and response DTOs were provided. `AddCartItemRequest` was not provided, so the exact POST request body is intentionally marked as pending verification. Do not invent its field names.

## 1. Request authentication and tenant context

The cart controller receives:
- `WEBSITE_ID` from the request attribute populated by the website API-key filter.
- The current user from Spring Security's `Authentication`.

For WordPress integration, requests will therefore need:
- The website API key in the exact header expected by `WebsiteApiKeyFilter` (**header name must be confirmed from that filter's source**).
- A user access token in `Authorization: Bearer <JWT>` for authenticated cart operations.

`websiteId` and `userId` are not supplied in the request body. The backend derives them from the resolved website context and authenticated principal.

## 2. Endpoints

### 2.1 Get current user's cart

`GET /api/v1/cart`

**Purpose:** Fetches the cart belonging to the authenticated user in the current website.

**Request headers**
```http
<WEBSITE_API_KEY_HEADER>: <website-api-key>
Authorization: Bearer <access-token>
Accept: application/json
```

**Request body:** None.

**Success response — 200 OK**
```json
{
  "id": 12,
  "websiteId": 3,
  "userId": 25,
  "items": [
    {
      "id": 41,
      "opportunityId": 108,
      "opportunityTitle": "Regional Logistics Business",
      "opportunitySlug": "regional-logistics-business",
      "shortDescription": "Established logistics operation available for acquisition.",
      "addedAt": "2026-12-14T10:30:00"
    }
  ],
  "totalItems": 1,
  "createdAt": "2026-12-14T10:25:00",
  "updatedAt": "2026-12-14T10:30:00"
}
```
*Illustrative values; response field names and types follow the supplied DTOs.*

### 2.2 Add an opportunity to the cart

`POST /api/v1/cart/items`

**Purpose:** Adds an opportunity to the authenticated user's cart.

**Request headers**
```http
<WEBSITE_API_KEY_HEADER>: <website-api-key>
Authorization: Bearer <access-token>
Content-Type: application/json
Accept: application/json
```

**Request body:** `AddCartItemRequest` — **pending source DTO**.

The exact JSON body, required fields, validation rules, and whether duplicate items are rejected or treated idempotently must be documented after reviewing:
`com.platform.ecom.cart.dto.request.AddCartItemRequest`

**Success response — 201 Created**

Returns the updated `CartResponseDto`, with the same structure as the GET cart response.

### 2.3 Remove one cart item

`DELETE /api/v1/cart/items/{itemId}`

**Path parameter**
| Name | Type | Required | Description |
|---|---|---:|---|
| `itemId` | Long | Yes | ID of the cart item to remove |

**Request headers**
```http
<WEBSITE_API_KEY_HEADER>: <website-api-key>
Authorization: Bearer <access-token>
```

**Request body:** None.

**Success response — 204 No Content**

No response body.

### 2.4 Clear the cart

`DELETE /api/v1/cart/clear`

**Purpose:** Removes all items from the authenticated user's cart.

**Request headers**
```http
<WEBSITE_API_KEY_HEADER>: <website-api-key>
Authorization: Bearer <access-token>
```

**Request body:** None.

**Success response — 204 No Content**

No response body.

## 3. Response DTO reference

### CartResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Cart ID |
| `websiteId` | Long | Tenant website ID |
| `userId` | Long | Authenticated user ID |
| `items` | Array of CartItemResponseDto | Cart items |
| `totalItems` | int | Number of items |
| `createdAt` | LocalDateTime | Creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### CartItemResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Cart item ID |
| `opportunityId` | Long | Related opportunity ID |
| `opportunityTitle` | String | Opportunity title |
| `opportunitySlug` | String | Opportunity slug |
| `shortDescription` | String | Short opportunity description |
| `addedAt` | LocalDateTime | When the item was added |

## 4. Frontend integration notes

- Display the cart count using `totalItems`.
- Use `opportunitySlug` to link to the opportunity detail page, while retaining `opportunityId` for API actions.
- Refresh the cart after add/remove/clear operations.
- Treat HTTP 204 as success with no JSON body.
- Do not send `websiteId` or `userId` from WordPress as trusted identity values.
- Show an empty-cart state when `items` is an empty array.

## 5. Error handling to confirm

The controller does not define endpoint-specific error response DTOs. Obtain the actual global exception-handler format before documenting exact error JSON.

Test and document:
- Missing/invalid website API key.
- Missing/expired JWT.
- User not permitted to access the cart.
- Cart item does not exist or does not belong to this user's cart.
- Opportunity does not exist, is unavailable, or cannot be added.
- Validation failure for `AddCartItemRequest`.

## 6. Follow-up information required

1. `AddCartItemRequest.java`.
2. `CartService.java` to confirm duplicate-item behavior, cart creation behavior, and ownership checks.
3. `WebsiteApiKeyFilter.java` to confirm the API-key header name.
4. Global exception handler to document error response examples.
5. Tests or Postman results for each endpoint.
