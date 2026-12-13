# JWT EUWEB — Subscription Management API

**Technical Documentation | Version 1.0 | 9 December 2026**

## 1. Overview

The Subscription Management module manages commercial plans and subscriptions for two account types:

1. **Website Owner Subscription** — subscription associated with an individual website.
2. **Website Developer Subscription** — subscription associated with a developer account.

The Platform Owner manages subscription plans, assigns subscriptions, updates subscription status, changes plans and monitors usage.

### Main objectives

- Support multiple subscription plans.
- Support separate Website Owner and Developer subscriptions.
- Allow Platform Owner to create and manage plans.
- Support plan versioning.
- Track website API usage and service executions.
- Calculate usage-based charges.
- Support subscription upgrades and downgrades.
- Preserve subscription history.
- Prepare the system for future payment gateway integration.

## 2. Account and Subscription Architecture

| Account | Subscription belongs to | Billing model |
|---|---|---|
| Platform Owner | Platform | Global administration |
| Website Owner | Individual Website | Base price + API/service usage |
| Website Developer | Developer account | Fixed recurring subscription |

### Important ownership rules

- One Website Owner can own multiple websites.
- Each website has its own subscription.
- A developer can manage multiple websites.
- A developer subscription does not replace a website subscription.
- A client website's API usage belongs to that website's subscription.
- A developer's subscription controls developer-level platform features and limits.
- Ownership transfer does not automatically transfer subscription history or developer access.

## 3. Package Structure

```text
com.platform.ecom
│
├── subscription
│   ├── controller
│   │   └── PlatformSubscriptionController.java
│   │
│   ├── dto
│   │   ├── CreateSubscriptionPlanRequest.java
│   │   ├── UpdateSubscriptionPlanRequest.java
│   │   ├── PlanFeatureRequest.java
│   │   ├── PlanFeatureResponse.java
│   │   ├── SubscriptionPlanResponse.java
│   │   ├── CreateWebsiteSubscriptionRequest.java
│   │   ├── CreateDeveloperSubscriptionRequest.java
│   │   ├── UpdateSubscriptionRequest.java
│   │   ├── ChangeSubscriptionPlanRequest.java
│   │   └── SubscriptionResponse.java
│   │
│   ├── entity
│   │   ├── SubscriptionPlan.java
│   │   ├── SubscriptionPlanFeature.java
│   │   ├── WebsiteSubscription.java
│   │   ├── DeveloperSubscription.java
│   │   ├── WebsiteUsageRecord.java
│   │   ├── PlanType.java
│   │   ├── BillingInterval.java
│   │   ├── SubscriptionStatus.java
│   │   └── UsageMetricType.java
│   │
│   ├── repository
│   │   ├── SubscriptionPlanRepository.java
│   │   ├── WebsiteSubscriptionRepository.java
│   │   ├── DeveloperSubscriptionRepository.java
│   │   └── WebsiteUsageRecordRepository.java
│   │
│   └── service
│       ├── SubscriptionPlanService.java
│       ├── WebsiteSubscriptionService.java
│       ├── DeveloperSubscriptionService.java
│       └── WebsiteUsageService.java
│
├── website_owner
│   └── controller
│       └── WebsiteOwnerSubscriptionController.java
│
└── website_developer
    └── controller
        └── DeveloperSubscriptionController.java
```

## 4. Enums

### PlanType

```java
public enum PlanType {
    WEBSITE_OWNER,
    WEBSITE_DEVELOPER
}
```

### BillingInterval

```java
public enum BillingInterval {
    MONTHLY,
    QUARTERLY,
    YEARLY,
    LIFETIME
}
```

### SubscriptionStatus

```java
public enum SubscriptionStatus {
    PENDING,
    ACTIVE,
    EXPIRED,
    CANCELLED,
    SUSPENDED,
    TRIAL
}
```

### UsageMetricType

```java
public enum UsageMetricType {
    API_CALL,
    SERVICE_EXECUTION
}
```

## 5. Entity Responsibilities

### 5.1 SubscriptionPlan

Stores reusable subscription plan definitions.

Important fields:

| Field | Description |
|---|---|
| id | Primary key |
| planName | Plan display name |
| planCode | Unique logical plan identifier |
| version | Version of the plan |
| planType | Website Owner or Developer |
| description | Plan description |
| basePrice | Subscription price |
| currency | INR, EUR, USD, etc. |
| billingInterval | Monthly, quarterly, yearly |
| active | Whether new subscriptions can use the plan |
| features | Plan feature collection |
| createdAt | Creation timestamp |
| updatedAt | Update timestamp |

Unique constraint:

```text
UNIQUE(plan_code, version)
```

A plan update should create a new version instead of changing the terms of an existing version.

### 5.2 SubscriptionPlanFeature

Stores the features and limits included in a plan.

| Field | Description |
|---|---|
| id | Primary key |
| plan | Parent subscription plan |
| featureCode | Feature identifier |
| resourceCode | Specific API/service or wildcard |
| includedQuantity | Included usage |
| unit | CALLS, EXECUTIONS, WEBSITES, MB |
| overageAllowed | Whether extra usage is permitted |
| overageUnitSize | Quantity per additional billing unit |
| overageUnitPrice | Price per additional unit |
| enabled | Feature enabled/disabled |

Examples:

```text
API_CALLS
SERVICE_EXECUTIONS
MAX_WEBSITES
MAX_ACTIVE_PROJECTS
STORAGE_MB
```

Example resource identifiers:

```text
*
POST:/api/v1/leads/qualify
GET:/api/v1/products/{id}
SERVICE:AI_CHAT
SERVICE:PDF_EXPORT
SERVICE:EMAIL_SEND
```

### 5.3 WebsiteSubscription

Represents a subscription for one website.

Important fields:

```text
id
website
plan
status
basePriceAtStart
currencyAtStart
billingIntervalAtStart
startDate
endDate
nextBillingDate
autoRenew
createdAt
updatedAt
```

Relationship:

```text
Website 1 ---- N WebsiteSubscription
```

Multiple subscription records preserve historical subscriptions.

### 5.4 DeveloperSubscription

Represents a subscription for a developer account.

Important fields:

```text
id
developer
plan
status
basePriceAtStart
currencyAtStart
billingIntervalAtStart
startDate
endDate
nextBillingDate
autoRenew
createdAt
updatedAt
```

Relationship:

```text
WebsiteDeveloper 1 ---- N DeveloperSubscription
```

### 5.5 WebsiteUsageRecord

Stores daily aggregated usage.

Important fields:

```text
id
websiteSubscription
metricType
resourceCode
usageDate
quantity
createdAt
updatedAt
```

Unique database key:

```text
UNIQUE(
    subscription_id,
    usage_date,
    metric_type,
    resource_code
)
```

Daily aggregation avoids storing a database row for every individual API request.

## 6. API Endpoints

All Platform Owner endpoints must require platform-level authorization.

### 6.1 Subscription Plan APIs

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/platform/subscription-plans | Create plan |
| GET | /api/v1/platform/subscription-plans | List plans |
| GET | /api/v1/platform/subscription-plans/{planId} | Get plan |
| PUT | /api/v1/platform/subscription-plans/{planId} | Create new plan version |
| PATCH | /api/v1/platform/subscription-plans/{planId}/status?active=true | Activate/deactivate |

### 6.2 Website Subscription APIs — Platform

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/platform/website-subscriptions | Assign plan |
| GET | /api/v1/platform/website-subscriptions/{subscriptionId} | Get subscription |
| PATCH | /api/v1/platform/website-subscriptions/{subscriptionId} | Update subscription |
| GET | /api/v1/platform/website-subscriptions/website/{websiteId} | Get website history |
| POST | /api/v1/platform/website-subscriptions/{subscriptionId}/change-plan | Change plan |

### 6.3 Developer Subscription APIs — Platform

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/platform/developer-subscriptions | Assign plan |
| GET | /api/v1/platform/developer-subscriptions/{subscriptionId} | Get subscription |
| PATCH | /api/v1/platform/developer-subscriptions/{subscriptionId} | Update subscription |
| GET | /api/v1/platform/developer-subscriptions/developer/{developerId} | Get developer history |
| POST | /api/v1/platform/developer-subscriptions/{subscriptionId}/change-plan | Change plan |

### 6.4 Website Owner APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/v1/website-owner/subscriptions/my | View subscriptions for owned websites |

### 6.5 Developer APIs

| Method | Endpoint | Purpose |
|---|---|---|
| GET | /api/v1/developer/subscriptions/my | View own developer subscription |

Tenant endpoints must derive the account identity from authentication and return only records belonging to that account.

## 7. Request DTO Documentation

### 7.1 CreateSubscriptionPlanRequest

Endpoint:

```http
POST /api/v1/platform/subscription-plans
```

Example — Website Owner plan:

```json
{
  "planName": "Website Growth",
  "planCode": "WEBSITE_GROWTH",
  "planType": "WEBSITE_OWNER",
  "description": "Usage-based website subscription",
  "basePrice": 499.00,
  "currency": "INR",
  "billingInterval": "MONTHLY",
  "features": [
    {
      "featureCode": "API_CALLS",
      "resourceCode": "*",
      "includedQuantity": 10000,
      "unit": "CALLS",
      "overageAllowed": true,
      "overageUnitSize": 1000,
      "overageUnitPrice": 10.00
    },
    {
      "featureCode": "SERVICE_EXECUTIONS",
      "resourceCode": "*",
      "includedQuantity": 500,
      "unit": "EXECUTIONS",
      "overageAllowed": true,
      "overageUnitSize": 100,
      "overageUnitPrice": 15.00
    }
  ]
}
```

Example — Developer plan:

```json
{
  "planName": "Developer Pro",
  "planCode": "DEVELOPER_PRO",
  "planType": "WEBSITE_DEVELOPER",
  "description": "Professional developer subscription",
  "basePrice": 999.00,
  "currency": "INR",
  "billingInterval": "MONTHLY",
  "features": [
    {
      "featureCode": "MAX_WEBSITES",
      "resourceCode": "*",
      "includedQuantity": 10,
      "unit": "WEBSITES",
      "overageAllowed": false,
      "overageUnitSize": 1,
      "overageUnitPrice": 0
    }
  ]
}
```

Validation:

- Plan name and plan code are required.
- Plan type is required.
- Base price cannot be negative.
- Currency must be supported.
- Included quantity cannot be negative.
- Overage unit size must be positive when overage is enabled.
- Overage unit price cannot be negative.

### 7.2 UpdateSubscriptionPlanRequest

Endpoint:

```http
PUT /api/v1/platform/subscription-plans/{planId}
```

```json
{
  "planName": "Website Growth Plus",
  "description": "Updated website plan",
  "basePrice": 599.00,
  "currency": "INR",
  "billingInterval": "MONTHLY",
  "features": [
    {
      "featureCode": "API_CALLS",
      "resourceCode": "*",
      "includedQuantity": 20000,
      "unit": "CALLS",
      "overageAllowed": true,
      "overageUnitSize": 1000,
      "overageUnitPrice": 8.00
    }
  ]
}
```

Business rule:

The service creates a new version of the plan. Existing subscriptions continue referencing their previous plan version.

### 7.3 CreateWebsiteSubscriptionRequest

Endpoint:

```http
POST /api/v1/platform/website-subscriptions
```

```json
{
  "websiteId": 51,
  "planId": 3,
  "startDate": "2026-12-09",
  "endDate": null,
  "autoRenew": true
}
```

### 7.4 CreateDeveloperSubscriptionRequest

Endpoint:

```http
POST /api/v1/platform/developer-subscriptions
```

```json
{
  "developerId": 18,
  "planId": 7,
  "startDate": "2026-12-09",
  "endDate": null,
  "autoRenew": true
}
```

### 7.5 UpdateSubscriptionRequest

```json
{
  "status": "SUSPENDED",
  "endDate": "2027-01-09",
  "autoRenew": false
}
```

### 7.6 ChangeSubscriptionPlanRequest

```json
{
  "newPlanId": 4,
  "effectiveAt": "2027-01-01"
}
```

A plan change must preserve the old subscription record and create a new record for the new plan.

## 8. Response DTO Documentation

### 8.1 PlanFeatureResponse

```json
{
  "id": 11,
  "featureCode": "API_CALLS",
  "resourceCode": "*",
  "includedQuantity": 10000,
  "unit": "CALLS",
  "overageAllowed": true,
  "overageUnitSize": 1000,
  "overageUnitPrice": 10.00,
  "enabled": true
}
```

### 8.2 SubscriptionPlanResponse

```json
{
  "id": 3,
  "planName": "Website Growth",
  "planCode": "WEBSITE_GROWTH",
  "version": 1,
  "planType": "WEBSITE_OWNER",
  "description": "Usage-based website subscription",
  "basePrice": 499.00,
  "currency": "INR",
  "billingInterval": "MONTHLY",
  "active": true,
  "features": [
    {
      "id": 11,
      "featureCode": "API_CALLS",
      "resourceCode": "*",
      "includedQuantity": 10000,
      "unit": "CALLS",
      "overageAllowed": true,
      "overageUnitSize": 1000,
      "overageUnitPrice": 10.00,
      "enabled": true
    }
  ],
  "createdAt": "2026-12-09T10:00:00"
}
```

### 8.3 SubscriptionResponse

```json
{
  "id": 21,
  "subjectId": 51,
  "planId": 3,
  "planName": "Website Growth",
  "planType": "WEBSITE_OWNER",
  "status": "ACTIVE",
  "basePrice": 499.00,
  "currency": "INR",
  "billingInterval": "MONTHLY",
  "startDate": "2026-12-09",
  "endDate": null,
  "nextBillingDate": "2027-01-09",
  "autoRenew": true,
  "createdAt": "2026-12-09T10:15:00"
}
```

For a developer subscription, `subjectId` represents the developer ID.

## 9. Subscription Business Logic

### 9.1 Plan creation

1. Validate plan details.
2. Normalize plan code to uppercase.
3. Check plan code/version uniqueness.
4. Create version 1.
5. Create feature records.
6. Save plan and features transactionally.

### 9.2 Plan versioning

When a Platform Owner updates a plan:

```text
WEBSITE_GROWTH v1
       |
       | Update
       v
WEBSITE_GROWTH v2
```

Existing subscriptions retain v1. New subscriptions can select v2.

### 9.3 Subscription assignment

1. Find website or developer.
2. Find requested plan.
3. Verify plan type.
4. Verify plan is active.
5. Check whether an active subscription already exists.
6. Snapshot price and billing details.
7. Create subscription.
8. Return subscription response.

### 9.4 Subscription lifecycle

```text
PENDING
   |
   v
ACTIVE
   |
   +----> EXPIRED
   |
   +----> CANCELLED
   |
   +----> SUSPENDED

TRIAL
   |
   +----> ACTIVE
   |
   +----> EXPIRED
```

Only permitted state transitions should be accepted.

### 9.5 Plan changes

A plan change should:

1. Validate the new plan.
2. Verify the plan type.
3. Determine the effective date.
4. Close or schedule the old subscription.
5. Create a new subscription.
6. Preserve usage and billing history.

## 10. Website Owner Usage-Based Billing

Website Owner subscription pricing is based on:

```text
Base Plan Price
+ API Usage Charges
+ Service Execution Charges
- Discounts
+ Applicable Taxes
```

### 10.1 API usage

Every billable API request is recorded against the website subscription.

Example route:

```text
POST:/api/v1/leads/qualify
```

Do not store raw URLs containing private identifiers or query parameters as resource codes.

### 10.2 Service execution

Examples:

```text
AI_CHAT
PDF_EXPORT
EMAIL_SEND
IMAGE_PROCESSING
DOCUMENT_ANALYSIS
```

A service execution is counted when the billable service operation completes according to the platform's metering policy.

### 10.3 Usage calculation

```text
excess = max(actual_usage - included_quantity, 0)

overage_units = ceil(excess / overage_unit_size)

overage_charge = overage_units * overage_unit_price

total_charge =
    base_price
    + API_overage
    + service_overage
    - discount
```

Example:

| Item | Amount |
|---|---:|
| Monthly base price | ₹499 |
| Included API calls | 10,000 |
| Actual API calls | 12,400 |
| Excess API calls | 2,400 |
| Overage unit | 1,000 calls |
| Overage price | ₹10 |
| Overage units charged | 3 |
| API overage | ₹30 |
| Total before tax/other meters | ₹529 |

Use `BigDecimal` for all monetary calculations.

### 10.4 Limit enforcement

| Setting | Behavior |
|---|---|
| overageAllowed = false | Block additional usage after allowance |
| overageAllowed = true | Allow usage and charge overage |
| overage price = 0 | Allow additional usage without overage charge |

### 10.5 Avoid double billing

An API request may trigger a service execution. Count both only if the plan intentionally charges for both.

For example:

```text
POST /api/v1/ai/chat
    |
    +---- API_CALL
    |
    +---- SERVICE_EXECUTION: AI_CHAT
```

The pricing configuration must explicitly define whether both meters are billable.

## 11. Developer Subscription Strategy

Developer subscriptions should primarily manage developer entitlements.

Suggested features:

| Feature | Purpose |
|---|---|
| MAX_WEBSITES | Maximum websites a developer can create/manage |
| MAX_ACTIVE_PROJECTS | Maximum active projects |
| MAX_TEAM_MEMBERS | Team member allowance |
| STORAGE_MB | Storage allowance |
| PRIORITY_SUPPORT | Support entitlement |

Example:

```text
Developer Starter
- 2 websites
- 3 active projects
- 1 GB storage

Developer Pro
- 10 websites
- 20 active projects
- 10 GB storage

Developer Agency
- 50 websites
- 100 active projects
- 100 GB storage
```

These are illustrative limits, not final commercial prices or commitments.

A developer subscription must not override a client's website subscription or website permissions.

## 12. Commercial Strategy

### Website Owner Plans

| Plan | Intended customer | Strategy |
|---|---|---|
| Starter | Small website | Low base price and modest usage allowance |
| Growth | Growing business | Larger allowance and usage overage |
| Business | Established business | Higher allowance and optional premium services |
| Custom | Large business | Negotiated limits and pricing |

### Developer Plans

| Plan | Intended customer | Strategy |
|---|---|---|
| Free/Trial | New developer | Limited access and website allowance |
| Pro | Independent developer | Higher project and website limits |
| Agency | Development agency | Team and higher resource limits |
| Enterprise | Large organization | Negotiated commercial agreement |

### Pricing recommendations

- Keep the base price predictable.
- Clearly display included API calls and service executions.
- Show overage rates before activation.
- Send alerts at 70%, 85% and 100% of included usage.
- Support configurable spending caps.
- Offer annual discounts only after understanding retention and infrastructure costs.
- Never silently alter the price of an existing subscription.

## 13. Security and Reliability

- Protect platform management endpoints with Platform Owner authority.
- Verify website ownership on every tenant subscription request.
- Verify developer identity on developer subscription requests.
- Use separate account types and appropriate JWT authorities.
- Use transactions for subscription assignment and plan changes.
- Add unique constraints for plan code/version.
- Prevent unintended multiple active subscriptions.
- Use atomic usage increments to avoid lost updates.
- Add pagination to list endpoints.
- Never expose JPA entities directly as API responses.
- Preserve historical subscription and usage records.

## 14. Current Implementation Gaps

The initial subscription implementation covers plan creation, plan versioning, subscription assignment, basic updates, plan changes and subscription history.

The following still require implementation:

- Usage metering writer.
- API request instrumentation.
- Service execution instrumentation.
- Usage summary API.
- Estimated billing API.
- Invoice and invoice-line generation.
- Payment gateway integration.
- Automatic renewals.
- Scheduled expiry.
- Proration.
- Tax calculation.
- Notifications and spending alerts.
- Concurrency tests for usage metering.
- Tenant authorization tests.

## 15. Future Roadmap

### Phase 1 — Subscription Foundation

- Finalize entities and relationships.
- Complete repository and service implementations.
- Validate DTOs.
- Test plan versioning.
- Test subscription assignment.
- Complete tenant authorization.

### Phase 2 — Usage Metering

- Instrument billable API endpoints.
- Instrument service executions.
- Implement atomic daily usage aggregation.
- Add usage summaries.
- Add spending alerts.
- Add usage caps.

### Phase 3 — Billing and Payments

- Add invoices and invoice lines.
- Calculate base price and overage.
- Add discount integration.
- Add tax calculation.
- Integrate a payment gateway.
- Handle payment webhooks.
- Implement automatic renewal and retry policies.

### Phase 4 — Commercial Expansion

- Add trial subscriptions.
- Add annual subscriptions.
- Add upgrades and downgrades.
- Add proration.
- Add enterprise plans.
- Add custom feature limits.
- Add subscription analytics.

### Phase 5 — Scale and Governance

- Add billing audit logs.
- Add usage anomaly detection.
- Add service-specific pricing.
- Add multi-currency support.
- Add finance exports.
- Add revenue and churn analytics.

## 16. Postman Testing Sequence

1. Create a Website Owner plan.
2. Create a Developer plan.
3. Retrieve all plans.
4. Update a plan and verify a new version.
5. Deactivate a plan.
6. Try assigning the inactive plan.
7. Assign an active Website Owner plan to a website.
8. Assign an active Developer plan to a developer.
9. Try assigning the wrong plan type.
10. Retrieve subscription history.
11. Retrieve Website Owner subscriptions as the owner.
12. Retrieve Developer subscriptions as the developer.
13. Try accessing another account's subscription.
14. Update subscription status.
15. Change subscription plan.
16. Verify historical records remain intact.

## 17. Final Architecture Rule

**A website subscription pays for the usage of that website. A developer subscription pays for the developer's platform entitlements. Website ownership, developer membership and subscription ownership are separate concepts.**
