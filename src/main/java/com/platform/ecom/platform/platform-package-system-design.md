# Platform Package --- System Design & Implementation Documentation

**Project:** JWT EUWEB Platform\
**Package:** `com.platform.ecom.platform`\
**Document status:** Working technical specification\
**Scope:** Platform-owner authentication and platform-level account
management foundation\
**Audience:** Backend developer / project maintainer\
**Stack assumed:** Java, Spring Boot, Spring Security, Spring Data JPA,
relational database, BCrypt, JWT, email OTP delivery through the
existing email provider integration.

------------------------------------------------------------------------

## 1. Purpose and responsibility

The `platform` package represents the global platform administration
identity. A Platform Owner has authority across the platform rather than
being restricted to one website/tenant.

The package is responsible for:

-   Platform Owner account persistence.
-   Platform Owner registration/bootstrap policy.
-   Platform Owner login with password and email OTP verification.
-   Issuing a platform-scoped access token after successful OTP
    verification.
-   Returning the authenticated Platform Owner profile.
-   Future platform-level profile, security, and administration
    operations.

The package must not become the home for website-specific users, website
roles, website permissions, or website subscriptions. Those belong to
their respective packages. The platform identity can manage those
resources through their own services and authorization rules.

### 1.1 Identity boundaries

The system has several distinct account categories:

  -----------------------------------------------------------------------
  Account category        Scope                   Identity package
  ----------------------- ----------------------- -----------------------
  Platform Owner          Global platform         `platform`

  Website Developer       Websites created or     `website_developer`
                          assigned to the         
                          developer               

  Website Owner           Websites currently      `website_owner`
                          owned by the owner      

  Website member/user     One specific website    Tenant/user package
                          tenant                  
  -----------------------------------------------------------------------

These identities may use shared technical authentication utilities
(password encoder, OTP generator, email sender, JWT signing library),
but they must not be treated as the same account type.

**Important:** A valid website-user token must never automatically grant
Platform Owner access. Platform authentication must validate a
platform-specific token audience/type and load a Platform Owner
principal.

------------------------------------------------------------------------

## 2. Current design status

This document records the design and code contracts discussed so far. It
does not claim that the controller, service, security configuration,
database migrations, or OTP delivery have all been implemented or
tested.

  -----------------------------------------------------------------------
  Component                           Current status from the project
                                      discussion
  ----------------------------------- -----------------------------------
  `PlatformOwner` entity              Entity structure drafted

  `PlatformOwnerRepository`           Repository methods drafted

  Platform auth endpoint design       Defined

  Platform auth DTO contracts         Defined

  `PlatformAuthController`            Controller contract drafted;
                                      depends on a service

  `PlatformAuthService`               Not yet implemented/confirmed

  OTP persistence and verification    Design required; implementation not
                                      confirmed

  Platform-specific JWT validation    Required; security implementation
                                      not yet supplied

  `/me` platform principal resolution Depends on platform-specific
                                      security setup

  Common API exception handling       Not implemented yet

  Database migrations                 Not confirmed

  Postman tests                       Must be run after implementation
  -----------------------------------------------------------------------

Do not mark an item as complete merely because its class or design has
been discussed. Confirm that it exists, compiles, connects to the
database, and passes its tests.

------------------------------------------------------------------------

## 3. Suggested package structure

Keep platform-specific classes grouped by responsibility:

``` text
com.platform.ecom
└── platform
    ├── controller
    │   └── PlatformAuthController.java
    ├── dto
    │   ├── request
    │   │   ├── PlatformRegisterRequest.java
    │   │   ├── PlatformLoginRequest.java
    │   │   ├── PlatformOtpVerificationRequest.java
    │   │   └── PlatformResendOtpRequest.java
    │   └── response
    │       ├── PlatformAuthResponse.java
    │       ├── PlatformOtpResponse.java
    │       └── PlatformMeResponse.java
    ├── entity
    │   └── PlatformOwner.java
    ├── repository
    │   └── PlatformOwnerRepository.java
    ├── service
    │   ├── PlatformAuthService.java
    │   └── impl
    │       └── PlatformAuthServiceImpl.java
    └── enums
        └── PlatformOtpPurpose.java
```

OTP persistence may be placed in a shared `auth` or `security` package
if the same OTP infrastructure is used by multiple account types. If it
is shared, the OTP record must identify the account type and purpose so
that a code issued for one identity cannot authenticate another
identity.

Do not duplicate common utilities in every package. Keep platform
business rules in `platform`; keep reusable technical mechanisms in
shared infrastructure.

------------------------------------------------------------------------

## 4. Platform Owner entity and database table

### 4.1 Table: `platform_owners`

This table stores global Platform Owner credentials and basic account
state.

  -------------------------------------------------------------------------
  Column           Suggested type                Required Purpose
  ---------------- ---------------- --------------------- -----------------
  `id`             BIGINT / UUID                      Yes Primary key

  `name`           VARCHAR(120)                       Yes Display name

  `email`          VARCHAR(255)                       Yes Login identifier;
                                                          unique

  `password`       VARCHAR(255)                       Yes BCrypt password
                                                          hash; never plain
                                                          text

  `enabled`        BOOLEAN                            Yes Whether the
                                                          account is
                                                          allowed to
                                                          authenticate

  `created_at`     TIMESTAMP                          Yes Account creation
                                                          time

  `updated_at`     TIMESTAMP                          Yes Last
                                                          profile/account
                                                          update
  -------------------------------------------------------------------------

The entity previously discussed contains these fields. `emailVerified`
and `phone` were not part of the confirmed entity design. Add them only
if the product requires them and update the migration, entity, DTOs, and
validation together.

### 4.2 Entity responsibilities

`PlatformOwner` should:

-   Represent one global platform identity.
-   Store a unique normalized email address.
-   Store only a password hash.
-   Store account enabled/disabled state.
-   Store audit timestamps.
-   Avoid returning password data through API responses.

It should not store website membership or tenant permissions. Platform
authority should be derived from the platform authentication mechanism,
not from a website's role table.

### 4.3 Repository

Suggested repository:

``` java
public interface PlatformOwnerRepository
        extends JpaRepository<PlatformOwner, Long> {

    Optional<PlatformOwner> findByEmail(String email);

    boolean existsByEmail(String email);
}
```

Recommended improvements:

-   Normalize email to lowercase and trim whitespace before saving and
    searching.
-   Add a database unique constraint on the normalized email.
-   Do not rely only on `existsByEmail` for uniqueness; concurrent
    requests can race. Let the database unique constraint be the final
    protection and translate the constraint violation into a safe API
    error.
-   Add `findByEmailAndEnabledTrue` if it makes service logic clearer.
-   Add pagination for future platform-owner listing if multiple
    platform administrators are introduced.

------------------------------------------------------------------------

## 5. Platform authentication API

### 5.1 Base path

``` text
/api/v1/platform/auth
```

Use versioned paths so future API changes can be introduced without
breaking existing clients.

### 5.2 Endpoint summary

  ----------------------------------------------------------------------------
  Method            Endpoint          Authentication         Purpose
  ----------------- ----------------- ---------------------- -----------------
  POST              `/register`       Bootstrap/restricted   Create the
                                                             initial or
                                                             explicitly
                                                             authorised
                                                             Platform Owner

  POST              `/login`          Public                 Verify
                                                             email/password
                                                             and initiate OTP
                                                             challenge

  POST              `/verify-otp`     Public with challenge  Verify OTP and
                                                             issue platform
                                                             access token

  POST              `/resend-otp`     Public with rate       Send a
                                      limits                 replacement OTP

  GET               `/me`             Platform JWT required  Return current
                                                             Platform Owner
                                                             profile
  ----------------------------------------------------------------------------

Do not expose unrestricted public registration for a global
administrator. Choose one policy before enabling the endpoint:

1.  **Bootstrap-only:** registration is enabled only while no Platform
    Owner exists, then disabled.
2.  **Invitation-only:** an already authorised platform administrator
    creates or invites another administrator.
3.  **Deployment provisioning:** create the initial owner through a
    secure deployment/bootstrap process.

For a system with a single Platform Owner, bootstrap-only is the
simplest initial policy. Avoid a permanent public endpoint that lets
anyone create a global administrator.

------------------------------------------------------------------------

## 6. Request DTOs

DTOs define the public API contract. They prevent clients from binding
directly to JPA entities and help control validation.

### 6.1 `PlatformRegisterRequest`

Suggested fields:

  -----------------------------------------------------------------------
  Field             Type              Validation        Purpose
  ----------------- ----------------- ----------------- -----------------
  `name`            String            Not blank; max    Owner display
                                      120               name

  `email`           String            Not blank; valid  Login email
                                      email; max 255    

  `password`        String            Not blank;        Initial password
                                      minimum policy    
                                      length            
  -----------------------------------------------------------------------

Example:

``` json
{
  "name": "Platform Administrator",
  "email": "admin@example.com",
  "password": "Use-A-Strong-Unique-Password"
}
```

Do not return the submitted password in any response or log. Apply
password policy in the service as well as DTO validation where
appropriate.

### 6.2 `PlatformLoginRequest`

  Field        Type     Validation    Purpose
  ------------ -------- ------------- ---------------------------
  `email`      String   Valid email   Platform login identifier
  `password`   String   Not blank     Password verification

Example:

``` json
{
  "email": "admin@example.com",
  "password": "Use-A-Strong-Unique-Password"
}
```

### 6.3 `PlatformOtpVerificationRequest`

  -------------------------------------------------------------------------
  Field             Type              Validation        Purpose
  ----------------- ----------------- ----------------- -------------------
  `email`           String            Valid email       Account/challenge
                                                        lookup

  `otp`             String            Exactly six       One-time
                                      digits, if        verification code
                                      six-digit OTP is  
                                      selected          
  -------------------------------------------------------------------------

Example:

``` json
{
  "email": "admin@example.com",
  "otp": "482193"
}
```

A stronger design uses an opaque `challengeId` returned by login rather
than using email alone to identify the OTP challenge. The simple
email-based contract can be used for the first implementation, but the
challenge ID approach is recommended before production.

### 6.4 `PlatformResendOtpRequest`

  -----------------------------------------------------------------------
  Field             Type              Validation        Purpose
  ----------------- ----------------- ----------------- -----------------
  `email`           String            Valid email       Identify the
                                                        pending login
                                                        challenge

  -----------------------------------------------------------------------

Example:

``` json
{
  "email": "admin@example.com"
}
```

------------------------------------------------------------------------

## 7. Response DTOs

### 7.1 `PlatformOtpResponse`

Returned after login initiates OTP delivery or after an OTP resend
request.

  Field         Type     Purpose
  ------------- -------- ------------------------------------------
  `message`     String   Human-readable result
  `email`       String   Masked email is preferable in production
  `expiresIn`   Long     OTP validity in seconds

Example:

``` json
{
  "message": "If the account is eligible, a verification code has been sent.",
  "email": "a***@example.com",
  "expiresIn": 300
}
```

Use a generic response where possible so the endpoint does not reveal
whether an email belongs to a Platform Owner account.

### 7.2 `PlatformAuthResponse`

Returned only after successful OTP verification.

  Field           Type            Purpose
  --------------- --------------- ------------------------------
  `accessToken`   String          Signed platform access token
  `tokenType`     String          Usually `Bearer`
  `expiresIn`     Long            Token lifetime in seconds
  `user`          Nested object   Safe Platform Owner summary

Example:

``` json
{
  "accessToken": "<signed-platform-access-token>",
  "tokenType": "Bearer",
  "expiresIn": 3600,
  "user": {
    "id": 1,
    "name": "Platform Administrator",
    "email": "admin@example.com",
    "authorities": ["PLATFORM_OWNER"]
  }
}
```

Never include password hashes, OTP values, OTP hashes, or internal
security configuration in this response.

### 7.3 `PlatformMeResponse`

Returned by `/me`.

  Field           Type              Purpose
  --------------- ----------------- -----------------------
  `id`            Long              Platform Owner ID
  `name`          String            Display name
  `email`         String            Account email
  `enabled`       Boolean           Account state
  `authorities`   List of strings   Platform authorities
  `createdAt`     Timestamp         Account creation time

Example:

``` json
{
  "id": 1,
  "name": "Platform Administrator",
  "email": "admin@example.com",
  "enabled": true,
  "authorities": ["PLATFORM_OWNER"],
  "createdAt": "2026-12-09T08:30:00Z"
}
```

------------------------------------------------------------------------

## 8. Authentication workflow and business logic

### 8.1 Registration/bootstrap flow

1.  Receive and validate `PlatformRegisterRequest`.
2.  Check the selected bootstrap policy.
3.  If bootstrap-only, check whether a Platform Owner already exists.
4.  Normalize the email address.
5.  Check for an existing account.
6.  Hash the password using the configured password encoder (BCrypt is
    suitable).
7.  Create the `PlatformOwner` with `enabled = true` only when the
    bootstrap policy permits it.
8.  Save the record.
9.  Return a safe response. Do not issue a full authenticated token
    unless the intended flow explicitly requires it.

The database unique constraint remains necessary even if the service
checks for an existing email.

### 8.2 Login flow

1.  Receive email and password.
2.  Normalize the email.
3.  Find the Platform Owner account.
4.  Verify the password using `PasswordEncoder.matches`.
5.  Check that the account is enabled.
6.  Create a new OTP challenge.
7.  Generate a cryptographically secure random OTP.
8.  Store only a hash of the OTP, never the plain code.
9.  Set the expiry time and attempt limit.
10. Send the OTP using the existing email integration.
11. Return an OTP challenge response.

Do not issue the access token at this stage. The user has not completed
the second factor yet.

### 8.3 OTP verification flow

1.  Locate the unexpired pending challenge for the platform account and
    login purpose.
2.  Reject expired, already-used, locked, or superseded challenges.
3.  Hash the submitted OTP using the same secure comparison strategy and
    compare it with the stored hash. A keyed HMAC is often preferable
    for short OTP values because a plain hash of a six-digit value can
    be brute-forced if the database is leaked.
4.  Increment failed-attempt counters for incorrect codes.
5.  Lock or invalidate the challenge after the configured maximum
    attempts.
6.  On success, mark the challenge as consumed/verified.
7.  Issue a short-lived platform JWT.
8.  Return `PlatformAuthResponse`.

The OTP must be single-use. Verification and consumption should happen
transactionally to prevent two concurrent requests from consuming the
same challenge.

### 8.4 Resend OTP flow

1.  Validate the request and locate an eligible pending
    challenge/account.
2.  Enforce resend cooldown and rate limits.
3.  Invalidate or supersede the previous challenge.
4.  Generate and store a new OTP hash.
5.  Send the new code.
6.  Return a generic response.

A resend must not extend an old OTP's validity without issuing a new
code. Limit resends per account and per IP address.

### 8.5 `/me` flow

1.  Require a valid platform access token.
2.  Verify the token signature, expiry, issuer, audience, and token
    type.
3.  Ensure the authenticated principal represents a Platform Owner.
4.  Load the Platform Owner record.
5.  Check that the account is still enabled.
6.  Map safe fields into `PlatformMeResponse`.

Do not use an email from an arbitrary `UserDetails` principal unless the
security layer has already established that it is a Platform Owner
principal. A platform-specific principal type or account-type claim is
safer.

------------------------------------------------------------------------

## 9. OTP database design

OTP persistence is required if login verification must survive
application restarts and work across multiple application instances.

### 9.1 Suggested table: `auth_otp_challenges`

This table can be shared by platform, developer, and owner
authentication if it includes explicit account context.

  -----------------------------------------------------------------------
  Column                  Suggested type          Purpose
  ----------------------- ----------------------- -----------------------
  `id`                    BIGINT / UUID           Primary key

  `challenge_id`          UUID / VARCHAR          Opaque identifier
                                                  returned to the client

  `account_id`            BIGINT / UUID           ID of the account being
                                                  verified

  `account_type`          VARCHAR                 `PLATFORM_OWNER`,
                                                  `WEBSITE_DEVELOPER`, or
                                                  `WEBSITE_OWNER`

  `email`                 VARCHAR(255)            Destination/lookup
                                                  email

  `otp_hash`              VARCHAR(255)            Secure OTP verifier;
                                                  never plain OTP

  `purpose`               VARCHAR(40)             For example `LOGIN`

  `expires_at`            TIMESTAMP               Challenge expiry

  `verified_at`           TIMESTAMP nullable      Successful verification
                                                  time

  `consumed_at`           TIMESTAMP nullable      Single-use consumption
                                                  time

  `attempts`              INTEGER                 Failed verification
                                                  count

  `resend_count`          INTEGER                 Number of resends

  `created_at`            TIMESTAMP               Challenge creation time
  -----------------------------------------------------------------------

Recommended indexes:

-   Unique index on `challenge_id`.
-   Index on `(account_type, account_id, purpose, consumed_at)`.
-   Index on `expires_at` for cleanup jobs.
-   Optional index on normalized email if email lookup is used.

If OTP is implemented only for Platform Owner initially, the table may
be named `platform_otp_challenges`. A shared table is more reusable, but
it must always scope records by account type and purpose.

### 9.2 OTP configuration

Keep values in configuration rather than hardcoding them:

``` yaml
security:
  otp:
    length: 6
    expiry-seconds: 300
    max-attempts: 5
    resend-cooldown-seconds: 60
    max-resends: 3
```

These are example starting values, not immutable requirements. Tune them
using security and usability testing.

------------------------------------------------------------------------

## 10. Controller responsibility

`PlatformAuthController` should only:

-   Declare HTTP routes.
-   Receive request DTOs.
-   Apply `@Valid`.
-   Call the service.
-   Return the appropriate response DTO and HTTP status.

It should not:

-   Query repositories directly.
-   Hash passwords itself.
-   Generate or compare OTPs itself.
-   Send email directly.
-   Construct JWT claims itself.
-   Implement database transaction logic.

Suggested method contract:

  ----------------------------------------------------------------------------------------------
  Controller method       Service operation                             Expected result
  ----------------------- --------------------------------------------- ------------------------
  `register`              `register(PlatformRegisterRequest)`           Registration/bootstrap
                                                                        response

  `login`                 `login(PlatformLoginRequest)`                 `PlatformOtpResponse`

  `verifyOtp`             `verifyOtp(PlatformOtpVerificationRequest)`   `PlatformAuthResponse`

  `resendOtp`             `resendOtp(PlatformResendOtpRequest)`         `PlatformOtpResponse`

  `getCurrentUser`        `getCurrentUser(platformPrincipal)`           `PlatformMeResponse`
  ----------------------------------------------------------------------------------------------

The controller previously drafted uses `PlatformAuthService`. The
service interface and implementation must be created with matching
method names, parameters, and return types before the controller can
compile.

------------------------------------------------------------------------

## 11. Service design

Suggested service interface:

``` java
public interface PlatformAuthService {

    PlatformRegistrationResponse register(
            PlatformRegisterRequest request
    );

    PlatformOtpResponse login(
            PlatformLoginRequest request
    );

    PlatformAuthResponse verifyOtp(
            PlatformOtpVerificationRequest request
    );

    PlatformOtpResponse resendOtp(
            PlatformResendOtpRequest request
    );

    PlatformMeResponse getCurrentUser(
            PlatformPrincipal principal
    );
}
```

`PlatformRegistrationResponse` and `PlatformPrincipal` are illustrative
types. If the existing controller uses `UserDetails` or a different
response type, align the service interface and controller consistently
rather than mixing incompatible contracts.

### 11.1 Service dependencies

The service may depend on:

-   `PlatformOwnerRepository`
-   OTP challenge repository/service
-   `PasswordEncoder`
-   Existing email sender service
-   Existing JWT/token service or a platform-specific token issuer
-   `Clock` for testable time handling
-   Configuration properties for OTP and token expiry

Avoid making the platform service depend on website repositories unless
a specific platform operation requires it.

### 11.2 Transaction boundaries

-   Registration: transaction around account creation.
-   OTP challenge creation: persist challenge before/with email delivery
    according to the delivery strategy.
-   OTP verification: transaction around attempt update, challenge
    consumption, and authentication state transition.
-   Email sending: external network operation; do not hold a long
    database transaction open while waiting for the provider.

For production reliability, consider an outbox pattern for email
delivery. For the first implementation, a simpler synchronous email
sender may be acceptable, but handle provider failures and do not report
successful delivery if sending failed.

------------------------------------------------------------------------

## 12. Security design

### 12.1 Platform token separation

Platform tokens must be distinguishable from all other tokens.

Recommended claims:

  Claim            Example               Purpose
  ---------------- --------------------- -----------------------------------
  `iss`            Platform API issuer   Identifies the issuing authority
  `aud`            `platform-api`        Restricts intended token audience
  `sub`            Platform Owner ID     Stable identity
  `account_type`   `PLATFORM_OWNER`      Identity category
  `authorities`    `PLATFORM_OWNER`      Platform authority
  `iat`            Issued-at time        Token creation
  `exp`            Expiry time           Token lifetime
  `jti`            Unique token ID       Revocation/audit support

Use the same secure signing infrastructure if appropriate, but validate
audience and account type on every request. Do not accept a token solely
because its signature is valid.

### 12.2 Security filter and principal

The `/me` endpoint requires the security layer to:

-   Extract the bearer token.
-   Validate its signature and required claims.
-   Reject wrong audience or account type.
-   Load or establish the Platform Owner principal.
-   Populate the security context with platform authorities.

A generic `UserDetails` principal may be used only if the authentication
provider is unambiguously platform-specific. Otherwise use a custom
principal containing account ID, email, and account type.

### 12.3 Endpoint access policy

  Endpoint        Suggested access
  --------------- -----------------------------------------
  `/register`     Bootstrap-only or invitation-authorised
  `/login`        Public, rate-limited
  `/verify-otp`   Public, challenge-bound, rate-limited
  `/resend-otp`   Public, cooldown and rate-limited
  `/me`           Authenticated platform principal only

### 12.4 Additional protections

-   BCrypt password hashing with an appropriate work factor.
-   Secure random OTP generation.
-   OTP hashing/HMAC and short expiry.
-   Single-use OTP challenges.
-   Login, verification, and resend rate limiting.
-   Generic authentication errors to reduce account enumeration.
-   HTTPS in deployed environments.
-   Secrets supplied through environment variables or a secret manager.
-   No passwords, OTPs, JWTs, or secret keys in logs.
-   CORS restricted to known frontend origins.
-   Audit logging for successful and failed privileged authentication
    events.
-   Refresh-token design only when required; if introduced, store hashed
    refresh tokens and support revocation/rotation.

------------------------------------------------------------------------

## 13. API error handling --- current gap and future implementation

Common API exception handling has not been implemented yet. Until it
exists, controllers may return framework-default error responses or use
temporary handling. Do not build frontend logic around inconsistent
default error bodies.

Create a shared package later, for example:

``` text
com.platform.ecom.common
├── exception
│   ├── GlobalExceptionHandler.java
│   ├── ResourceNotFoundException.java
│   ├── BadRequestException.java
│   ├── UnauthorizedException.java
│   ├── ForbiddenException.java
│   └── ConflictException.java
└── dto
    └── ApiErrorResponse.java
```

Suggested consistent error body:

``` json
{
  "timestamp": "2026-12-09T08:30:00Z",
  "status": 401,
  "error": "UNAUTHORIZED",
  "message": "Invalid credentials.",
  "path": "/api/v1/platform/auth/login",
  "fieldErrors": []
}
```

Suggested HTTP status mapping:

  Status   Use
  -------- -------------------------------------------------
  400      DTO validation or malformed request
  401      Invalid credentials, OTP, or token
  403      Authenticated identity lacks platform authority
  404      Requested resource does not exist
  409      Duplicate email or conflicting state
  429      Rate limit exceeded
  500      Unexpected internal error

Never return stack traces, SQL errors, password values, OTP values, or
internal exception details to clients. Log diagnostic details
server-side with a correlation/request ID.

------------------------------------------------------------------------

## 14. Database relationship overview

The initial platform package needs only the Platform Owner table. OTP
storage may be shared infrastructure.

``` text
platform_owners
    |
    | 1-to-many (one owner can initiate many login challenges over time)
    |
auth_otp_challenges
```

The relationship may be represented with `account_type` plus
`account_id` in a shared OTP table rather than a direct JPA foreign key.
If referential integrity is required at database level, separate OTP
tables or a unified identity table may be preferable. Do not create a
polymorphic foreign key and assume the database can enforce it.

### 14.1 Suggested initial database constraints

-   `platform_owners.email` unique and not null.
-   `platform_owners.name` and `password` not null.
-   `auth_otp_challenges.challenge_id` unique.
-   `auth_otp_challenges.otp_hash`, `purpose`, `expires_at`, and
    `created_at` not null.
-   Check constraints for non-negative attempts/resend counts where
    supported.
-   Indexes for challenge lookup and expiry cleanup.

Use database migrations (Flyway or Liquibase) rather than relying on
automatic schema creation in production. Development may use
`ddl-auto=update`, but production schema changes should be
version-controlled.

------------------------------------------------------------------------

## 15. Postman implementation and test plan

Set a collection variable:

``` text
baseUrl = http://localhost:8080
platformToken = <set after OTP verification>
```

### Test 1 --- Bootstrap registration

**POST** `{{baseUrl}}/api/v1/platform/auth/register`

Body:

``` json
{
  "name": "Platform Administrator",
  "email": "admin@example.com",
  "password": "Use-A-Strong-Unique-Password"
}
```

Expected: - First permitted bootstrap registration succeeds. - Duplicate
email returns a conflict response. - Registration after bootstrap is
rejected if bootstrap-only policy is selected. - Password is stored as a
hash.

### Test 2 --- Login

**POST** `{{baseUrl}}/api/v1/platform/auth/login`

Body:

``` json
{
  "email": "admin@example.com",
  "password": "Use-A-Strong-Unique-Password"
}
```

Expected: - Correct credentials create and send an OTP challenge. -
Incorrect credentials do not create a valid login session. - Disabled
account cannot log in. - Response does not disclose whether an arbitrary
email is registered.

### Test 3 --- OTP verification

**POST** `{{baseUrl}}/api/v1/platform/auth/verify-otp`

Body:

``` json
{
  "email": "admin@example.com",
  "otp": "482193"
}
```

Expected: - Correct, unexpired OTP returns a platform JWT. - Incorrect
OTP increments attempts. - Expired OTP is rejected. - Reusing a
successful OTP is rejected. - OTP for another account type cannot
authenticate a Platform Owner.

### Test 4 --- Current Platform Owner

**GET** `{{baseUrl}}/api/v1/platform/auth/me`

Header:

``` text
Authorization: Bearer {{platformToken}}
```

Expected: - Valid platform token returns the current Platform Owner
profile. - Missing/expired token returns 401. - Website
developer/owner/tenant token returns 401 or 403 according to the
security policy. - Disabled Platform Owner cannot continue using the
token if account status is checked on requests.

### Test 5 --- Resend OTP

**POST** `{{baseUrl}}/api/v1/platform/auth/resend-otp`

Body:

``` json
{
  "email": "admin@example.com"
}
```

Expected: - Eligible pending challenge receives a new OTP. - Previous
OTP becomes invalid. - Cooldown and resend limits are enforced.

### Test 6 --- Security regression cases

-   Attempt to access `/me` with a tampered JWT.
-   Attempt to use a token with the wrong `aud`.
-   Attempt to use a token with `account_type=WEBSITE_OWNER`.
-   Attempt OTP brute force beyond the maximum attempt count.
-   Attempt rapid resend requests.
-   Attempt duplicate registration concurrently.
-   Disable the owner and verify that subsequent protected requests are
    rejected.

------------------------------------------------------------------------

## 16. Implementation sequence

Complete the platform package in small, testable stages.

### Stage 1 --- Persistence

1.  Confirm `PlatformOwner` entity fields and table name.
2.  Create the migration.
3.  Create `PlatformOwnerRepository`.
4.  Start the application and verify the table is created by the
    migration.
5.  Confirm email uniqueness.

**Completion condition:** application starts and repository can
save/find a Platform Owner.

### Stage 2 --- DTOs and controller

1.  Create request DTOs.
2.  Create response DTOs.
3.  Add validation annotations.
4.  Create `PlatformAuthController`.
5.  Ensure controller method signatures match the service interface.

**Completion condition:** application compiles and route contracts are
visible.

### Stage 3 --- Registration and password login

1.  Implement bootstrap policy.
2.  Normalize email.
3.  Implement password hashing and verification.
4.  Add duplicate-account handling.
5.  Test registration and password verification.

**Completion condition:** registration is restricted correctly and
passwords are never stored in plain text.

### Stage 4 --- OTP persistence and email delivery

1.  Choose shared or platform-specific OTP storage.
2.  Add migration and repository.
3.  Implement OTP generation, hashing, expiry, attempts, and
    consumption.
4.  Connect the existing email sender.
5.  Test provider failure and resend behaviour.

**Completion condition:** OTP is persisted securely and delivered;
expired/reused codes are rejected.

### Stage 5 --- Platform JWT and security

1.  Implement platform token claims.
2.  Validate signature, issuer, audience, and account type.
3.  Configure platform principal resolution.
4.  Protect `/me`.
5.  Test that non-platform tokens are rejected.

**Completion condition:** only a verified Platform Owner can call
protected platform endpoints.

### Stage 6 --- Common error handling

1.  Add `@RestControllerAdvice`.
2.  Add a consistent error DTO.
3.  Map validation, authentication, authorization, duplicate, and
    rate-limit errors.
4.  Remove temporary inconsistent error handling.

**Completion condition:** all platform endpoints return predictable
error bodies.

### Stage 7 --- Final integration tests

1.  Run the full Postman collection.
2.  Test disabled-account behaviour.
3.  Test OTP expiry/replay/rate limits.
4.  Test cross-account token rejection.
5.  Record actual request/response examples and implementation status.

**Completion condition:** all expected cases pass and the documented
behaviour matches the running application.

------------------------------------------------------------------------

## 17. Optimisation and production-readiness plan

### 17.1 Database and persistence

-   Use Flyway/Liquibase migrations.
-   Add indexes for login and challenge lookups.
-   Keep email normalisation consistent.
-   Use pagination for future platform account lists.
-   Use database constraints as the final guard against duplicate data.
-   Add cleanup for expired OTP challenges.
-   Avoid loading unnecessary entity relationships.

### 17.2 Authentication performance

-   Keep access tokens short-lived.
-   Avoid database calls on every request only if the
    revocation/account-disable policy permits it. If immediate account
    disable is required, use a status lookup/cache strategy with a
    clearly defined invalidation policy.
-   Cache non-sensitive platform configuration, not OTPs or raw tokens.
-   Keep JWT claims small.
-   Consider key rotation and key IDs (`kid`) when the platform grows.

### 17.3 Email reliability

-   Use an outbox table and background worker when email volume or
    reliability requirements increase.
-   Retry transient provider errors with bounded backoff.
-   Track delivery status without storing the OTP in logs.
-   Alert on repeated email provider failures.
-   Keep resend throttling independent of provider retry logic.

### 17.4 Observability

-   Add structured logs with request/correlation IDs.
-   Record authentication success/failure events without logging
    secrets.
-   Track OTP delivery failures, verification failures, lockouts, and
    rate-limit events.
-   Add health checks for database and email provider integration.
-   Add metrics and alerts before production traffic is enabled.

### 17.5 Testing quality

-   Unit-test service business rules.
-   Integration-test repositories and database constraints.
-   Test controllers with MockMvc or equivalent.
-   Test JWT audience/type separation.
-   Test concurrent OTP verification and duplicate registration.
-   Use a controllable `Clock` to test expiry without waiting.

------------------------------------------------------------------------

## 18. Future platform features

These are future extensions, not part of the initial platform
authentication implementation.

  -----------------------------------------------------------------------
  Feature                 Future capability       Suggested boundary
  ----------------------- ----------------------- -----------------------
  Multiple platform       Invite and manage       Platform admin
  administrators          additional global       management
                          admins                  

  Platform roles          `PLATFORM_OWNER`,       Platform authorization
                          `PLATFORM_ADMIN`,       
                          support/operator roles  

  Profile management      Update name, email,     Platform profile
                          password, profile       
                          details                 

  Security settings       Change password, revoke Platform security
                          sessions, MFA policy    

  Audit trail             Record privileged       Audit package
                          platform actions        

  Developer management    Approve, suspend,       `website_developer`
                          invite, and manage      
                          developers              

  Website oversight       View/manage all         Website package
                          platform websites       

  Plan management         Create owner and        Subscription package
                          developer subscription  
                          plans                   

  Coupon management       Create and validate     Discount package
                          discount codes          

  Platform analytics      Account, website,       Analytics/reporting
                          revenue, and usage      
                          summaries               

  Support operations      Search accounts and     Support/admin module
                          assist with issues      
                          under controlled        
                          permissions             
  -----------------------------------------------------------------------

Do not place all these features into `PlatformAuthController`.
Authentication, profile, developer administration, plan administration,
and reporting should have separate controllers/services as they are
implemented.

------------------------------------------------------------------------

## 19. Design decisions to keep stable

1.  Platform Owner is a separate identity from Website Owner and Website
    Developer.
2.  Shared authentication utilities do not mean shared account identity.
3.  Platform registration must be restricted.
4.  Passwords are stored only as hashes.
5.  OTP is short-lived, hashed, rate-limited, and single-use.
6.  A token is accepted only for its intended audience and account type.
7.  `/me` resolves the authenticated Platform Owner, not an arbitrary
    email supplied by the client.
8.  Controllers handle HTTP concerns; services handle business logic;
    repositories handle persistence.
9.  Database migrations and constraints are part of the implementation,
    not optional documentation.
10. Common exception handling is a known gap and should be added before
    the API is considered production-ready.

------------------------------------------------------------------------

## 20. Immediate next implementation task

The next practical task is to finish **Stage 1 and Stage 2** against the
actual project:

1.  Confirm the current `PlatformOwner` entity and repository.
2.  Create/verify the DTO classes and their validation.
3.  Create the controller with method signatures that match a defined
    `PlatformAuthService` interface.
4.  Compile the application.
5.  Then implement registration/login service logic before adding OTP
    and platform JWT security.

Do not start platform developer-management, subscription-management, or
website-management controllers until the platform authentication
foundation is implemented and tested.

------------------------------------------------------------------------

**Document maintenance:** Update the status table and Postman examples
whenever the real code or API behaviour changes. This file is a design
and implementation guide; the running application and database
migrations are the source of truth for what is actually implemented.
