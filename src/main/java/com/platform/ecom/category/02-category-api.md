# Category API Documentation

**Base path:** `/api/v1/categories`  
**Module:** Categories  
**Purpose:** Category creation, listing, editing, review, and public category browsing within a website tenant.

## 1. Authentication and tenant context

The controller resolves `websiteId` through `WebsiteRequestResolver.getWebsiteId(httpRequest)`. The website context is supplied by the website API-key mechanism; clients must use the exact API-key header configured in `WebsiteApiKeyFilter` (header name to be confirmed from source).

Management operations receive Spring Security `Authentication` and should be called with:
```http
Authorization: Bearer <access-token>
```

Public endpoints do not take an `Authentication` parameter in the controller. They still resolve the website context, so the website API key/context is required.

Do not send `websiteId` in the request body. The backend resolves the tenant.

## 2. Endpoints

### 2.1 Create category

`POST /api/v1/categories`

**Purpose:** Creates a category for the current website.

**Authentication:** Website API key + authenticated user JWT.

**Request body — CreateCategoryRequest**
```json
{
  "name": "Technology",
  "description": "Technology and software businesses"
}
```

Validation:
- `name`: required, not blank, maximum 100 characters.
- `description`: optional, maximum 500 characters.

**Success:** `201 Created`

**Response — CategoryResponseDto**
```json
{
  "id": 7,
  "websiteId": 3,
  "name": "Technology",
  "slug": "technology",
  "description": "Technology and software businesses",
  "createdById": 25,
  "status": "<CategoryStatus>",
  "reviewedById": null,
  "reviewedAt": null,
  "rejectionReason": null,
  "createdAt": "2026-12-14T10:00:00",
  "updatedAt": "2026-12-14T10:00:00"
}
```
`<CategoryStatus>` is a placeholder: exact enum values must be read from `CategoryStatus.java`.

### 2.2 Get categories

`GET /api/v1/categories`

**Purpose:** Gets categories for the current website. The controller passes the authenticated principal to the service.

**Authentication:** Website API key + authenticated user JWT.

**Request body:** None.

**Success:** `200 OK`

**Response:** Array of `CategoryResponseDto` objects, using the schema in section 3.

### 2.3 Get my categories

`GET /api/v1/categories/mine`

**Purpose:** Gets categories associated with the current user, according to service implementation.

**Authentication:** Website API key + authenticated user JWT.

**Success:** `200 OK`

**Response:** Array of `CategoryResponseDto` objects.

### 2.4 Get category by ID

`GET /api/v1/categories/{categoryId}`

**Path parameter**
| Name | Type | Required | Description |
|---|---|---:|---|
| `categoryId` | Long | Yes | Category ID |

**Authentication:** Website API key + authenticated user JWT.

**Success:** `200 OK` with one `CategoryResponseDto`.

### 2.5 Update category

`PUT /api/v1/categories/{categoryId}`

**Purpose:** Updates a category.

**Authentication:** Website API key + authenticated user JWT with the required category-management permission.

**Request body — UpdateCategoryRequest**
```json
{
  "name": "Software & Technology",
  "description": "Software, technology, and IT-related businesses"
}
```

Validation:
- `name`: required, not blank, maximum 100 characters.
- `description`: optional, maximum 500 characters.

**Success:** `200 OK` with `CategoryResponseDto`.

### 2.6 Approve category

`PATCH /api/v1/categories/{categoryId}/approve`

**Purpose:** Approves a category, subject to service authorization and state rules.

**Authentication:** Website API key + authorized user JWT.

**Request body:** None.

**Success:** `200 OK` with updated `CategoryResponseDto`.

### 2.7 Reject category

`PATCH /api/v1/categories/{categoryId}/reject`

**Purpose:** Rejects a category and may record a rejection reason.

**Authentication:** Website API key + authorized user JWT.

**Request body — ReviewCategoryRequest**
```json
{
  "rejectionReason": "Please provide a clearer category description."
}
```

Validation:
- `rejectionReason`: optional, maximum 500 characters.

**Success:** `200 OK` with updated `CategoryResponseDto`.

### 2.8 Deactivate category

`PATCH /api/v1/categories/{categoryId}/deactivate`

**Purpose:** Deactivates a category, subject to service rules.

**Authentication:** Website API key + authorized user JWT.

**Request body:** None.

**Success:** `200 OK` with updated `CategoryResponseDto`.

### 2.9 Public category list

`GET /api/v1/categories/public`

**Purpose:** Returns public categories for the current website.

**Authentication:** No user JWT parameter is required by this controller. Website API key/context is still resolved.

**Request body:** None.

**Success:** `200 OK`

**Response — array of CategoryPublicResponseDto**
```json
[
  {
    "id": 7,
    "name": "Technology",
    "slug": "technology",
    "description": "Technology and software businesses"
  }
]
```

### 2.10 Public category by slug

`GET /api/v1/categories/public/{slug}`

**Path parameter**
| Name | Type | Required | Description |
|---|---|---:|---|
| `slug` | String | Yes | Public category slug |

**Authentication:** Website API key/context; no user JWT parameter is required by this controller.

**Success:** `200 OK` with one `CategoryPublicResponseDto`.

## 3. Response DTO reference

### CategoryResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Category ID |
| `websiteId` | Long | Tenant website ID |
| `name` | String | Category name |
| `slug` | String | URL-friendly slug |
| `description` | String | Description |
| `createdById` | Long | Creator user ID |
| `status` | CategoryStatus | Current category status |
| `reviewedById` | Long | Reviewer user ID, if reviewed |
| `reviewedAt` | LocalDateTime | Review timestamp |
| `rejectionReason` | String | Rejection reason, if any |
| `createdAt` | LocalDateTime | Creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |

### CategoryPublicResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Category ID |
| `name` | String | Category name |
| `slug` | String | Public URL slug |
| `description` | String | Description |

## 4. WordPress frontend guidance

- Use `/public` endpoints for public navigation and category pages.
- Use `slug` in public URLs, for example `/categories/technology`.
- Use management endpoints only in authenticated dashboard screens.
- Do not expose category approval/rejection/deactivation controls to ordinary public visitors.
- Render status and review actions according to actual role/permission rules and enum values.
- Do not assume that a newly created category is immediately public; verify the service's initial status and approval workflow.

## 5. Error handling to confirm

Obtain the global exception-handler format and document real responses for:
- Invalid/missing API key or unresolved website.
- Missing/expired JWT on protected endpoints.
- Insufficient permissions.
- Category not found in the current website.
- Duplicate category name or slug, if enforced.
- Invalid request fields.
- Invalid state transition (approve/reject/deactivate).

## 6. Follow-up information required

1. `CategoryStatus.java` for exact enum values.
2. `CategoryService.java` for initial status, permission rules, and transition behavior.
3. `WebsiteApiKeyFilter.java` for the exact API-key header.
4. Global exception handler for error response schema.
5. Real Postman responses for public and management flows.
