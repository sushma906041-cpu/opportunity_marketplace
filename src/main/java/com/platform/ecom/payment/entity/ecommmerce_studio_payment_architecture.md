# Payment Module — eCommmerce-studio

## Purpose

Create a flexible, store-specific payment system for the eCommmerce-studio multi-tenant platform. The initial version supports configuration and COD policy recording, while the architecture leaves room for different online payment gateways per store.

> This is a design/implementation draft. The classes and controller contracts must be compiled and tested in the project. Online gateway initiation must not be enabled until gateway verification and webhook processing are implemented.

## Goals

- Each store configures payment options independently.
- Support COD enabled/disabled.
- Support online payment enabled/disabled.
- Allow COD with optional advance payment:
  - shipping charge paid in advance
  - percentage advance
  - fixed advance
- Record multiple payment transactions/collections per order.
- Later connect different gateways per store without changing checkout/order business logic.
- Never trust frontend payment amounts or payment-success claims.

## Architecture

```mermaid
flowchart TD
    A[Customer Checkout] --> B[Checkout Service]
    B --> C[Store Payment Configuration]
    C --> D{Available payment methods}
    D -->|COD| E[COD Payment Flow]
    D -->|ONLINE| F[Online Payment Flow]
    E --> G[Payment Records]
    F --> H[Payment Provider Interface]
    H --> I[Gateway Adapter]
    G --> J[Order]
    I --> J
    K[Store Admin] --> L[Payment Configuration]
    L --> C
```

Responsibilities:
1. **Payment configuration:** Store-specific available payment methods and COD advance policy.
2. **Payment records:** Transactions, collections, amounts, statuses, references and purpose.
3. **Payment processing:** COD/manual collections initially; online payments later.
4. **Provider abstraction:** Gateway adapters later (e.g. Razorpay, Stripe, PayPal or another provider).

## Packages

```text
payment/
├── entity/
│   ├── StorePaymentConfig.java
│   ├── Payment.java
│   ├── PaymentMethodType.java
│   ├── PaymentStatus.java
│   ├── PaymentPurpose.java
│   └── PaymentProviderType.java
├── dto/
│   ├── StorePaymentConfigRequestDto.java
│   ├── StorePaymentConfigResponseDto.java
│   ├── PublicPaymentOptionsDto.java
│   ├── PaymentInitiateRequestDto.java
│   ├── PaymentResponseDto.java
│   ├── CODPaymentInfoDto.java
│   └── PaymentCollectionRequestDto.java
├── controller/
│   ├── PublicPaymentController.java
│   └── StoreAdminPaymentController.java
├── repository/
├── service/
└── provider/
    ├── PaymentProvider.java
    └── adapters/ (future)
```

## Entities and enums

### PaymentMethodType

```java
public enum PaymentMethodType {
    COD,
    ONLINE
}
```

### PaymentStatus

```java
public enum PaymentStatus {
    PENDING,
    INITIATED,
    PAID,
    FAILED,
    CANCELLED,
    REFUNDED,
    PARTIALLY_REFUNDED
}
```

### PaymentPurpose

```java
public enum PaymentPurpose {
    ORDER_PAYMENT,
    ADVANCE_PAYMENT,
    DELIVERY_PAYMENT,
    COD_COLLECTION,
    REFUND
}
```

### PaymentProviderType

```java
public enum PaymentProviderType {
    MANUAL,
    RAZORPAY,
    STRIPE,
    PAYPAL,
    OTHER
}
```

### StorePaymentConfig

Fields:
- `id`
- `store` (one-to-one)
- `codEnabled`
- `onlineEnabled`
- `codDeliveryFeeAdvanceRequired`
- `codShippingChargeAdvanceRequired`
- `codAdvancePercentageEnabled`
- `codAdvancePercentage`
- `codFixedAdvanceEnabled`
- `codFixedAdvanceAmount`
- `onlineProvider`
- `active`
- `createdAt`
- `updatedAt`

Policy validations:
- COD must be enabled before COD checkout is accepted.
- Online must be enabled before online checkout is accepted.
- Percentage advance is between 1 and 100 when enabled.
- Fixed advance must not be negative.
- Fixed and percentage advance cannot both be active in the initial version.
- Shipping advance and fixed/percentage advance must not be double-counted.
- Only a store-scoped authenticated Store Admin can update the configuration.
- Gateway credentials, when added, must be securely stored and never exposed in public config DTOs.

### Payment

Fields:
- `id`
- `order`
- `store`
- `method`
- `purpose`
- `status`
- `provider`
- `amount`
- `providerTransactionId`
- `providerOrderId`
- `paymentReference`
- `notes`
- `createdAt`
- `updatedAt`
- `paidAt`

An order can have multiple payment records. Example: ₹2,000 order with ₹200 advance paid, ₹100 shipping advance paid, and ₹1,700 COD collection due. Each payment/collection is recorded separately as appropriate.

## DTO contract

### StorePaymentConfigRequestDto

```java
public record StorePaymentConfigRequestDto(
    boolean codEnabled,
    boolean onlineEnabled,
    boolean codDeliveryFeeAdvanceRequired,
    boolean codShippingChargeAdvanceRequired,
    boolean codAdvancePercentageEnabled,
    @Min(0) @Max(100) Integer codAdvancePercentage,
    boolean codFixedAdvanceEnabled,
    @DecimalMin("0.00") BigDecimal codFixedAdvanceAmount,
    PaymentProviderType onlineProvider
) {}
```

### StorePaymentConfigResponseDto

```java
public record StorePaymentConfigResponseDto(
    Long storeId,
    boolean codEnabled,
    boolean onlineEnabled,
    boolean codDeliveryFeeAdvanceRequired,
    boolean codShippingChargeAdvanceRequired,
    boolean codAdvancePercentageEnabled,
    Integer codAdvancePercentage,
    boolean codFixedAdvanceEnabled,
    BigDecimal codFixedAdvanceAmount,
    PaymentProviderType onlineProvider,
    boolean active
) {}
```

### PublicPaymentOptionsDto

```java
public record PublicPaymentOptionsDto(
    boolean codAvailable,
    boolean onlineAvailable,
    boolean codDeliveryFeeAdvanceRequired,
    boolean codShippingChargeAdvanceRequired,
    boolean codAdvancePercentageEnabled,
    Integer codAdvancePercentage,
    boolean codFixedAdvanceEnabled,
    BigDecimal codFixedAdvanceAmount
) {}
```

Public DTOs must not contain secret gateway credentials or internal provider configuration.

### PaymentInitiateRequestDto

```java
public record PaymentInitiateRequestDto(
    @NotNull Long orderId
) {}
```

Do not accept an arbitrary amount from the customer. The backend derives amount and purpose from the order.

### PaymentResponseDto

```java
public record PaymentResponseDto(
    Long id,
    Long orderId,
    String orderNumber,
    PaymentMethodType method,
    PaymentPurpose purpose,
    PaymentStatus status,
    PaymentProviderType provider,
    BigDecimal amount,
    String paymentReference,
    LocalDateTime paidAt,
    LocalDateTime createdAt
) {}
```

### CODPaymentInfoDto

```java
public record CODPaymentInfoDto(
    BigDecimal orderTotal,
    BigDecimal advanceAmount,
    BigDecimal amountDueOnDelivery,
    BigDecimal shippingCharge,
    boolean advanceRequired
) {}
```

### PaymentCollectionRequestDto

```java
public record PaymentCollectionRequestDto(
    @NotNull @DecimalMin("0.01") BigDecimal amountCollected,
    @Size(max = 250) String note
) {}
```

## Controllers

### PublicPaymentController

Base URL: `/api/public/stores/{storeSlug}/payments`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/options` | Get public payment choices/policy |
| POST | `/initiate` | Planned online payment initiation; keep disabled until gateway verification and webhooks are ready |

The public options endpoint may be unauthenticated. Payment initiation must require customer authentication and ownership checks.

### StoreAdminPaymentController

Base URL: `/api/store-admin/payments`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/config` | Get current store payment configuration |
| PUT | `/config` | Update current store configuration |

Requires `ROLE_STORE_ADMIN`. The store must be resolved from authenticated identity; do not trust a store ID provided by the frontend.

### COD collection

For compatibility with the current Order frontend, initially retain:

`PATCH /api/store-admin/orders/{orderId}/payment/collect-cod`

Delegate implementation to the payment service. A future separate payment endpoint may be:

`POST /api/store-admin/payments/orders/{orderId}/collect`

## Checkout request update

The checkout request should eventually include the customer's selected method:

```json
{
  "addressId": 15,
  "paymentMethod": "COD",
  "deliveryInstructions": "Call before delivery"
}
```

Use `PaymentMethodType` consistently. Do not duplicate a second payment-method enum in the order module.

## COD advance policy and calculation precedence

Initial policy (mutually exclusive modes):
1. If COD requires shipping charge advance, advance is the shipping charge.
2. Otherwise if percentage advance is enabled, advance = order total × percentage.
3. Otherwise if fixed advance is enabled, advance = configured fixed amount, capped at the order total.
4. Otherwise, advance = zero.

Due on delivery = order total − verified advance paid.

The first version should not automatically combine policies. Define rounding rules for currency and validate the advance cannot exceed the order total. When shipping is included in an order total and collected as an advance, it must not be charged again on delivery.

### Example: shipping charge advance

| Item | Amount |
|---|---:|
| Products | ₹2,000 |
| Shipping | ₹100 |
| Order total | ₹2,100 |
| Shipping advance | ₹100 |
| Due at delivery | ₹2,000 |

### Example: 20% advance

| Item | Amount |
|---|---:|
| Order total | ₹2,100 |
| Advance (20%) | ₹420 |
| Due at delivery | ₹1,680 |

### Example: fixed advance

| Item | Amount |
|---|---:|
| Order total | ₹2,100 |
| Fixed advance | ₹200 |
| Due at delivery | ₹1,900 |

## Checkout flow

1. Resolve store by slug.
2. Resolve authenticated customer.
3. Load that customer's cart for that store.
4. Validate products, store ownership, product active status and inventory.
5. Calculate prices, discounts, shipping and tax on the backend.
6. Load store payment configuration.
7. Validate selected method against enabled methods.
8. Calculate advance policy and remaining due.
9. Create order and immutable order item/address snapshots.
10. Create payment record(s) for required/expected collection.
11. Reserve or deduct inventory according to the platform inventory policy.
12. Return order and payment breakdown.
13. For online advance/full payment, await provider-side verification before marking paid.
14. Clear or reconcile cart only after order creation succeeds.

## Future online gateway integration

Introduce a provider interface so the Checkout/Payment service does not depend on a specific gateway.

Illustrative future contract:

```java
public interface PaymentProvider {
    PaymentProviderType providerType();

    ProviderPaymentResult initiate(
        PaymentInitiationContext context
    );

    ProviderVerificationResult verify(
        ProviderVerificationContext context
    );
}
```

This is illustrative and needs to be designed/implemented during the gateway phase.

Future adapter responsibilities:
- Create gateway payment/order.
- Return redirect/checkout details to the frontend.
- Verify provider signature and transaction status.
- Process authenticated/validated webhooks.
- Handle idempotency and duplicate callbacks.
- Reconcile payment status.
- Implement refund flow and provider refund verification.

Do not mark online payments `PAID` based only on a browser redirect or client-submitted success.

## Security, tenancy and reliability

- Every order/payment/config lookup must be store-scoped.
- Store Admin identity resolves their store; never trust client-supplied store IDs for authorization.
- Customer payment/order operations require authentication and ownership checks.
- Do not store card numbers, CVVs or raw payment credentials.
- Gateway secrets must be encrypted or held in secure secret storage; never return them in DTOs.
- Use idempotency for checkout, gateway initiation and webhook processing.
- Use transactional boundaries for order creation, payment records and inventory changes.
- Do not allow COD collection beyond the outstanding amount.
- Do not mark an order paid until total verified collections equal the payable amount (subject to refund/adjustment rules).
- Refunds must be tracked, not treated as deletion of payment history.
- Store amounts in `BigDecimal` and define currency/rounding policy.

## Future store customization

Later, if each store needs different providers, use store-scoped provider configuration/credentials and a provider registry/factory. Prefer a provider identifier/configuration model rather than adding gateway-specific fields to the Order entity. Public DTOs expose enabled methods and safe policy values only.

Possible future providers: Razorpay, Stripe, PayPal, manual bank transfer, custom provider, and COD.

## API summary

| API | Method | Purpose |
|---|---|---|
| `/api/public/stores/{storeSlug}/payments/options` | GET | Public payment options |
| `/api/public/stores/{storeSlug}/payments/initiate` | POST | Planned online initiation |
| `/api/store-admin/payments/config` | GET | Store payment settings |
| `/api/store-admin/payments/config` | PUT | Update store payment settings |
| `/api/store-admin/orders/{orderId}/payment/collect-cod` | PATCH | Existing frontend contract for COD collection |

## Implementation phases

1. Payment enums, entities and DTOs.
2. Repository layer.
3. Payment configuration service and validation.
4. Public payment options endpoint.
5. Checkout integration and COD advance calculation.
6. COD collection and outstanding-balance accounting.
7. Tests for store isolation, policy validation and amounts.
8. Gateway interface and adapter.
9. Gateway initiation, verification and webhooks.
10. Refunds, reconciliation and production security review.

## Important implementation note

The entity and controller drafts alone are not a functioning payment system. DTO validation, repositories, service logic, store/customer context resolution, migrations, tests, and gateway verification remain to be implemented and verified.
