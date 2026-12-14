# Opportunity API Documentation

**Base path:** `/api/v1/opportunities`  
**Module:** Opportunities  
**Purpose:** Create and manage marketplace opportunities and expose approved/published opportunities to public visitors.

## 1. Authentication and tenant context

The controller obtains `websiteId` through `WebsiteRequestResolver.getWebsiteId(httpRequest)`. The website API-key mechanism establishes the tenant context; confirm the exact API-key header name in `WebsiteApiKeyFilter`.

Management endpoints receive Spring Security `Authentication` and require a user JWT:
```http
Authorization: Bearer <access-token>
```

Public endpoints do not accept an `Authentication` parameter in the controller, but still resolve the website context.

Do not send `websiteId` or `createdById` in the request body. Tenant and user identity are resolved by the backend.

## 2. Endpoints

### 2.1 Create opportunity

`POST /api/v1/opportunities`

**Authentication:** Website API key + authenticated user JWT.

**Request body — CreateOpportunityRequest**
```json
{
  "categoryId": 7,
  "title": "Regional Logistics Business",
  "shortDescription": "Established logistics business available for acquisition.",
  "detailedDescription": "A detailed overview of the business, operations, assets, and opportunity.",
  "opportunityType": "Business Acquisition",
  "technologyInformation": "Uses a cloud-based fleet management platform.",
  "country": "United Kingdom",
  "territory": "South East England",
  "industry": "Logistics",
  "projectDescription": "Description of the business and transaction opportunity.",
  "commercialStructure": "Share sale",
  "indicativeValue": 1250000.00,
  "currency": "GBP",
  "publicationMode": "<PublicationMode>"
}
```

Validation:
- `categoryId`: required.
- `title`: required, not blank, maximum 180 characters.
- `shortDescription`: maximum 500 characters.
- `opportunityType`: maximum 100 characters.
- `country`: maximum 100 characters.
- `territory`: maximum 150 characters.
- `industry`: maximum 150 characters.
- `indicativeValue`: optional, must be zero or greater, maximum 17 integer digits and 2 fractional digits.
- `currency`: optional, if supplied must match three uppercase letters, e.g. `GBP`, `EUR`, `USD`.
- `publicationMode`: required. Exact enum values must be read from `PublicationMode.java`.

**Success:** `201 Created`

**Response:** `OpportunityResponseDto` (schema in section 3).

### 2.2 Get website opportunities

`GET /api/v1/opportunities`

**Authentication:** Website API key + authenticated user JWT.

**Purpose:** Returns opportunities for the current website according to service access rules.

**Success:** `200 OK` with an array of `OpportunityResponseDto`.

### 2.3 Get my opportunities

`GET /api/v1/opportunities/mine`

**Authentication:** Website API key + authenticated user JWT.

**Purpose:** Returns opportunities associated with the authenticated user, according to service implementation.

**Success:** `200 OK` with an array of `OpportunityResponseDto`.

### 2.4 Get opportunity by ID

`GET /api/v1/opportunities/{opportunityId}`

**Path parameter:** `opportunityId` (Long, required).

**Authentication:** Website API key + authenticated user JWT.

**Success:** `200 OK` with one `OpportunityResponseDto`.

### 2.5 Update opportunity

`PUT /api/v1/opportunities/{opportunityId}`

**Path parameter:** `opportunityId` (Long, required).

**Authentication:** Website API key + authenticated user JWT with the required permission/ownership.

**Request body — UpdateOpportunityRequest**
```json
{
  "categoryId": 7,
  "title": "Regional Logistics Business - Updated",
  "shortDescription": "Updated short description.",
  "detailedDescription": "Updated detailed description.",
  "opportunityType": "Business Acquisition",
  "technologyInformation": "Updated technology information.",
  "country": "United Kingdom",
  "territory": "South East England",
  "industry": "Logistics",
  "projectDescription": "Updated project description.",
  "commercialStructure": "Share sale",
  "indicativeValue": 1300000.00,
  "currency": "GBP"
}
```

Validation is the same as the create request except `publicationMode` is not part of the update DTO.

**Success:** `200 OK` with `OpportunityResponseDto`.

### 2.6 Publish opportunity

`PATCH /api/v1/opportunities/{opportunityId}/publish`

**Authentication:** Website API key + authenticated user JWT.

**Request body:** None.

**Success:** `200 OK` with updated `OpportunityResponseDto`.

> The exact distinction between direct publishing and approval must be confirmed from `OpportunityService` and the permission rules.

### 2.7 Approve opportunity

`PATCH /api/v1/opportunities/{opportunityId}/approve`

**Authentication:** Website API key + authorized user JWT.

**Request body:** None.

**Success:** `200 OK` with updated `OpportunityResponseDto`.

### 2.8 Reject opportunity

`PATCH /api/v1/opportunities/{opportunityId}/reject`

**Authentication:** Website API key + authorized user JWT.

**Request body — ReviewOpportunityRequest**
```json
{
  "rejectionReason": "Please provide additional business and financial details."
}
```

Validation:
- `rejectionReason`: optional, maximum 1000 characters.

**Success:** `200 OK` with updated `OpportunityResponseDto`.

### 2.9 Close opportunity

`PATCH /api/v1/opportunities/{opportunityId}/close`

**Authentication:** Website API key + authenticated user JWT.

**Request body:** None.

**Success:** `200 OK` with updated `OpportunityResponseDto`.

### 2.10 Public opportunity list

`GET /api/v1/opportunities/public`

**Purpose:** Returns public published opportunities for the current website.

**Authentication:** Website API key/context; no user JWT parameter is required by this controller.

**Success:** `200 OK` with an array of `OpportunityPublicResponseDto`.

### 2.11 Public opportunity by slug

`GET /api/v1/opportunities/public/{slug}`

**Path parameter:** `slug` (String, required).

**Purpose:** Gets one public opportunity by its slug within the current website.

**Authentication:** Website API key/context; no user JWT parameter is required by this controller.

**Success:** `200 OK` with one `OpportunityPublicResponseDto`.

## 3. Response DTO reference

### OpportunityResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Opportunity ID |
| `websiteId` | Long | Tenant website ID |
| `createdById` | Long | Creator user ID |
| `categoryId` | Long | Category ID |
| `categoryName` | String | Category name |
| `title` | String | Opportunity title |
| `slug` | String | URL-friendly slug |
| `shortDescription` | String | Short summary |
| `detailedDescription` | String | Full description |
| `opportunityType` | String | Opportunity type |
| `technologyInformation` | String | Technology information |
| `country` | String | Country |
| `territory` | String | Territory/region |
| `industry` | String | Industry |
| `projectDescription` | String | Project description |
| `commercialStructure` | String | Commercial structure |
| `indicativeValue` | BigDecimal | Indicative value |
| `currency` | String | Currency code |
| `status` | OpportunityStatus | Workflow status |
| `publicationMode` | PublicationMode | Publication mode |
| `reviewedById` | Long | Reviewer user ID |
| `reviewedAt` | LocalDateTime | Review timestamp |
| `rejectionReason` | String | Rejection reason |
| `suspensionReason` | String | Suspension reason |
| `publishedAt` | LocalDateTime | Publication timestamp |
| `createdAt` | LocalDateTime | Creation timestamp |
| `updatedAt` | LocalDateTime | Last update timestamp |
| `media` | Array of MediaAttachmentResponseDto | Attached media |

### OpportunityPublicResponseDto
| Field | Type | Description |
|---|---|---|
| `id` | Long | Opportunity ID |
| `categoryId` | Long | Category ID |
| `categoryName` | String | Category name |
| `title` | String | Public title |
| `slug` | String | Public URL slug |
| `shortDescription` | String | Short summary |
| `detailedDescription` | String | Full public description |
| `opportunityType` | String | Opportunity type |
| `technologyInformation` | String | Technology information |
| `country` | String | Country |
| `territory` | String | Territory/region |
| `industry` | String | Industry |
| `projectDescription` | String | Project description |
| `commercialStructure` | String | Commercial structure |
| `indicativeValue` | BigDecimal | Indicative value |
| `currency` | String | Currency code |
| `publishedAt` | LocalDateTime | Publication timestamp |
| `media` | Array of MediaAttachmentResponseDto | Public media attachments |

## 4. WordPress frontend guidance

- Use `/public` endpoints for public listing and detail pages.
- Use the returned `slug` for SEO-friendly opportunity URLs.
- Use `categoryId`/`categoryName` for category filtering and labels.
- Use `media` to render images/documents only according to the media DTO's actual fields and access rules.
- Use authenticated endpoints in seller/broker/admin dashboards, not public pages.
- Render status and review controls only for roles with the required permissions.
- Do not assume every opportunity returned by an authenticated endpoint is publicly visible.
- Treat currency as a code and format values in the frontend without changing the stored numeric value.

## 5. Error handling and workflow details to confirm

Document the actual global error response and test:
- Missing/invalid API key or unresolved website.
- Missing/expired JWT on protected endpoints.
- Insufficient permissions or ownership mismatch.
- Opportunity/category not found within the current website.
- Invalid category or inactive/unapproved category.
- Invalid enum values and validation errors.
- Illegal workflow transitions (publish, approve, reject, close).
- Media visibility and access failures.

## 6. Follow-up information required

1. `OpportunityStatus.java` and `PublicationMode.java`.
2. `MediaAttachmentResponseDto.java`.
3. `OpportunityService.java` for status transitions, visibility, permissions, and publication rules.
4. `WebsiteApiKeyFilter.java` for the exact API-key header.
5. Global exception handler and real Postman responses.
