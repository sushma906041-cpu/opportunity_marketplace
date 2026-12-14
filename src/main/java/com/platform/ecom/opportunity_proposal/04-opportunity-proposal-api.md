# Opportunity Proposal API Documentation

**Base path:** `/api/v1`  
**Module:** Opportunity Proposals  
**Purpose:** Allows authenticated users to submit and manage proposals for opportunities, and allows website managers to review proposals.

## 1. Authentication and tenant context

All controller methods receive `WEBSITE_ID` as a request attribute. The website API-key filter establishes the tenant context; confirm its exact header name from `WebsiteApiKeyFilter`.

All endpoints in this controller receive Spring Security `Authentication`, so send:
```http
Authorization: Bearer <access-token>
```

The backend derives the tenant and authenticated user. Do not submit `websiteId`, applicant `userId`, or reviewer `userId` in the request body.

## 2. Endpoints

### 2.1 Submit proposal for an opportunity

`POST /api/v1/opportunities/{opportunityId}/proposals`

**Path parameter**
| Name | Type | Required | Description |
|---|---|---:|---|
| `opportunityId` | Long | Yes | Opportunity receiving the proposal |

**Request body — CreateProposalRequest**
```json
{
  "title": "Acquisition Proposal",
  "coverMessage": "We are interested in discussing this opportunity and believe our experience is a strong fit.",
  "proposedSolution": "Our proposed transaction and execution plan.",
  "approach": "Initial assessment, due diligence, negotiation, and completion.",
  "deliverables": "Due diligence findings and transaction completion plan.",
  "timeline": "12 weeks",
  "proposedBudget": 950000.00,
  "currency": "GBP"
}
```

Validation:
- `title`: required, not blank, maximum 180 characters.
- `coverMessage`: optional, maximum 10000 characters.
- `proposedSolution`: required, not blank.
- `timeline`: maximum 150 characters.
- `proposedBudget`: optional, must be greater than zero, maximum 17 integer digits and 2 fractional digits.
- `currency`: optional, if supplied must be three uppercase letters.

**Success:** `201 Created`

**Response:** `OpportunityProposalResponseDto`.

> The `OpportunityProposalResponseDto` source was not included in the supplied code. Its exact response fields and a reliable response JSON example are pending that DTO.

### 2.2 Get my proposals

`GET /api/v1/proposals/my`

**Purpose:** Returns proposals submitted by the authenticated user within the current website.

**Request body:** None.

**Success:** `200 OK`

**Response:** Array of `OpportunityProposalResponseDto` objects.

### 2.3 Get one proposal

`GET /api/v1/proposals/{proposalId}`

**Path parameter:** `proposalId` (Long, required).

**Purpose:** Gets one proposal, subject to service authorization.

**Success:** `200 OK` with one `OpportunityProposalResponseDto`.

### 2.4 Get proposals for an opportunity

`GET /api/v1/opportunities/{opportunityId}/proposals`

**Path parameter:** `opportunityId` (Long, required).

**Purpose:** Website-management endpoint to list proposals for one opportunity.

**Success:** `200 OK` with an array of `OpportunityProposalResponseDto`.

**Authorization:** Exact required permission/role must be confirmed from `OpportunityProposalService`.

### 2.5 Update own proposal

`PUT /api/v1/proposals/{proposalId}`

**Path parameter:** `proposalId` (Long, required).

**Purpose:** Edits the authenticated user's proposal, subject to service rules.

**Request body — UpdateProposalRequest**
```json
{
  "title": "Updated Acquisition Proposal",
  "coverMessage": "Updated cover message.",
  "proposedSolution": "Updated proposed solution.",
  "approach": "Updated approach.",
  "deliverables": "Updated deliverables.",
  "timeline": "10 weeks",
  "proposedBudget": 975000.00,
  "currency": "GBP"
}
```

Validation:
- `title`: required, not blank, maximum 180 characters.
- `coverMessage`: optional, maximum 10000 characters.
- `proposedSolution`: required, not blank.
- `timeline`: maximum 150 characters.
- `proposedBudget`: optional, must be greater than zero, maximum 17 integer digits and 2 fractional digits.
- `currency`: optional, if supplied must be three uppercase letters.

**Success:** `200 OK` with `OpportunityProposalResponseDto`.

### 2.6 Withdraw own proposal

`PATCH /api/v1/proposals/{proposalId}/withdraw`

**Path parameter:** `proposalId` (Long, required).

**Purpose:** Withdraws the authenticated user's proposal, subject to proposal state rules.

**Request body:** None.

**Success:** `200 OK` with updated `OpportunityProposalResponseDto`.

### 2.7 Review proposal

`PATCH /api/v1/proposals/{proposalId}/review`

**Path parameter:** `proposalId` (Long, required).

**Purpose:** Allows an authorized website manager to review a proposal.

**Request body — ReviewProposalRequest**
```json
{
  "status": "<ProposalStatus>",
  "responseMessage": "Thank you. We would like to proceed to the next discussion stage."
}
```

Validation:
- `status`: required `ProposalStatus` enum.
- `responseMessage`: optional, maximum 10000 characters.

The exact accepted `ProposalStatus` values must be read from `ProposalStatus.java`. Do not guess the enum values.

**Success:** `200 OK` with updated `OpportunityProposalResponseDto`.

## 3. Request DTO reference

### CreateProposalRequest
| Field | Type | Required | Validation |
|---|---|---:|---|
| `title` | String | Yes | Not blank; max 180 |
| `coverMessage` | String | No | Max 10000 |
| `proposedSolution` | String | Yes | Not blank |
| `approach` | String | No | No DTO constraint shown |
| `deliverables` | String | No | No DTO constraint shown |
| `timeline` | String | No | Max 150 |
| `proposedBudget` | BigDecimal | No | Greater than 0; up to 17 integer and 2 fractional digits |
| `currency` | String | No | If supplied, three uppercase letters |

### UpdateProposalRequest
Same fields and validation constraints as `CreateProposalRequest`.

### ReviewProposalRequest
| Field | Type | Required | Validation |
|---|---|---:|---|
| `status` | ProposalStatus | Yes | Must be a valid enum value |
| `responseMessage` | String | No | Max 10000 |

## 4. WordPress frontend guidance

- Provide a proposal submission form on eligible opportunity detail pages.
- Require login before submitting, viewing personal proposals, editing, or withdrawing.
- Show a user's own proposals in a dashboard using `GET /api/v1/proposals/my`.
- Show opportunity-level proposal management only to authorized website managers.
- Allow editing/withdrawal only when the backend permits the current proposal state.
- Present review status and response message from the actual response DTO once supplied.
- Do not let the browser choose applicant or reviewer identity; the backend derives identity from JWT.
- Do not hardcode status options until `ProposalStatus.java` is inspected.

## 5. Error handling and workflow details to confirm

Obtain the real global error response and test:
- Missing/invalid website API key.
- Missing/expired JWT.
- Proposal not found in current website.
- User attempts to view/edit/withdraw another user's proposal.
- User attempts to submit a proposal to an unavailable or ineligible opportunity.
- Duplicate proposal rules, if any.
- Invalid proposal status or illegal review transition.
- Editing or withdrawal after review, if restricted.
- Insufficient manager permissions.

## 6. Follow-up information required

1. `OpportunityProposalResponseDto.java` (essential for response documentation).
2. `ProposalStatus.java` (exact enum values).
3. `OpportunityProposalService.java` (ownership, permission, duplicate, and workflow rules).
4. `WebsiteApiKeyFilter.java` (exact API-key header).
5. Global exception handler and real Postman responses.
