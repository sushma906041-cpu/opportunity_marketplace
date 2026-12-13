# JWT EUWEB — Discount and Coupon Management API

**Technical Documentation | Version 1.0 | 9 December 2026**

## 1. Overview

The Discount Management module allows the Platform Owner to create and manage promotional codes for Website Owner and Developer subscriptions.

Website Owners and Developers can redeem eligible discount codes against their own subscriptions.

### Main objectives

- Create manual or automatically generated coupon codes.
- Support percentage discounts.
- Support fixed-amount discounts.
- Support Website Owner-specific coupons.
- Support Developer-specific coupons.
- Support coupons applicable to both subscription types.
- Configure coupon validity periods.
- Configure global usage limits.
- Configure per-account usage limits.
- Track every successful redemption.
- Prevent duplicate redemption using idempotency keys.
- Prepare for future promotional campaigns and referral systems.

## 2. Role and Access Architecture

| Role | Permissions |
|---|---|
| Platform Owner | Create, update, list, activate/deactivate coupons and view usage |
| Website Owner | Apply coupon to their own website subscription |
| Website Developer | Apply coupon to their own developer subscription |

### Security rules

- Platform coupon-management endpoints require Platform Owner authority.
- Website Owners can only redeem against their own websites.
- Developers can only redeem against their own developer subscriptions.
- The client must not supply an account ID as proof of ownership.
- The service must derive the account from the authenticated principal and subscription relationship.
- Discount codes do not grant permissions or website access.

## 3. Package Structure

```text
com.platform.ecom
│
├── discount
│   ├── controller
│   │   └── PlatformDiscountController.java
│   │
│   ├── dto
│   │   ├── CreateDiscountCodeRequest.java
│   │   ├── UpdateDiscountCodeRequest.java
│   │   ├── DiscountCodeResponse.java
│   │   ├── ApplyDiscountRequest.java
│   │   └── DiscountApplicationResponse.java
│   │
│   ├── entity
│   │   ├── DiscountCode.java
│   │   ├── DiscountCodeUsage.java
│   │   ├── DiscountType.java
│   │   └── DiscountUsageStatus.java
│   │
│   ├── repository
│   │   ├── DiscountCodeRepository.java
│   │   └── DiscountCodeUsageRepository.java
│   │
│   └── service
│       └── DiscountService.java
│
├── website_owner
│   └── controller
│       └── WebsiteOwnerDiscountController.java
│
└── website_developer
    └── controller
        └── DeveloperDiscountController.java
```

## 4. Enums

### DiscountType

```java
public enum DiscountType {
    PERCENTAGE,
    FIXED_AMOUNT
}
```

### DiscountUsageStatus

```java
public enum DiscountUsageStatus {
    APPLIED,
    REVERSED
}
```

## 5. Entity Responsibilities

### 5.1 DiscountCode

Stores coupon configuration.

| Field | Description |
|---|---|
| id | Primary key |
| code | Unique coupon code |
| description | Coupon description |
| discountType | Percentage or fixed amount |
| discountValue | Discount value |
| applicablePlanType | Website Owner, Developer or null for both |
| validFrom | Coupon start date/time |
| validUntil | Coupon expiration date/time |
| maxUsage | Maximum total redemptions |
| maxUsagePerAccount | Maximum redemptions per account |
| active | Active/inactive status |
| createdAt | Creation timestamp |
| updatedAt | Update timestamp |

Unique constraint:

```text
UNIQUE(code)
```

Coupon codes should be normalized to uppercase.

### 5.2 DiscountCodeUsage

Stores every coupon redemption.

Important fields:

```text
id
discountCode
websiteSubscription
developerSubscription
accountType
accountId
originalAmount
discountAmount
finalAmount
status
idempotencyKey
usedAt
```

Exactly one subscription relationship must be populated:

- `websiteSubscription`, or
- `developerSubscription`.

Database constraint:

```sql
ALTER TABLE discount_code_usages
ADD CONSTRAINT chk_discount_usage_subscription
CHECK (
    (
        website_subscription_id IS NOT NULL
        AND developer_subscription_id IS NULL
    )
    OR
    (
        website_subscription_id IS NULL
        AND developer_subscription_id IS NOT NULL
    )
);
```

Recommended indexes and constraints:

```text
UNIQUE(discount_codes.code)
UNIQUE(discount_code_usages.idempotency_key)

INDEX(discount_code_id, status)

INDEX(
    discount_code_id,
    account_type,
    account_id,
    status
)
```

## 6. API Endpoint Documentation

### 6.1 Platform Discount APIs

All routes require Platform Owner authorization.

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/platform/discount-codes | Create coupon |
| GET | /api/v1/platform/discount-codes | List coupons |
| GET | /api/v1/platform/discount-codes/{id} | Get coupon |
| PUT | /api/v1/platform/discount-codes/{id} | Update coupon |
| PATCH | /api/v1/platform/discount-codes/{id}/status?active=true | Activate/deactivate |
| GET | /api/v1/platform/discount-codes/{id}/usage | View coupon usage |

The usage endpoint should be implemented with a paginated usage DTO.

### 6.2 Website Owner Discount API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/website-owner/discounts/apply | Apply coupon to owned website subscription |

### 6.3 Developer Discount API

| Method | Endpoint | Purpose |
|---|---|---|
| POST | /api/v1/developer/discounts/apply | Apply coupon to own developer subscription |

## 7. Request DTO Documentation

### 7.1 CreateDiscountCodeRequest

Endpoint:

```http
POST /api/v1/platform/discount-codes
```

Example — percentage coupon:

```json
{
  "code": "WELCOME20",
  "description": "20 percent introductory discount",
  "discountType": "PERCENTAGE",
  "discountValue": 20,
  "applicablePlanType": "WEBSITE_OWNER",
  "validFrom": "2026-12-09T00:00:00",
  "validUntil": "2027-01-31T23:59:59",
  "maxUsage": 100,
  "maxUsagePerAccount": 1
}
```

Example — fixed amount coupon:

```json
{
  "code": "DEV200",
  "description": "Developer launch offer",
  "discountType": "FIXED_AMOUNT",
  "discountValue": 200,
  "applicablePlanType": "WEBSITE_DEVELOPER",
  "validFrom": "2026-12-09T00:00:00",
  "validUntil": "2027-01-31T23:59:59",
  "maxUsage": 50,
  "maxUsagePerAccount": 1
}
```

Example — automatic code generation:

```json
{
  "description": "Platform launch offer",
  "discountType": "PERCENTAGE",
  "discountValue": 15,
  "applicablePlanType": null,
  "validFrom": "2026-12-09T00:00:00",
  "validUntil": "2027-01-31T23:59:59",
  "maxUsage": 200,
  "maxUsagePerAccount": 1
}
```

When `code` is omitted, the service generates a unique code using a cryptographically secure random generator.

Validation:

- Discount type is required.
- Discount value must be greater than zero.
- Percentage discount cannot exceed 100.
- Validity end must be later than validity start.
- Maximum usage values must be positive when supplied.
- Coupon code must be unique, ignoring case.
- Coupon code should be normalized to uppercase.

### 7.2 UpdateDiscountCodeRequest

Endpoint:

```http
PUT /api/v1/platform/discount-codes/{id}
```

```json
{
  "description": "Updated introductory offer",
  "discountValue": 15,
  "validFrom": "2026-12-09T00:00:00",
  "validUntil": "2027-02-28T23:59:59",
  "maxUsage": 150,
  "maxUsagePerAccount": 1
}
```

The current service updates:

- Description.
- Discount value.
- Validity dates.
- Global usage limit.
- Per-account usage limit.

For financial auditability, avoid changing coupon terms after redemptions have occurred. Consider versioning coupon rules in a future iteration.

### 7.3 ApplyDiscountRequest

Website Owner:

```http
POST /api/v1/website-owner/discounts/apply
```

```json
{
  "code": "WELCOME20",
  "websiteSubscriptionId": 12,
  "developerSubscriptionId": null,
  "idempotencyKey": "website-sub-12-welcome20-001"
}
```

Developer:

```http
POST /api/v1/developer/discounts/apply
```

```json
{
  "code": "DEV200",
  "websiteSubscriptionId": null,
  "developerSubscriptionId": 24,
  "idempotencyKey": "developer-sub-24-dev200-001"
}
```

Exactly one subscription ID must be provided.

The service derives account type and account ID from the authenticated account and subscription relationship.

The idempotency key must be reused when retrying the same logical redemption request.

## 8. Response DTO Documentation

### 8.1 DiscountCodeResponse

```json
{
  "id": 8,
  "code": "WELCOME20",
  "description": "20 percent introductory discount",
  "discountType": "PERCENTAGE",
  "discountValue": 20,
  "applicablePlanType": "WEBSITE_OWNER",
  "validFrom": "2026-12-09T00:00:00",
  "validUntil": "2027-01-31T23:59:59",
  "maxUsage": 100,
  "maxUsagePerAccount": 1,
  "active": true,
  "createdAt": "2026-12-09T11:00:00"
}
```

### 8.2 DiscountApplicationResponse

Recommended Java DTO:

```java
public record DiscountApplicationResponse(
    Long usageId,
    Long discountCodeId,
    String code,
    String accountType,
    Long accountId,
    Long subscriptionId,
    BigDecimal originalAmount,
    BigDecimal discountAmount,
    BigDecimal finalAmount,
    String currency,
    DiscountUsageStatus status,
    LocalDateTime usedAt
) {}
```

Example:

```json
{
  "usageId": 91,
  "discountCodeId": 8,
  "code": "WELCOME20",
  "accountType": "WEBSITE_OWNER",
  "accountId": 5,
  "subscriptionId": 12,
  "originalAmount": 499.00,
  "discountAmount": 99.80,
  "finalAmount": 399.20,
  "currency": "INR",
  "status": "APPLIED",
  "usedAt": "2026-12-09T11:30:00"
}
```

Return a DTO rather than a JPA entity to prevent accidental exposure of internal relationships.

### 8.3 Recommended Error Response

```json
{
  "timestamp": "2026-12-09T11:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Discount code has expired.",
  "path": "/api/v1/website-owner/discounts/apply"
}
```

Expected errors:

| Status | Situation |
|---|---|
| 400 | Invalid code, expired coupon, usage limit reached |
| 401 | Missing/invalid authentication |
| 403 | Subscription belongs to another account |
| 404 | Coupon or subscription not found |
| 409 | Duplicate code or idempotency conflict |
| 500 | Unexpected internal error |

The actual HTTP mapping should be implemented in the application's exception handler.

## 9. Discount Calculation Business Logic

### 9.1 Percentage discount

Formula:

```text
discount_amount =
    original_amount * discount_percentage / 100

final_amount =
    original_amount - discount_amount
```

Example:

| Item | Amount |
|---|---:|
| Original price | ₹499 |
| Discount | 20% |
| Discount amount | ₹99.80 |
| Final price | ₹399.20 |

### 9.2 Fixed amount discount

Formula:

```text
discount_amount =
    min(fixed_discount_value, original_amount)

final_amount =
    original_amount - discount_amount
```

Example:

| Item | Amount |
|---|---:|
| Original price | ₹499 |
| Fixed discount | ₹200 |
| Final price | ₹299 |

Use `BigDecimal` for all monetary calculations.

A fixed discount must be interpreted in the subscription currency. Do not apply an INR coupon to a EUR subscription without a defined currency-conversion policy.

## 10. Coupon Redemption Business Logic

The redemption service must perform the following sequence:

### Step 1 — Validate request

- Check that exactly one subscription ID is provided.
- Check that the idempotency key is present.
- Validate the coupon code format.

### Step 2 — Resolve subscription

- Find the website subscription or developer subscription.
- Verify that it exists.
- Verify the authenticated account owns it.

### Step 3 — Idempotency

Search for an existing usage record with the supplied idempotency key.

If the same operation has already succeeded, return the existing result rather than creating another redemption.

A key must not be reusable for a different coupon or subscription.

### Step 4 — Validate coupon

Check:

```text
coupon.active == true

validFrom <= currentTime <= validUntil

applicablePlanType == subscription.plan.planType
```

A null applicable plan type means the coupon is valid for both subscription types.

### Step 5 — Check usage limits

Global usage:

```text
totalUses < maxUsage
```

Per-account usage:

```text
accountUses < maxUsagePerAccount
```

Null limits mean no configured limit.

### Step 6 — Calculate discount

Calculate the discount based on percentage or fixed amount.

### Step 7 — Store redemption

Save:

- Coupon ID.
- Subscription ID.
- Account type and ID.
- Original amount.
- Discount amount.
- Final amount.
- Redemption status.
- Idempotency key.
- Redemption timestamp.

### Step 8 — Return response

Return `DiscountApplicationResponse`.

## 11. Concurrency and Idempotency

The initial implementation checks usage counts and then inserts a usage record. Under concurrent requests, two redemptions could both observe an available slot.

Before production:

- Lock the coupon row using `PESSIMISTIC_WRITE`, or implement an atomic database counter.
- Perform the usage check and redemption insert within one transaction.
- Add a unique constraint on `idempotency_key`.
- Handle unique-key conflicts by returning the existing matching redemption.
- Reject reuse of the same key for a different operation.
- Define whether a reversed redemption releases a coupon usage slot.

A transaction alone does not guarantee that concurrent requests cannot exceed a coupon's usage limit.

## 12. Coupon Business Strategy

### 12.1 Coupon categories

| Coupon type | Purpose | Example |
|---|---|---|
| Launch coupon | Initial platform promotion | LAUNCH20 |
| Welcome coupon | New customer acquisition | WELCOME20 |
| Developer coupon | Developer acquisition | DEV200 |
| Annual coupon | Encourage yearly subscriptions | ANNUAL15 |
| Partner coupon | Partner referrals | PARTNER10 |
| Retention coupon | Retain customers | RETAIN25 |

These are illustrative campaign names. Advanced campaign targeting needs additional eligibility rules.

### 12.2 Recommended initial policy

- Offer a first-cycle discount for new customers.
- Limit introductory coupons to one use per account.
- Configure a maximum campaign redemption count.
- Give every coupon a clear expiration date.
- Restrict coupons to appropriate subscription types.
- Avoid coupon stacking initially.
- Record the financial effect of every redemption.
- Do not silently change terms after coupon redemption.

### 12.3 Avoid excessive discounting

Prefer:

- Limited first-cycle offers.
- Free trials.
- Additional included API usage.
- Temporary campaigns.
- Partner promotions.

Avoid unlimited permanent discounts unless the commercial model supports them.

## 13. Current Implementation Gaps

The initial implementation supports:

- Manual coupon creation.
- Automatic code generation.
- Percentage discounts.
- Fixed amount discounts.
- Plan-type eligibility.
- Validity checks.
- Global usage limits.
- Per-account usage limits.
- Website Owner ownership checks.
- Developer ownership checks.
- Usage record creation.
- Idempotency lookup.

Still required before production:

- Dedicated `DiscountApplicationResponse` mapping.
- Paginated coupon usage endpoint.
- Database locking for redemption limits.
- Unique idempotency constraint and conflict handling.
- Request DTO validation.
- Validity date validation.
- Currency-aware fixed discounts.
- Coupon preview/validation endpoint.
- Reversal and refund handling.
- Discount stacking policy.
- Recurring discount duration policy.
- Concurrent redemption tests.

## 14. Future Roadmap

### Phase 1 — Coupon Foundation

- Complete entity mappings.
- Add DTO validation.
- Add unique constraints.
- Implement coupon creation and code generation.
- Test validity dates.
- Test plan-type restrictions.
- Test tenant ownership checks.

### Phase 2 — Safe Redemption

- Implement coupon locking.
- Implement idempotency conflict handling.
- Return dedicated response DTOs.
- Add usage-history endpoint.
- Add reversal and audit workflow.

### Phase 3 — Pricing Integration

- Decide whether coupons apply to base price, overage or both.
- Add discount durations:
    - ONCE
    - REPEATING
    - FOREVER
- Add invoice-level discount allocation.
- Add currency-aware fixed discounts.
- Integrate tax calculation.

### Phase 4 — Campaign Management

- Add campaign grouping.
- Add selected-plan eligibility.
- Add new-customer-only conditions.
- Add partner referral attribution.
- Add campaign analytics.
- Track discount cost and customer conversion.

### Phase 5 — Commercial Optimization

- Add targeted retention offers.
- Add campaign experiments.
- Add coupon abuse detection.
- Add campaign budgets.
- Add automatic campaign stop conditions.
- Add financial reporting and reconciliation.

## 15. Postman Testing Sequence

1. Create percentage coupon.
2. Create fixed-amount coupon.
3. Create coupon without a code and verify automatic generation.
4. Attempt duplicate code creation using different casing.
5. Deactivate coupon.
6. Try redeeming an inactive coupon.
7. Try redeeming before the validity start.
8. Try redeeming after expiration.
9. Apply Website Owner-only coupon to a Developer subscription.
10. Apply Developer-only coupon to a Website subscription.
11. Redeem against an owned website subscription.
12. Attempt redemption against another owner's website.
13. Redeem against the authenticated developer's subscription.
14. Attempt redemption against another developer's subscription.
15. Exceed per-account usage limit.
16. Exceed global usage limit.
17. Retry with the same idempotency key.
18. Send concurrent requests for the final available coupon slot.
19. Verify every successful redemption has a usage record.

## 16. Final Architecture Rule

**A discount code is a commercial promotion. It does not grant account access, website ownership, developer membership, API permissions or plan entitlements. It only changes the eligible subscription or invoice amount according to the recorded coupon rules.**
