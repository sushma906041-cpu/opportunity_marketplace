# JWT EUWEB — Website Management API Documentation

**Module:** Website Management  
**Architecture:** Multi-tenant SaaS  
**Backend:** Java + Spring Boot + Spring Data JPA  
**Database:** PostgreSQL / MariaDB  
**API Version:** v1  
**Status:** Technical Design Specification

---

# 1. Overview

The Website Management module is responsible for creating, managing, securing and maintaining individual websites inside the JWT EUWEB platform.

Each website is an independent tenant resource.

A website can be:

- Created by a Website Owner.
- Created by a Website Developer.
- Initially managed by a developer.
- Transferred to a Website Owner.
- Managed by multiple invited users or developers.
- Connected to external applications through API credentials.
- Associated with a website subscription and usage-based billing.

This module consists of four independent packages:

1. `website` — website record and current ownership.
2. `website_member` — registered users and developers who have access to a website.
3. `website_invitation` — invitation records, status, role and expiration.
4. `website_api_credential` — API key identifiers and hashed secrets for individual websites.

## 1.1 Main architecture

```text
Platform
   |
   |-- Website Owners
   |       |
   |       |-- Website A
   |       |     |-- Website Members
   |       |     |-- Website Invitations
   |       |     |-- API Credentials
   |       |     |-- Website Subscription
   |       |
   |       |-- Website B
   |
   |-- Website Developers
           |
           |-- Create Website A
           |-- Create Website B
           |-- Assigned to Website C
           |
           |-- Developer Subscription
```

## 1.2 Important ownership rules

There are three different concepts:

| Concept | Meaning |
|---|---|
| Current Owner | Account that currently owns the website |
| Original Developer | Developer who originally created the website |
| Website Member | Account that has been granted access to the website |

These concepts must not be mixed.

For example:

1. Developer A creates Website X.
2. Website X initially has no assigned owner.
3. Developer A invites the client.
4. Client registers or logs in and accepts the ownership transfer.
5. Website X now belongs to the client.
6. Developer A can continue accessing Website X only if the client retains or grants developer membership.

The original developer information should remain unchanged even after ownership transfers.

---

# 2. Package Structure

Recommended package structure:

```text
com.platform.ecom
│
├── website
│   ├── entity
│   │   ├── Website.java
│   │   └── WebsiteStatus.java
│   ├── repository
│   │   └── WebsiteRepository.java
│   ├── dto
│   │   ├── CreateWebsiteRequest.java
│   │   ├── UpdateWebsiteRequest.java
│   │   ├── TransferWebsiteOwnershipRequest.java
│   │   └── WebsiteResponse.java
│   ├── service
│   │   ├── WebsiteService.java
│   │   └── WebsiteServiceImpl.java
│   └── controller
│       └── WebsiteController.java
│
├── website_member
│   ├── entity
│   │   ├── WebsiteMember.java
│   │   ├── MemberAccountType.java
│   │   ├── WebsiteMemberRole.java
│   │   └── WebsiteMemberStatus.java
│   ├── repository
│   │   └── WebsiteMemberRepository.java
│   ├── dto
│   │   ├── AddWebsiteMemberRequest.java
│   │   ├── UpdateWebsiteMemberRoleRequest.java
│   │   └── WebsiteMemberResponse.java
│   ├── service
│   │   ├── WebsiteMemberService.java
│   │   └── WebsiteMemberServiceImpl.java
│   └── controller
│       └── WebsiteMemberController.java
│
├── website_invitation
│   ├── entity
│   │   ├── WebsiteInvitation.java
│   │   ├── InvitationStatus.java
│   │   └── InvitationRole.java
│   ├── repository
│   │   └── WebsiteInvitationRepository.java
│   ├── dto
│   │   ├── CreateWebsiteInvitationRequest.java
│   │   ├── AcceptWebsiteInvitationRequest.java
│   │   └── WebsiteInvitationResponse.java
│   ├── service
│   │   ├── WebsiteInvitationService.java
│   │   └── WebsiteInvitationServiceImpl.java
│   └── controller
│       └── WebsiteInvitationController.java
│
└── website_api_credential
    ├── entity
    │   ├── WebsiteApiCredential.java
    │   └── ApiCredentialStatus.java
    ├── repository
    │   └── WebsiteApiCredentialRepository.java
    ├── dto
    │   ├── CreateWebsiteApiCredentialRequest.java
    │   ├── CreatedWebsiteApiCredentialResponse.java
    │   └── WebsiteApiCredentialResponse.java
    ├── service
    │   ├── WebsiteApiCredentialService.java
    │   └── WebsiteApiCredentialServiceImpl.java
    └── controller
        └── WebsiteApiCredentialController.java
```

---

# 3. Package One — Website

## 3.1 Purpose

The `website` package manages the main website record.

It stores:

- Website name.
- Domain.
- Description.
- Current owner.
- Original developer.
- Website status.
- Creation and update timestamps.

Every other website-related package references this website record.

## 3.2 Database table: `websites`

| Column | Type | Required | Description |
|---|---|---|---|
| id | BIGINT | Yes | Primary key |
| website_name | VARCHAR(150) | Yes | Website display name |
| domain | VARCHAR(255) | Yes | Unique domain |
| description | VARCHAR(500) | No | Website description |
| owner_id | BIGINT | No | Current Website Owner ID |
| created_by_developer_id | BIGINT | No | Original developer ID |
| status | VARCHAR(30) | Yes | Website status |
| created_at | TIMESTAMP | Yes | Creation time |
| updated_at | TIMESTAMP | Yes | Last update time |

### Database constraints

- `id` is the primary key.
- `domain` must be unique.
- `owner_id` references `website_owners.id`.
- `created_by_developer_id` references `website_developers.id`.
- `owner_id` is nullable because a developer can create a website before ownership is transferred.
- Deleting a developer or owner must not cascade-delete the website.
- Use soft deletion for website records.

### Suggested SQL structure

```sql
CREATE TABLE websites (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,

    website_name VARCHAR(150) NOT NULL,

    domain VARCHAR(255) NOT NULL UNIQUE,

    description VARCHAR(500),

    owner_id BIGINT NULL,

    created_by_developer_id BIGINT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    created_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP,

    CONSTRAINT fk_website_owner
        FOREIGN KEY (owner_id)
        REFERENCES website_owners(id),

    CONSTRAINT fk_website_developer
        FOREIGN KEY (created_by_developer_id)
        REFERENCES website_developers(id)
);

CREATE INDEX idx_website_owner
ON websites(owner_id);

CREATE INDEX idx_website_developer
ON websites(created_by_developer_id);

CREATE INDEX idx_website_status
ON websites(status);
```

The identity syntax may need adjustment for your selected database and migration configuration.

## 3.3 Entity: Website

**Entity properties**

| Property | Java Type | Purpose |
|---|---|---|
| id | Long | Website identifier |
| websiteName | String | Website name |
| domain | String | Unique website domain |
| description | String | Website description |
| owner | WebsiteOwner | Current owner |
| createdByDeveloper | WebsiteDeveloper | Original developer |
| status | WebsiteStatus | Current status |
| createdAt | LocalDateTime | Creation timestamp |
| updatedAt | LocalDateTime | Update timestamp |

### WebsiteStatus

```java
public enum WebsiteStatus {
    ACTIVE,
    INACTIVE,
    SUSPENDED,
    DELETED
}
```

### Ownership behaviour

**Owner-created website**

```text
Website Owner
      |
      | Creates website
      |
      v
Website
      |
      | owner_id = owner.id
      | created_by_developer_id = NULL
```

**Developer-created website**

```text
Website Developer
      |
      | Creates website
      |
      v
Website
      |
      | owner_id = NULL
      | created_by_developer_id = developer.id
```

**After ownership transfer**

```text
Website
      |
      | owner_id = newOwner.id
      | created_by_developer_id = originalDeveloper.id
```

The original developer must not be overwritten during ownership transfer.

## 3.4 Website APIs

Base URL:

```text
/api/v1/websites
```

### API 1 — Create website

```http
POST /api/v1/websites
```

Purpose:

Create a website under a Website Owner or Website Developer.

Owner-created website request:

```json
{
  "websiteName": "My Business Website",
  "domain": "example.com",
  "description": "Official business website"
}
```

Developer-created website request:

```json
{
  "websiteName": "Client Business Website",
  "domain": "client-example.com",
  "description": "Website created for a client"
}
```

The backend must derive the creator account from the authenticated principal.

It must not accept an arbitrary `ownerId` or `developerId` supplied by the client as proof of identity.

Success response:

```json
{
  "id": 101,
  "websiteName": "My Business Website",
  "domain": "example.com",
  "description": "Official business website",
  "currentOwnerId": 20,
  "currentOwnerEmail": "owner@example.com",
  "createdByDeveloperId": null,
  "status": "ACTIVE",
  "createdAt": "2026-12-09T10:00:00",
  "updatedAt": "2026-12-09T10:00:00"
}
```

Developer-created website response:

```json
{
  "id": 102,
  "websiteName": "Client Business Website",
  "domain": "client-example.com",
  "description": "Website created for a client",
  "currentOwnerId": null,
  "currentOwnerEmail": null,
  "createdByDeveloperId": 15,
  "status": "ACTIVE",
  "createdAt": "2026-12-09T10:15:00",
  "updatedAt": "2026-12-09T10:15:00"
}
```

Possible failures:

| HTTP Status | Failure | Reason |
|---|---|---|
| 400 | Invalid request | Missing name or invalid domain |
| 401 | Unauthorized | No valid authentication |
| 403 | Forbidden | Account cannot create websites |
| 404 | Account not found | Creator account does not exist |
| 409 | Domain already registered | Duplicate domain |
| 422 | Website limit exceeded | Developer subscription limit reached |

### API 2 — Get website

```http
GET /api/v1/websites/{websiteId}
```

Example:

```http
GET /api/v1/websites/101
```

Response:

```json
{
  "id": 101,
  "websiteName": "My Business Website",
  "domain": "example.com",
  "description": "Official business website",
  "currentOwnerId": 20,
  "currentOwnerEmail": "owner@example.com",
  "createdByDeveloperId": 15,
  "status": "ACTIVE",
  "createdAt": "2026-12-09T10:00:00",
  "updatedAt": "2026-12-09T10:00:00"
}
```

The service must verify that the authenticated account is authorized to access this website.

### API 3 — Get current owner's websites

```http
GET /api/v1/website-owner/websites/my
```

Response:

```json
{
  "content": [
    {
      "id": 101,
      "websiteName": "My Business Website",
      "domain": "example.com",
      "status": "ACTIVE"
    },
    {
      "id": 102,
      "websiteName": "My Second Website",
      "domain": "second-example.com",
      "status": "ACTIVE"
    }
  ],
  "totalElements": 2
}
```

The owner ID must be derived from the authenticated account.

### API 4 — Get websites created by developer

```http
GET /api/v1/developer/websites/created
```

Returns websites originally created by the authenticated developer.

This endpoint must not imply that the developer still owns every returned website.

### API 5 — Update website

```http
PUT /api/v1/websites/{websiteId}
```

Request:

```json
{
  "websiteName": "Updated Business Website",
  "domain": "updated-example.com",
  "description": "Updated business website description"
}
```

Response:

```json
{
  "id": 101,
  "websiteName": "Updated Business Website",
  "domain": "updated-example.com",
  "description": "Updated business website description",
  "status": "ACTIVE"
}
```

Validation:

- Domain must be unique.
- Domain must be normalized.
- Only authorized members can update website details.
- Changes to domain should be audited.
- Domain changes must not silently change website API credentials or subscription history.

### API 6 — Transfer website ownership

```http
POST /api/v1/websites/{websiteId}/ownership-transfer
```

Request:

```json
{
  "newOwnerId": 25,
  "confirmation": true
}
```

Response:

```json
{
  "message": "Website ownership transferred successfully",
  "websiteId": 101,
  "previousOwnerId": 20,
  "newOwnerId": 25,
  "createdByDeveloperId": 15,
  "status": "ACTIVE"
}
```

Important business rules:

1. The new owner must exist.
2. The new owner must have completed any required account verification.
3. The current owner or authorized platform administrator must authorize the transfer.
4. Ownership changes must be recorded in an audit history.
5. Existing subscriptions must remain associated with the website.
6. Old owner membership must be reviewed separately.
7. Original developer information must remain unchanged.
8. The transfer must be transactional.

**Future improvement:** Implement a `website_ownership_history` table to record previous owner, new owner, transfer initiator, timestamp and reason.

### API 7 — Change website status

```http
PATCH /api/v1/websites/{websiteId}/status
```

Request:

```json
{
  "status": "SUSPENDED",
  "reason": "Administrative suspension"
}
```

Only authorized platform administrators should be allowed to suspend a website.

### API 8 — Delete website

```http
DELETE /api/v1/websites/{websiteId}
```

Response:

```json
{
  "message": "Website marked as deleted"
}
```

Use soft deletion. Do not physically delete the website and its subscriptions, API usage, members or financial records.

---

# 4. Package Two — Website Member

## 4.1 Purpose

The `website_member` package manages accounts that have access to an individual website.

A member can be:

- A normal platform user.
- A Website Owner.
- A Website Developer.

A member can access a website only if membership is active and the account has the required permissions.

Membership is website-specific.

For example:

```text
Developer A
   |
   |-- Website 101: DEVELOPER
   |
   |-- Website 102: EDITOR
   |
   |-- Website 103: No Access
```

The developer's access to one website must not automatically grant access to all websites.

## 4.2 Database table: `website_members`

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| website_id | BIGINT | Website reference |
| account_type | VARCHAR(30) | USER / WEBSITE_OWNER / WEBSITE_DEVELOPER |
| account_id | BIGINT | ID in corresponding account table |
| member_role | VARCHAR(30) | Website-level role |
| status | VARCHAR(30) | Membership status |
| joined_at | TIMESTAMP | Membership creation |
| updated_at | TIMESTAMP | Last update |

### Unique constraint

A single account should not have duplicate membership records for the same website and account type.

```sql
UNIQUE (website_id, account_type, account_id)
```

### Suggested SQL structure

```sql
CREATE TABLE website_members (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,

    website_id BIGINT NOT NULL,

    account_type VARCHAR(30) NOT NULL,

    account_id BIGINT NOT NULL,

    member_role VARCHAR(30) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    joined_at TIMESTAMP NOT NULL,

    updated_at TIMESTAMP,

    CONSTRAINT fk_member_website
        FOREIGN KEY (website_id)
        REFERENCES websites(id),

    CONSTRAINT uk_website_member
        UNIQUE (website_id, account_type, account_id)
);

CREATE INDEX idx_member_account
ON website_members(account_type, account_id);

CREATE INDEX idx_member_website_status
ON website_members(website_id, status);
```

**Important database limitation:** `account_id` is a polymorphic reference. It can refer to different account tables depending on `account_type`. A normal foreign key cannot enforce all three possible references. The service must validate the correct account table before saving.

For stronger relational integrity, a future improvement is to introduce a shared `accounts` table with a common account ID.

## 4.3 Enums

### MemberAccountType

```java
public enum MemberAccountType {
    USER,
    WEBSITE_OWNER,
    WEBSITE_DEVELOPER
}
```

### WebsiteMemberRole

```java
public enum WebsiteMemberRole {
    OWNER,
    ADMIN,
    DEVELOPER,
    EDITOR,
    VIEWER
}
```

### WebsiteMemberStatus

```java
public enum WebsiteMemberStatus {
    ACTIVE,
    INACTIVE,
    REMOVED
}
```

The `OWNER` role represents website-level ownership access. It does not replace the `websites.owner_id` ownership relationship.

## 4.4 Entity properties

### WebsiteMember

| Property | Java Type | Purpose |
|---|---|---|
| id | Long | Membership ID |
| website | Website | Associated website |
| accountType | MemberAccountType | Account category |
| accountId | Long | Registered account ID |
| memberRole | WebsiteMemberRole | Website-level role |
| status | WebsiteMemberStatus | Membership state |
| joinedAt | LocalDateTime | Membership date |
| updatedAt | LocalDateTime | Last update |

### Why not use three separate entity relationships?

The platform has separate tables for:

- `users`
- `website_owners`
- `website_developers`

Using one ordinary `@ManyToOne` relation would not support all three account types.

The `accountType + accountId` approach is flexible but requires explicit account validation.

## 4.5 Website Member APIs

Base URL:

```text
/api/v1/websites/{websiteId}/members
```

### API 1 — Add member

```http
POST /api/v1/websites/{websiteId}/members
```

Request:

```json
{
  "accountType": "WEBSITE_DEVELOPER",
  "accountId": 15,
  "memberRole": "DEVELOPER"
}
```

Response:

```json
{
  "id": 501,
  "websiteId": 101,
  "accountType": "WEBSITE_DEVELOPER",
  "accountId": 15,
  "memberRole": "DEVELOPER",
  "status": "ACTIVE",
  "joinedAt": "2026-12-09T11:00:00"
}
```

Business rules:

- Website must exist.
- Account must exist in the correct account table.
- Account must not already be an active member.
- Caller must have permission to invite or manage members.
- Ordinary users should normally become members through invitation acceptance rather than direct arbitrary addition.
- Do not permit unauthorized assignment of the `OWNER` role.

### API 2 — Get all website members

```http
GET /api/v1/websites/{websiteId}/members
```

Response:

```json
{
  "content": [
    {
      "id": 501,
      "websiteId": 101,
      "accountType": "WEBSITE_DEVELOPER",
      "accountId": 15,
      "memberRole": "DEVELOPER",
      "status": "ACTIVE"
    },
    {
      "id": 502,
      "websiteId": 101,
      "accountType": "USER",
      "accountId": 35,
      "memberRole": "EDITOR",
      "status": "ACTIVE"
    }
  ],
  "totalElements": 2
}
```

Future improvement:

Return member name and email by resolving the account from the correct repository, or use a shared account profile service.

### API 3 — Get one member

```http
GET /api/v1/websites/{websiteId}/members/{memberId}
```

Response:

```json
{
  "id": 501,
  "websiteId": 101,
  "accountType": "WEBSITE_DEVELOPER",
  "accountId": 15,
  "memberRole": "DEVELOPER",
  "status": "ACTIVE"
}
```

### API 4 — Update member role

```http
PATCH /api/v1/websites/{websiteId}/members/{memberId}/role
```

Request:

```json
{
  "memberRole": "EDITOR"
}
```

Response:

```json
{
  "id": 501,
  "websiteId": 101,
  "accountType": "WEBSITE_DEVELOPER",
  "accountId": 15,
  "memberRole": "EDITOR",
  "status": "ACTIVE"
}
```

Business rules:

- Only authorized website administrators can change roles.
- A user cannot grant themselves additional permissions.
- Do not remove the last active administrator.
- Ownership changes must use the ownership transfer workflow.

### API 5 — Remove member

```http
DELETE /api/v1/websites/{websiteId}/members/{memberId}
```

Response:

```json
{
  "message": "Website member removed successfully"
}
```

Recommended implementation: set `status = REMOVED` instead of physically deleting the record.

### API 6 — Get my website memberships

```http
GET /api/v1/website-members/my
```

Returns all websites where the authenticated account has active membership.

Example response:

```json
{
  "content": [
    {
      "websiteId": 101,
      "websiteName": "Client Website",
      "memberRole": "DEVELOPER",
      "status": "ACTIVE"
    },
    {
      "websiteId": 102,
      "websiteName": "Another Website",
      "memberRole": "EDITOR",
      "status": "ACTIVE"
    }
  ]
}
```

The account type and account ID must be derived from the authenticated principal.

## 4.6 Future role and permission integration

The website member role is not the complete authorization system.

Connect it to the existing role and permission modules.

Example:

| Website Role | Website Details | Members | Invitations | API Credentials | Ownership |
|---|---|---|---|---|---|
| OWNER | Full | Full | Full | Full | Allowed |
| ADMIN | Full | Full | Full | Full | Not allowed |
| DEVELOPER | Read/Update | Limited | No | Configurable | No |
| EDITOR | Limited | No | No | No | No |
| VIEWER | Read only | No | No | No | No |

This is an illustrative default matrix. Your database-backed role/permission system should be the final authority.

---

# 5. Package Three — Website Invitation

## 5.1 Purpose

The `website_invitation` package manages invitations sent to email addresses.

An invitation is not itself website membership.

The normal flow is:

```text
Website Owner / Admin
        |
        | Invites email
        v
Website Invitation
        |
        | Status = PENDING
        |
        | Email sent with secure token
        v
Invitee receives email
        |
        | Registers or logs in
        v
Accepts invitation
        |
        | Validate token
        | Validate email
        | Validate expiration
        v
Website Member created
        |
        v
Invitation status = ACCEPTED
```

## 5.2 Database table: `website_invitations`

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| website_id | BIGINT | Associated website |
| email | VARCHAR(255) | Invited email |
| role | VARCHAR(30) | Role being offered |
| invited_account_type | VARCHAR(30) | Optional expected account type |
| token_hash | VARCHAR(255) | Hashed invitation token |
| status | VARCHAR(30) | Invitation status |
| expires_at | TIMESTAMP | Expiration time |
| accepted_at | TIMESTAMP | Acceptance time |
| created_at | TIMESTAMP | Creation time |
| invited_by_account_type | VARCHAR(30) | Inviter account type |
| invited_by_account_id | BIGINT | Inviter account ID |

### Suggested SQL

```sql
CREATE TABLE website_invitations (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,

    website_id BIGINT NOT NULL,

    email VARCHAR(255) NOT NULL,

    role VARCHAR(30) NOT NULL,

    invited_account_type VARCHAR(30),

    token_hash VARCHAR(255) NOT NULL UNIQUE,

    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',

    expires_at TIMESTAMP NOT NULL,

    accepted_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL,

    invited_by_account_type VARCHAR(30) NOT NULL,

    invited_by_account_id BIGINT NOT NULL,

    CONSTRAINT fk_invitation_website
        FOREIGN KEY (website_id)
        REFERENCES websites(id)
);

CREATE INDEX idx_invitation_website
ON website_invitations(website_id);

CREATE INDEX idx_invitation_email
ON website_invitations(email);

CREATE INDEX idx_invitation_status_expiry
ON website_invitations(status, expires_at);
```

## 5.3 Enums

### InvitationStatus

```java
public enum InvitationStatus {
    PENDING,
    ACCEPTED,
    REJECTED,
    EXPIRED,
    CANCELLED
}
```

### InvitationRole

```java
public enum InvitationRole {
    ADMIN,
    DEVELOPER,
    EDITOR,
    VIEWER
}
```

Ownership transfer must not be represented as an ordinary invitation role. Use a separate ownership transfer process.

## 5.4 Entity properties

### WebsiteInvitation

| Property | Java Type | Purpose |
|---|---|---|
| id | Long | Invitation ID |
| website | Website | Associated website |
| email | String | Invited email |
| role | InvitationRole | Offered website role |
| invitedAccountType | MemberAccountType | Optional expected account type |
| tokenHash | String | Hashed token |
| status | InvitationStatus | Invitation state |
| expiresAt | LocalDateTime | Expiration |
| acceptedAt | LocalDateTime | Acceptance timestamp |
| createdAt | LocalDateTime | Creation timestamp |
| invitedByAccountType | MemberAccountType | Inviter type |
| invitedByAccountId | Long | Inviter ID |

The raw invitation token must never be stored in the database.

## 5.5 Invitation APIs

Base URL:

```text
/api/v1/websites/{websiteId}/invitations
```

### API 1 — Create invitation

```http
POST /api/v1/websites/{websiteId}/invitations
```

Request:

```json
{
  "email": "developer@example.com",
  "role": "DEVELOPER",
  "invitedAccountType": "WEBSITE_DEVELOPER"
}
```

Response:

```json
{
  "id": 701,
  "websiteId": 101,
  "email": "developer@example.com",
  "role": "DEVELOPER",
  "status": "PENDING",
  "expiresAt": "2026-12-16T11:00:00",
  "createdAt": "2026-12-09T11:00:00"
}
```

The invitation token should be delivered through email. It should not be included in normal invitation listing responses.

Business rules:

- Website must exist.
- Inviter must have permission to invite.
- Email must be valid.
- Role must be allowed for the inviter.
- Duplicate pending invitations should be prevented or explicitly handled.
- Expiration should be configured, for example seven days.
- The token should be cryptographically random.
- Only a hash should be stored.
- Rate-limit invitation creation.
- Record who sent the invitation.

### API 2 — List website invitations

```http
GET /api/v1/websites/{websiteId}/invitations
```

Response:

```json
{
  "content": [
    {
      "id": 701,
      "websiteId": 101,
      "email": "developer@example.com",
      "role": "DEVELOPER",
      "status": "PENDING",
      "expiresAt": "2026-12-16T11:00:00"
    },
    {
      "id": 702,
      "websiteId": 101,
      "email": "editor@example.com",
      "role": "EDITOR",
      "status": "ACCEPTED",
      "expiresAt": "2026-12-16T11:30:00"
    }
  ],
  "totalElements": 2
}
```

### API 3 — Get invitations sent to me

```http
GET /api/v1/website-invitations/my
```

The backend derives the email from the authenticated account.

Response:

```json
{
  "content": [
    {
      "id": 701,
      "websiteId": 101,
      "websiteName": "Client Website",
      "email": "developer@example.com",
      "role": "DEVELOPER",
      "status": "PENDING",
      "expiresAt": "2026-12-16T11:00:00"
    }
  ]
}
```

This endpoint must only show invitations addressed to the authenticated email.

### API 4 — Accept invitation

```http
POST /api/v1/website-invitations/accept
```

Request:

```json
{
  "token": "raw-secure-invitation-token"
}
```

The authenticated account supplies its identity through the security principal, not through request parameters.

Response:

```json
{
  "message": "Invitation accepted successfully",
  "websiteId": 101,
  "memberId": 501,
  "memberRole": "DEVELOPER",
  "status": "ACTIVE"
}
```

Acceptance steps:

1. Hash the supplied token.
2. Find the invitation by token hash.
3. Lock the invitation row during acceptance.
4. Verify the status is `PENDING`.
5. Verify the invitation has not expired.
6. Verify the authenticated account email matches the invitation email.
7. Verify the account exists.
8. Check whether membership already exists.
9. Create the website member.
10. Mark the invitation as `ACCEPTED`.
11. Commit both changes in one transaction.

### API 5 — Reject invitation

```http
POST /api/v1/website-invitations/reject
```

Request:

```json
{
  "token": "raw-secure-invitation-token"
}
```

Response:

```json
{
  "message": "Invitation rejected successfully",
  "status": "REJECTED"
}
```

### API 6 — Cancel invitation

```http
DELETE /api/v1/websites/{websiteId}/invitations/{invitationId}
```

Response:

```json
{
  "message": "Invitation cancelled successfully"
}
```

Only authorized website administrators should cancel invitations.

### API 7 — Resend invitation

```http
POST /api/v1/websites/{websiteId}/invitations/{invitationId}/resend
```

Response:

```json
{
  "message": "Invitation email sent successfully",
  "status": "PENDING",
  "expiresAt": "2026-12-16T12:00:00"
}
```

Resending should rotate the token and invalidate the previous token. Apply rate limits.

## 5.6 Invitation failure scenarios

| HTTP Status | Error | Possible Cause |
|---|---|---|
| 400 | Invalid token | Malformed or missing token |
| 401 | Unauthorized | User not logged in |
| 403 | Email mismatch | Authenticated email differs from invited email |
| 403 | Insufficient permission | Inviter cannot invite |
| 404 | Invitation not found | Invalid token or invitation ID |
| 409 | Already accepted | Invitation was used before |
| 409 | Already a member | Membership already exists |
| 410 | Invitation expired | Expiration time passed |
| 429 | Too many requests | Rate limit exceeded |
| 500 | Email delivery failure | Mail service unavailable |

An email delivery failure should not create a misleading successful delivery response. The invitation record may remain pending with a delivery failure event so the email can be retried.

## 5.7 Future invitation improvements

- Email delivery status.
- Invitation resend count.
- Last email sent timestamp.
- Maximum resend attempts.
- Invitation audit history.
- Configurable expiration.
- Invitation acceptance notification.
- Invitation revocation.
- Background expiration job.
- Support for bulk invitations.
- Invitation acceptance after account registration.
- Separate ownership-transfer invitation flow.

---

# 6. Package Four — Website API Credential

## 6.1 Purpose

The `website_api_credential` package manages credentials used by external systems to access website-specific APIs.

Each website can have multiple credentials.

Example:

```text
Website 101
    |
    |-- Production API Credential
    |
    |-- Development API Credential
    |
    |-- External CRM Integration Credential

Website 102
    |
    |-- Production API Credential
```

A credential must belong to exactly one website.

Credentials from Website 101 must not grant access to Website 102.

## 6.2 API key and secret design

Use two values:

**API Key ID**

- Identifies the credential.
- Used to find the credential record.
- Can be displayed in the dashboard.
- Example: `wpk_a83f91...`

**API Secret**

- Proves possession of the credential.
- Generated using a cryptographically secure random generator.
- Stored as a one-way hash.
- Returned only once during creation.

Example client configuration:

```text
API_KEY_ID=wpk_a83f91
API_SECRET=generated-secret-value
```

Do not store the original secret in the database.

## 6.3 Database table: `website_api_credentials`

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| website_id | BIGINT | Associated website |
| api_key_id | VARCHAR(100) | Public credential identifier |
| secret_hash | VARCHAR(255) | One-way secret hash |
| credential_name | VARCHAR(100) | Credential label |
| status | VARCHAR(30) | Credential state |
| expires_at | TIMESTAMP | Optional expiry |
| last_used_at | TIMESTAMP | Last successful use |
| created_at | TIMESTAMP | Creation timestamp |
| revoked_at | TIMESTAMP | Revocation timestamp |

### Suggested SQL

```sql
CREATE TABLE website_api_credentials (
    id BIGINT GENERATED BY DEFAULT AS IDENTITY PRIMARY KEY,

    website_id BIGINT NOT NULL,

    api_key_id VARCHAR(100) NOT NULL UNIQUE,

    secret_hash VARCHAR(255) NOT NULL,

    credential_name VARCHAR(100) NOT NULL,

    status VARCHAR(30) NOT NULL DEFAULT 'ACTIVE',

    expires_at TIMESTAMP,

    last_used_at TIMESTAMP,

    created_at TIMESTAMP NOT NULL,

    revoked_at TIMESTAMP,

    CONSTRAINT fk_api_credential_website
        FOREIGN KEY (website_id)
        REFERENCES websites(id)
);

CREATE INDEX idx_api_credential_website
ON website_api_credentials(website_id);

CREATE INDEX idx_api_credential_status
ON website_api_credentials(status);
```

## 6.4 Enum

```java
public enum ApiCredentialStatus {
    ACTIVE,
    REVOKED,
    EXPIRED
}
```

## 6.5 Entity properties

### WebsiteApiCredential

| Property | Java Type | Purpose |
|---|---|---|
| id | Long | Credential record ID |
| website | Website | Associated website |
| apiKeyId | String | Public identifier |
| secretHash | String | Hashed secret |
| credentialName | String | Credential label |
| status | ApiCredentialStatus | Current status |
| expiresAt | LocalDateTime | Optional expiration |
| lastUsedAt | LocalDateTime | Last successful usage |
| createdAt | LocalDateTime | Creation time |
| revokedAt | LocalDateTime | Revocation time |

## 6.6 API Credential APIs

Base URL:

```text
/api/v1/websites/{websiteId}/api-credentials
```

### API 1 — Generate API credential

```http
POST /api/v1/websites/{websiteId}/api-credentials
```

Request:

```json
{
  "credentialName": "Production API",
  "expiresAt": "2027-12-09T00:00:00"
}
```

Response:

```json
{
  "credential": {
    "id": 801,
    "websiteId": 101,
    "apiKeyId": "wpk_a83f91",
    "credentialName": "Production API",
    "status": "ACTIVE",
    "expiresAt": "2027-12-09T00:00:00",
    "lastUsedAt": null,
    "createdAt": "2026-12-09T12:00:00"
  },
  "secret": "generated-secret-value"
}
```

Important:

- Show the secret only once.
- Never include the secret hash in the response.
- Never log the raw secret.
- Do not allow a second GET request to retrieve the secret.
- If the user loses the secret, generate a new credential or rotate it.

### API 2 — List website API credentials

```http
GET /api/v1/websites/{websiteId}/api-credentials
```

Response:

```json
{
  "content": [
    {
      "id": 801,
      "websiteId": 101,
      "apiKeyId": "wpk_a83f91",
      "credentialName": "Production API",
      "status": "ACTIVE",
      "expiresAt": "2027-12-09T00:00:00",
      "lastUsedAt": "2026-12-09T12:30:00"
    },
    {
      "id": 802,
      "websiteId": 101,
      "apiKeyId": "wpk_c19d42",
      "credentialName": "Development API",
      "status": "ACTIVE",
      "expiresAt": null,
      "lastUsedAt": null
    }
  ],
  "totalElements": 2
}
```

### API 3 — Get credential details

```http
GET /api/v1/websites/{websiteId}/api-credentials/{credentialId}
```

Response:

```json
{
  "id": 801,
  "websiteId": 101,
  "apiKeyId": "wpk_a83f91",
  "credentialName": "Production API",
  "status": "ACTIVE",
  "expiresAt": "2027-12-09T00:00:00",
  "lastUsedAt": "2026-12-09T12:30:00"
}
```

### API 4 — Revoke credential

```http
DELETE /api/v1/websites/{websiteId}/api-credentials/{credentialId}
```

Response:

```json
{
  "message": "API credential revoked successfully"
}
```

The database record should remain for audit purposes.

### API 5 — Rotate credential

```http
POST /api/v1/websites/{websiteId}/api-credentials/{credentialId}/rotate
```

Response:

```json
{
  "credential": {
    "id": 803,
    "websiteId": 101,
    "apiKeyId": "wpk_newidentifier",
    "credentialName": "Production API",
    "status": "ACTIVE"
  },
  "secret": "new-generated-secret-value"
}
```

Rotation should create a new credential and revoke or schedule revocation of the previous one. If you support a grace period, define its exact duration and behaviour.

## 6.7 Credential authentication flow

Example external API request:

```http
POST /api/v1/external/leads
X-API-Key: wpk_a83f91
X-API-Secret: generated-secret-value
Content-Type: application/json
```

Backend process:

```text
Incoming Request
      |
      v
Read API Key ID
      |
      v
Find Credential
      |
      v
Check Credential Status
      |
      v
Check Expiration
      |
      v
Compare Supplied Secret with Stored Hash
      |
      v
Find Associated Website
      |
      v
Check Website Status
      |
      v
Check Subscription and API Usage Limits
      |
      v
Check API Permission
      |
      v
Process Request
      |
      v
Record API Usage
```

Important security requirements:

- Use HTTPS.
- Hash secrets with a suitable password-hashing algorithm, such as BCrypt or Argon2.
- Never store raw API secrets.
- Apply rate limiting.
- Avoid logging API secrets.
- Do not return detailed credential-validation failures to unauthenticated clients.
- Check website status and subscription entitlements.
- Use constant-time comparison where implementing custom secret comparison.
- Consider credential scopes and allowed IP addresses.
- Update `last_used_at` without writing to the database on every request if request volume is high; use a buffered or periodic update strategy.

---

# 7. Database Relationship Overview

```text
website_owners
      |
      | 1
      |
      | Many
      v
   websites
      ^
      |
      | Many
      |
website_developers
   (original creator)


websites
   |
   |-- website_members
   |
   |-- website_invitations
   |
   |-- website_api_credentials
   |
   |-- website_subscriptions
   |
   |-- website_usage_records
   |
   |-- website_ownership_history
```

## 7.1 Relationship summary

| Parent | Child | Relationship |
|---|---|---|
| WebsiteOwner | Website | One-to-Many, optional current owner |
| WebsiteDeveloper | Website | One-to-Many, original creator |
| Website | WebsiteMember | One-to-Many |
| Website | WebsiteInvitation | One-to-Many |
| Website | WebsiteApiCredential | One-to-Many |
| Website | WebsiteSubscription | One-to-Many |
| WebsiteSubscription | WebsiteUsageRecord | One-to-Many |

Use `ManyToOne` on the child entities and `OneToMany` only where navigation is actually required. Avoid unnecessary bidirectional relationships.

## 7.2 Deletion strategy

| Record | Recommended Deletion Strategy |
|---|---|
| Website | Soft delete |
| Website Member | Mark REMOVED |
| Website Invitation | Mark CANCELLED or EXPIRED |
| API Credential | Mark REVOKED |
| Ownership History | Preserve |
| Subscription | Preserve history |
| Usage Records | Preserve financial/audit records |

Do not use `CascadeType.REMOVE` from Website to its financial or security records.

---

# 8. Security and Authorization

The four packages must work with the platform's existing account authentication and role/permission architecture.

## 8.1 Account types

| Account | Website access |
|---|---|
| Platform Owner | Global administrative access |
| Website Owner | Own websites |
| Website Developer | Websites they created or were assigned to |
| Website Member | Websites where active membership exists |

## 8.2 Access checks

Every website-specific API must verify:

1. Does the website exist?
2. Is the authenticated account enabled?
3. Is the account the current owner?
4. If not, is the account an active website member?
5. Does the member have the required permission?
6. Is the website suspended or deleted?
7. Does the account's subscription allow the requested action?

Do not rely only on a website ID appearing in a URL.

## 8.3 Example authorization rules

| Operation | Owner | Admin | Developer | Editor | Viewer |
|---|---|---|---|---|---|
| View website | Yes | Yes | Yes | Yes | Yes |
| Update website | Yes | Yes | Configurable | Limited | No |
| View members | Yes | Yes | Configurable | No | No |
| Invite members | Yes | Yes | Configurable | No | No |
| Change member role | Yes | Yes | No | No | No |
| Manage API credentials | Yes | Yes | Configurable | No | No |
| Transfer ownership | Yes | No | No | No | No |
| Delete website | Yes | No | No | No | No |

The final decision should be enforced by your database-backed permission service.

---

# 9. Validation and Error Handling

Use Bean Validation on request DTOs.

Examples:

- Website name must not be blank.
- Domain must have a valid format.
- Email must be valid.
- Invitation role must be allowed.
- Expiration must be in the future.
- API credential name must not be blank.
- New owner must exist and be eligible.
- Member account must exist in its declared account table.

## 9.1 Recommended common error response

```json
{
  "timestamp": "2026-12-09T12:00:00",
  "status": 409,
  "error": "CONFLICT",
  "message": "Domain is already registered",
  "path": "/api/v1/websites"
}
```

Recommended error codes:

| Code | Meaning |
|---|---|
| WEBSITE_NOT_FOUND | Website does not exist |
| WEBSITE_ACCESS_DENIED | Account has no website access |
| WEBSITE_DOMAIN_EXISTS | Domain already registered |
| WEBSITE_OWNER_NOT_FOUND | Owner account does not exist |
| MEMBER_NOT_FOUND | Membership does not exist |
| MEMBER_ALREADY_EXISTS | Account already belongs to website |
| MEMBER_ACCOUNT_NOT_FOUND | Account does not exist |
| INVITATION_NOT_FOUND | Invitation does not exist |
| INVITATION_EXPIRED | Invitation expired |
| INVITATION_ALREADY_USED | Invitation was already accepted or rejected |
| INVITATION_EMAIL_MISMATCH | Email does not match |
| CREDENTIAL_NOT_FOUND | Credential does not exist |
| CREDENTIAL_REVOKED | Credential is revoked |
| CREDENTIAL_EXPIRED | Credential has expired |
| INVALID_API_CREDENTIAL | API key or secret is invalid |
| WEBSITE_SUSPENDED | Website is suspended |
| SUBSCRIPTION_LIMIT_EXCEEDED | Subscription limit exceeded |

Use a common exception handler with structured error responses rather than returning generic `RuntimeException` messages from production services.

---

# 10. Failure Scenarios and Root Causes

## 10.1 Website failures

| Failure | Possible Cause | Prevention |
|---|---|---|
| Duplicate domain | Domain already belongs to another website | Unique DB constraint |
| Owner not found | Invalid owner ID | Validate owner repository |
| Developer not found | Invalid creator ID | Validate developer repository |
| Website creation fails | Database constraint or transaction error | Transaction and validation |
| Wrong owner assigned | Client-supplied owner ID trusted | Derive identity from principal |
| Website inaccessible after transfer | Old membership removed unexpectedly | Keep ownership and membership separate |
| Website deleted accidentally | Physical deletion | Soft delete |
| Website limit exceeded | Developer plan limit reached | Subscription entitlement check |

## 10.2 Member failures

| Failure | Possible Cause | Prevention |
|---|---|---|
| Duplicate member | Same account added twice | Unique constraint |
| Wrong account resolved | Incorrect account type | Validate account table |
| Unauthorized access | Membership check missing | Central website authorization service |
| Last admin removed | No protection against removing final admin | Enforce last-admin rule transactionally |
| Developer accesses every website | Creator ID treated as global access | Require active membership or explicit permission |
| Removed member still accesses APIs | Cached or stale authorization | Recheck membership and invalidate caches |

## 10.3 Invitation failures

| Failure | Possible Cause | Prevention |
|---|---|---|
| Token invalid | Wrong or malformed token | Secure token generation and hash lookup |
| Invitation expired | Expiration time passed | Expiration check |
| Invitation accepted twice | Concurrent requests | Lock invitation row and use transaction |
| Wrong person accepts | Email not verified or mismatch | Verify authenticated email |
| Member not created | Transaction or account validation failure | Atomic transaction |
| Email not delivered | Email service failure | Delivery tracking and retry |
| Old link works after resend | Previous token not invalidated | Rotate token hash |
| Invitation spam | Unlimited invitation requests | Rate limits and quotas |

## 10.4 API credential failures

| Failure | Possible Cause | Prevention |
|---|---|---|
| Invalid API key | Unknown key ID | Return generic authentication error |
| Invalid secret | Secret mismatch | PasswordEncoder verification |
| Credential revoked | Admin revoked key | Check status on every authentication |
| Credential expired | Expiration passed | Expiry validation |
| Wrong website accessed | Website context not enforced | Bind credential to website |
| API secret leaked | Secret logged or exposed | Secret redaction |
| High DB write load | Updating last_used_at per request | Buffered usage tracking |
| Unauthorized API access | Missing scopes or permissions | Credential scopes and authorization |
| Excessive API calls | No rate limit | Rate limiter and subscription meter |

---

# 11. Integration with Subscription and Discount Modules

These four packages are important dependencies for the subscription system.

## 11.1 Website subscription

Each website should have its own website subscription.

```text
Website 101
   |
   |-- Website Subscription
           |
           |-- Plan
           |-- API Call Allowance
           |-- Service Execution Allowance
           |-- Overage Charges
           |-- Discount Usage
```

The subscription must reference the website, not merely the website owner.

## 11.2 API usage metering

When a website API credential is used successfully:

1. Resolve the API credential.
2. Resolve the website.
3. Check website status.
4. Check active subscription.
5. Check API feature entitlement.
6. Check quota and overage rules.
7. Execute the API operation.
8. Record usage.

Do not count an unsuccessful authentication attempt as billable API usage.

Define explicitly which successful requests count as billable. Internal health checks, platform administration requests and retry requests may need separate rules.

## 11.3 Service execution metering

Some services may be billed separately from API calls.

Examples:

- AI chat execution.
- PDF export.
- Email delivery.
- Document processing.
- External integration execution.

The service should record a usage event with:

- Website ID.
- Subscription ID.
- Metric type.
- Resource code.
- Quantity.
- Timestamp.
- Request or idempotency reference.

This prevents charging the same operation multiple times after retries.

## 11.4 Developer subscription

Developer subscriptions should be associated with the developer account.

Possible entitlements:

- Maximum websites created.
- Maximum active websites managed.
- Maximum team members.
- Storage capacity.
- Number of API credentials, if applicable.

Do not mix developer account limits with website owner API usage.

---

# 12. Future Implementation Improvements

## Phase 1 — Core website management

- [ ] Website entity and repository.
- [ ] Website creation.
- [ ] Website update.
- [ ] Website listing.
- [ ] Current owner relationship.
- [ ] Original developer relationship.
- [ ] Ownership transfer.
- [ ] Soft deletion.
- [ ] Domain uniqueness.
- [ ] Website status management.

## Phase 2 — Membership management

- [ ] Website member entity.
- [ ] Account type validation.
- [ ] Add member.
- [ ] List members.
- [ ] Change member role.
- [ ] Remove member.
- [ ] My website memberships.
- [ ] Prevent last-admin removal.
- [ ] Connect to role and permission services.

## Phase 3 — Invitation management

- [ ] Invitation creation.
- [ ] Secure invitation token.
- [ ] Token hashing.
- [ ] Email integration.
- [ ] Accept invitation.
- [ ] Reject invitation.
- [ ] Cancel invitation.
- [ ] Resend invitation.
- [ ] Expiration scheduler.
- [ ] Invitation audit history.
- [ ] Ownership transfer invitation flow.

## Phase 4 — API credential management

- [ ] API key generation.
- [ ] Secret generation.
- [ ] Secret hashing.
- [ ] One-time secret display.
- [ ] Credential listing.
- [ ] Credential revocation.
- [ ] Credential rotation.
- [ ] Credential expiration.
- [ ] API authentication filter.
- [ ] Website binding.
- [ ] Credential scopes.
- [ ] Rate limiting.

## Phase 5 — Commercial integration

- [ ] Website subscription lookup.
- [ ] Developer subscription lookup.
- [ ] API quota enforcement.
- [ ] Service execution metering.
- [ ] Usage aggregation.
- [ ] Overage calculation.
- [ ] Discount application.
- [ ] Usage alerts.
- [ ] Billing history.

## Phase 6 — Enterprise improvements

- [ ] Website ownership history.
- [ ] Full audit log.
- [ ] Custom website domains.
- [ ] Domain verification.
- [ ] Website suspension workflows.
- [ ] IP allowlists.
- [ ] API credential scopes.
- [ ] API request analytics.
- [ ] Bulk invitation support.
- [ ] Team activity log.
- [ ] Multi-region support.
- [ ] Credential rotation policies.
- [ ] Data retention policies.

---

# 13. Important Technical Decisions Before Production

## 13.1 Polymorphic account references

Current membership and invitation entities use:

```text
account_type
account_id
```

This supports multiple account tables, but it does not provide a standard foreign key to all of them.

Two approaches are available:

**Approach A — Keep separate account tables**

- Keep `USER`, `WEBSITE_OWNER`, `WEBSITE_DEVELOPER`.
- Validate the appropriate repository based on account type.
- Use a shared account-resolution service.
- Maintain clear account type information in the JWT.

**Approach B — Introduce a shared accounts table**

```text
accounts
   |
   |-- website_owner_profiles
   |
   |-- developer_profiles
   |
   |-- user_profiles
```

All membership records then reference `accounts.id`.

This provides stronger relational integrity but requires a broader authentication and account architecture change.

For the current implementation, Approach A is compatible with the existing separate account tables.

## 13.2 Ownership transfer should have its own workflow

Do not implement ownership transfer as a simple update to `owner_id` without recording history.

Recommended future entity:

`WebsiteOwnershipHistory`

| Property | Type |
|---|---|
| id | Long |
| websiteId | Long |
| previousOwnerId | Long |
| newOwnerId | Long |
| transferredByAccountType | Enum |
| transferredByAccountId | Long |
| transferReason | String |
| transferredAt | LocalDateTime |

## 13.3 API secret storage

The API secret is a credential, not an ordinary database field.

Requirements:

- Generate using `SecureRandom`.
- Store only a one-way hash.
- Display only at creation or rotation.
- Never log the raw secret.
- Revoke compromised credentials.
- Consider a pepper stored outside the database.
- Consider Argon2 or BCrypt depending on throughput and security requirements.

For high-volume API authentication, benchmark the hashing approach and consider a dedicated credential verification design. Do not replace one-way hashing with plain SHA-256 merely for speed.

## 13.4 Invitation transaction safety

Invitation acceptance must be transactional.

The following operations must succeed or fail together:

```text
Validate Invitation
       |
       v
Validate Account
       |
       v
Check Existing Membership
       |
       v
Create Website Member
       |
       v
Mark Invitation ACCEPTED
       |
       v
Commit Transaction
```

Use row locking to prevent two concurrent requests from accepting the same invitation.

## 13.5 Domain verification

A domain string supplied during website creation does not prove ownership.

Future domain verification should include:

- DNS TXT record verification.
- HTTP file verification.
- Domain verification status.
- Verification timestamp.
- Re-verification after domain changes.

Suggested additional fields:

```text
domain_verification_status
domain_verified_at
verification_token_hash
```

Do not allow unverified domains to be treated as verified production domains.

---

# 14. Recommended Postman Testing Sequence

Use this sequence to test the modules.

## Step 1 — Create a website

```http
POST /api/v1/websites
```

Save the returned website ID.

## Step 2 — Get website details

```http
GET /api/v1/websites/{websiteId}
```

Verify the owner and original developer.

## Step 3 — Create an invitation

```http
POST /api/v1/websites/{websiteId}/invitations
```

Use an email belonging to a test account.

## Step 4 — Accept the invitation

```http
POST /api/v1/website-invitations/accept
```

Verify that the invitation becomes `ACCEPTED`.

## Step 5 — List members

```http
GET /api/v1/websites/{websiteId}/members
```

Verify the accepted account is present.

## Step 6 — Update member role

```http
PATCH /api/v1/websites/{websiteId}/members/{memberId}/role
```

Verify the role changes.

## Step 7 — Create API credential

```http
POST /api/v1/websites/{websiteId}/api-credentials
```

Save the API key ID and secret securely in your test environment.

## Step 8 — Authenticate an external API request

Use the API key ID and secret in the API authentication headers.

Verify that the credential resolves to the correct website.

## Step 9 — Revoke the credential

```http
DELETE /api/v1/websites/{websiteId}/api-credentials/{credentialId}
```

Verify that subsequent authentication attempts fail.

## Step 10 — Transfer ownership

```http
POST /api/v1/websites/{websiteId}/ownership-transfer
```

Verify that:

- The current owner changes.
- The original developer remains unchanged.
- Membership is handled independently.
- Subscription history remains attached to the website.

---

# 15. Final Architecture Summary

| Package | Main Responsibility | Main Database Table |
|---|---|---|
| website | Website record and ownership | websites |
| website_member | Registered accounts with website access | website_members |
| website_invitation | Pending and completed invitations | website_invitations |
| website_api_credential | Website API key and secret management | website_api_credentials |

## Core design principles

1. Every website is an independent tenant.
2. Current ownership and original developer are separate.
3. A developer can manage multiple websites only with the required access.
4. A website owner can manage multiple websites.
5. Membership is independent of ownership.
6. Invitations create membership only after successful acceptance.
7. API credentials belong to one website.
8. API secrets are never stored in plaintext.
9. Website deletion must preserve important history.
10. Website subscriptions and usage are associated with the website.
11. Detailed authorization is handled by the role and permission module.
12. Every website-specific operation must verify tenant access.

**Implementation priority:** Complete the Website module first, then Member management, Invitation acceptance and finally API credential authentication. Connect subscription usage metering after the website API authentication flow is working.

**Document status:** Architecture and API specification. The SQL and endpoint examples describe the intended design; they do not mean every endpoint, security check, migration or integration has already been implemented.