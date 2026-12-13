# JWT EUWEB — Website Developer & Website Owner Documentation

**Document type:** Backend API, Business Logic, Database Design & Scalability  
**Status:** Proposed system specification  
**Backend:** Java, Spring Boot, Spring Data JPA  
**Database:** MySQL / MariaDB / PostgreSQL  
**Architecture:** Modular Monolith, Multi-Tenant SaaS

---

# Table of Contents

1. System Overview
2. Account Types and Responsibilities
3. Current Database Design
4. Website Developer Module
5. Website Owner Module
6. Developer and Owner Relationship
7. API Specifications
8. Business Logic
9. Future Website Management Architecture
10. Ownership Transfer
11. Invitations and Membership
12. Roles and Permissions
13. Subscription Architecture
14. Database Scalability and Optimization
15. Security Considerations
16. Potential Problems and Solutions
17. Future Architecture Improvements
18. Recommended Development Roadmap

---

# 1. System Overview

JWT EUWEB is designed as a multi-tenant website management platform.

The platform must support different types of accounts that interact with websites independently.

The system should allow:

- Platform owners to manage the complete platform.
- Website developers to create and manage multiple websites.
- Website owners to independently register and manage their accounts.
- Website owners to invite developers to work on their websites.
- Developers to create websites and transfer ownership to clients.
- Website owners to invite other users as website owners or administrators.
- Each website to maintain its own users, roles, permissions, and subscription.

The architecture must support future features without requiring major database restructuring.

## 1.1 Main Account Types

| Account Type | Responsibility |
|---|---|
| Platform Owner | Controls the global platform |
| Website Developer | Creates and manages websites |
| Website Owner | Owns and manages one or more websites |
| Website Admin | Manages an assigned website |
| Website User | Accesses permitted website features |

## 1.2 Important Architectural Rule

A developer and a website owner are different account types.

A developer is responsible for technical work.

A website owner is responsible for business ownership and website administration.

A developer creating a website does not automatically become its permanent owner.

The system must distinguish:

- Who created the website.
- Who currently owns the website.
- Who has permission to manage the website.
- Who is paying for the website subscription.

These responsibilities must not be combined into one database relationship.

---

# 2. Account Types and Responsibilities

## 2.1 Platform Owner

The platform owner has global authority.

Responsibilities:

- Create and manage website developer accounts.
- View website owner accounts.
- Manage website subscriptions and plans.
- Manage developer subscriptions.
- Manage discount codes.
- Monitor websites.
- Suspend accounts when necessary.
- Manage global platform settings.

The platform owner should not be represented as the owner of every website.

## 2.2 Website Developer

A website developer is a technical account.

Responsibilities:

- Register or receive an account created by the platform owner.
- Log in to the developer dashboard.
- Create multiple websites.
- Configure website settings.
- Manage assigned websites.
- Invite clients to become website owners.
- Transfer website ownership.
- Work on websites assigned by website owners.
- View websites they are authorized to access.

A developer may work with multiple clients and websites.

Example:

Developer A creates:

- Website 1 — Client A
- Website 2 — Client B
- Website 3 — Client C

The developer may remain a technical collaborator after ownership transfers, but only if the new owner grants access.

## 2.3 Website Owner

A website owner is a person or business that owns a website.

Responsibilities:

- Register independently.
- Manage account information.
- Create or receive ownership of websites.
- Manage website subscriptions.
- Invite developers.
- Invite website administrators.
- Assign roles and permissions.
- Transfer website ownership when supported.
- Manage website settings and business information.

A website owner must not need a developer invitation to register.

One website owner can own multiple websites.

Example:

Owner A owns:

- Business Website 1
- Business Website 2
- Business Website 3

Each website may have its own subscription and users.

---

# 3. Current Database Design

The current design uses separate account tables.

This is suitable for the initial implementation because the account types have different responsibilities and lifecycle rules.

## 3.1 Website Developer Table

Suggested table name:

`website_developers`

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| name | VARCHAR(150) | Developer name |
| email | VARCHAR(255) | Unique email |
| password | VARCHAR(255) | Encoded password |
| created_by_platform_owner_id | BIGINT | Platform owner who created the account |
| status | VARCHAR(30) | ACTIVE, INACTIVE, SUSPENDED, PENDING |
| email_verified | BOOLEAN | Email verification status |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update |

### Important

If `createdByOwnerId` currently refers to the platform owner, rename it to:

`createdByPlatformOwnerId`

Do not confuse a platform owner with a website owner.

The developer's creator and the website's current owner are separate concepts.

## 3.2 Website Owner Table

Suggested table name:

`website_owners`

| Column | Type | Description |
|---|---|---|
| id | BIGINT | Primary key |
| name | VARCHAR(150) | Owner name |
| email | VARCHAR(255) | Unique email |
| password | VARCHAR(255) | Encoded password |
| enabled | BOOLEAN | Account enabled status |
| email_verified | BOOLEAN | Email verification status |
| created_at | TIMESTAMP | Creation time |
| updated_at | TIMESTAMP | Last update |

A website owner must be able to register independently.

The owner account should not require a developer ID.

## 3.3 Database Indexes

## Table of Contents

4. [Website Developer Module](#4-website-developer-module)
    - [Developer Account Lifecycle](#41-developer-account-lifecycle)
    - [Developer Status](#42-developer-status)
    - [Developer APIs](#43-developer-apis)
    - [Create Developer](#44-create-developer)
    - [Get All Developers](#45-get-all-developers)
    - [Get Developer By ID](#46-get-developer-by-id)
    - [Update Developer](#47-update-developer)
    - [Change Developer Status](#48-change-developer-status)
    - [Delete Developer](#49-delete-developer)

5. [Website Owner Module](#5-website-owner-module)
    - [Owner Account Lifecycle](#51-owner-account-lifecycle)
    - [Owner APIs](#52-owner-apis)
    - [Owner Registration](#53-owner-registration)
    - [Get All Owners](#54-get-all-owners)
    - [Get Owner By ID](#55-get-owner-by-id)
    - [Update Owner](#56-update-owner)
    - [Change Owner Status](#57-change-owner-status)

6. [Developer and Owner Relationship](#6-developer-and-owner-relationship)

7. [API Specifications for Future Website Management](#7-api-specifications-for-future-website-management)
    - [Developer Creates Website](#71-developer-creates-website)
    - [Owner Creates Website](#72-owner-creates-website)
    - [List Websites for Developer](#73-list-websites-for-developer)
    - [List Websites for Owner](#74-list-websites-for-owner)

8. [Business Logic and Validation Rules](#8-business-logic-and-validation-rules)

9. [Future Website Membership Architecture](#9-future-website-membership-architecture)

10. [Ownership Transfer](#10-ownership-transfer)

11. [Invitations and Membership](#11-invitations-and-membership)

12. [Roles and Permissions](#12-roles-and-permissions)

13. [Subscription Architecture](#13-subscription-architecture)

14. [Database Scalability and Optimization](#14-database-scalability-and-optimization)

15. [Security Considerations](#15-security-considerations)

16. [Potential Problems and Solutions](#16-potential-problems-and-solutions)

17. [Future Database Architecture](#17-future-database-architecture)

18. [Recommended Development Roadmap](#18-recommended-development-roadmap)

Recommended indexes:

# 4. Website Developer Module

## 4.1 Developer Account Lifecycle

A Website Developer is a technical account responsible for creating and managing websites.

The expected lifecycle is:

1. Platform Owner creates a developer account.
2. Developer receives an invitation or registration link.
3. Developer completes registration if required.
4. Developer verifies their email.
5. Developer account becomes active.
6. Developer logs in to the developer dashboard.
7. Developer creates websites or accepts website assignments.
8. Developer manages websites based on assigned permissions.
9. Developer can be suspended or deactivated by the Platform Owner.

### Important Rules

- A developer can create multiple websites.
- A developer does not automatically own every website they create.
- A developer can manage websites owned by different clients.
- A developer can receive access to websites created by other developers.
- A developer must not access a website without valid authorization.
- Deactivating a developer must not delete their websites.
- Website ownership must remain independent of developer account status.

Status	Meaning
PENDING	Account created but not activated
ACTIVE	Developer can access authorized features
INACTIVE	Developer account disabled
SUSPENDED	Developer temporarily blocked

A developer should be allowed to access protected features only when their account is active.
4.3 Developer APIs
Base URL:

/api/v1/website-developers
Method	Endpoint	Purpose
POST	/	Create developer
GET	/	List developers
GET	/{id}	Get developer by ID
PUT	/{id}	Update developer
PATCH	/{id}/status	Change developer status
DELETE	/{id}	Soft deactivate developer
GET	/{id}/websites	List developer websites
GET	/{id}/subscription	Get developer subscription
GET	/{id}/activity	View developer activity

The last three endpoints are future features.
4.4 Create Developer
Endpoint
POST /api/v1/website-developers
Request
{
"name": "Rahul Sharma",
"email": "rahul@example.com",
"password": "StrongPassword123"
}


If the platform owner ID is temporarily accepted during development:
{
"name": "Rahul Sharma",
"email": "rahul@example.com",
"password": "StrongPassword123",
"createdByPlatformOwnerId": 1
}


Response
{
"id": 101,
"name": "Rahul Sharma",
"email": "rahul@example.com",
"status": "PENDING",
"emailVerified": false,
"createdAt": "2026-12-09T10:30:00"
}


Business Logic
1. Validate all required fields.
2. Check whether the email already exists in the developer table.
3. Encode the password using PasswordEncoder.
4. Set the initial status to PENDING.
5. Set emailVerified to false.
6. Save the developer account.
7. Send an invitation or verification email.
8. Return the response DTO.
   Validation
- Name must not be empty.
- Email must have a valid format.
- Password must satisfy password policy.
- Email must be unique within the developer account table.
- Password must never be returned in the response.
  Future Improvements
- Obtain creator ID from the authenticated Platform Owner.
- Add invitation expiry.
- Add email verification.
- Add account activation.
- Add developer subscription validation.
- Add account creation audit logs.
  4.5 Get All Developers
  Endpoint
  GET /api/v1/website-developers
  Response
  [
  {
  "id": 101,
  "name": "Rahul Sharma",
  "email": "rahul@example.com",
  "status": "ACTIVE",
  "emailVerified": true
  },
  {
  "id": 102,
  "name": "Amit Kumar",
  "email": "amit@example.com",
  "status": "PENDING",
  "emailVerified": false
  }
  ]


Business Logic
1. Retrieve developer records.
2. Convert entities to response DTOs.
3. Exclude password fields.
4. Return the developer list.
   Future Pagination
   Use:

GET /api/v1/website-developers?page=0&size=20&sort=createdAt,desc

Example response:
{
"content": [
{
"id": 101,
"name": "Rahul Sharma",
"email": "rahul@example.com",
"status": "ACTIVE"
}
],
"page": 0,
"size": 20,
"totalElements": 120,
"totalPages": 6,
"last": false
}


Avoid loading every developer into application memory.
4.6 Get Developer By ID
Endpoint
GET /api/v1/website-developers/101
Response
{
"id": 101,
"name": "Rahul Sharma",
"email": "rahul@example.com",
"status": "ACTIVE",
"emailVerified": true,
"createdAt": "2026-12-09T10:30:00",
"updatedAt": "2026-12-09T10:30:00"
}


Business Logic
1. Find developer using ID.
2. If developer does not exist, return not found.
3. Convert entity to DTO.
4. Return developer information.
   4.7 Update Developer
   Endpoint
   PUT /api/v1/website-developers/101
   Request
   {
   "name": "Rahul Sharma Updated",
   "email": "rahul.updated@example.com"
   }


Response
{
"id": 101,
"name": "Rahul Sharma Updated",
"email": "rahul.updated@example.com",
"status": "ACTIVE"
}


Business Logic
1. Find developer.
2. Validate the updated fields.
3. Check whether the new email is already registered.
4. Update permitted profile fields.
5. Save updated developer.
6. Return updated DTO.
   Important Rules
- Do not update creator information through a profile update.
- Do not change account status through this endpoint.
- Email changes should require verification.
- Password changes should use a separate endpoint.
  4.8 Change Developer Status
  Endpoint
  PATCH /api/v1/website-developers/101/status
  Request
  {
  "status": "SUSPENDED"
  }


Response
{
"id": 101,
"status": "SUSPENDED",
"message": "Developer status updated successfully"
}


Business Logic
When a developer is suspended:
1. Prevent new website creation.
2. Prevent new website assignments.
3. Prevent access to protected developer operations.
4. Preserve existing websites.
5. Preserve website ownership.
6. Preserve historical records.
7. Allow authorized administrators to review or reassign their websites.
   A developer suspension must not automatically suspend client websites.
   4.9 Delete Developer
   Endpoint
   DELETE /api/v1/website-developers/101
   Response
   {
   "message": "Developer account deactivated successfully"
   }


Business Logic
Use soft deactivation instead of physical deletion.
- Set status to INACTIVE.
- Preserve historical records.
- Preserve website references.
- Preserve subscription history.
- Preserve audit logs.
  Physical deletion should only be considered through a controlled data-retention process.

5. Website Owner Module
   5.1 Owner Account Lifecycle
   A Website Owner is the person or business that owns one or more websites.

The owner must be able to register independently.

Expected flow:
1. User visits the platform.
2. User selects Website Owner registration.
3. User submits name, email, and password.
4. System validates the request.
5. System checks duplicate email in the owner table.
6. System encodes the password.
7. System creates the owner account.
8. System sends email verification.
9. Owner verifies email.
10. Owner logs in.
11. Owner creates a website or receives website ownership.
12. Owner can invite developers and administrators.
    Important Rules
- Owner registration must not require a developer ID.
- Owner registration must not require an existing website.
- Owner registration must not require a platform owner invitation.
- Owner can own multiple websites.
- Owner can invite multiple developers.
- Owner can manage each website independently.
  5.2 Owner APIs
  Base URL:

/api/v1/website-owners
Method	Endpoint	Purpose
POST	/register	Register website owner
GET	/	List owners
GET	/{id}	Get owner by ID
PUT	/{id}	Update owner
PATCH	/{id}/status	Enable or disable owner
DELETE	/{id}	Soft deactivate owner
GET	/{id}/websites	List owned websites
GET	/{id}/subscriptions	List website subscriptions
GET	/{id}/invitations	List invitations

The last three endpoints are future features.
5.3 Owner Registration
Endpoint
POST /api/v1/website-owners/register
Request
{
"name": "ABC Business",
"email": "owner@abc.com",
"password": "StrongPassword123"
}


Response
{
"id": 501,
"name": "ABC Business",
"email": "owner@abc.com",
"enabled": true,
"emailVerified": false,
"createdAt": "2026-12-09T11:00:00"
}


Business Logic
1. Validate the request.
2. Check whether the email exists in website_owners.
3. Encode password.
4. Create owner account.
5. Set enabled = true.
6. Set emailVerified = false.
7. Save owner.
8. Send verification email.
9. Return response DTO.
   Future Improvements
- Email verification.
- OTP login.
- Password reset.
- Owner profile management.
- Business profile information.
- Owner subscription management.
  5.4 Get All Owners
  Endpoint
  GET /api/v1/website-owners
  Response
  [
  {
  "id": 501,
  "name": "ABC Business",
  "email": "owner@abc.com",
  "enabled": true,
  "emailVerified": true
  },
  {
  "id": 502,
  "name": "XYZ Company",
  "email": "admin@xyz.com",
  "enabled": true,
  "emailVerified": false
  }
  ]


Business Logic
1. Retrieve owner records.
2. Convert entities to DTOs.
3. Exclude password fields.
4. Return owner list.
   Future Improvements
- Pagination.
- Search by name.
- Search by email.
- Filter by enabled status.
- Filter by verification status.
- Sort by registration date.
  5.5 Get Owner By ID
  Endpoint
  GET /api/v1/website-owners/501
  Response
  {
  "id": 501,
  "name": "ABC Business",
  "email": "owner@abc.com",
  "enabled": true,
  "emailVerified": true,
  "createdAt": "2026-12-09T11:00:00",
  "updatedAt": "2026-12-09T11:00:00"
  }


Business Logic
1. Find owner by ID.
2. If owner does not exist, return not found.
3. Convert entity to DTO.
4. Return owner information.
   5.6 Update Owner
   Endpoint
   PUT /api/v1/website-owners/501
   Request
   {
   "name": "ABC Business Private Limited",
   "email": "contact@abc.com"
   }


Response
{
"id": 501,
"name": "ABC Business Private Limited",
"email": "contact@abc.com",
"enabled": true
}


Business Logic
1. Find owner.
2. Validate updated fields.
3. Check email duplication.
4. Update allowed profile fields.
5. Save owner.
6. Return updated DTO.
   Important Rules
- Do not update owner ID.
- Do not change account status through profile update.
- Do not allow direct website ownership modification through profile update.
- Email changes should require verification.
  5.7 Change Owner Status
  Endpoint
  PATCH /api/v1/website-owners/501/status
  Request
  {
  "enabled": false
  }


Response
{
"id": 501,
"enabled": false,
"message": "Owner account status updated successfully"
}


Business Logic
When an owner is disabled:
- Prevent login and protected operations.
- Preserve websites.
- Preserve subscriptions.
- Preserve payment history.
- Preserve ownership history.
- Prevent unauthorized modifications.
- Provide an administrative recovery or ownership transfer process.
  Disabling an owner must not delete their websites.

6. Developer and Owner Relationship
   6.1 Core Relationship
   A developer and owner must not be connected through one permanent relationship.

A developer may work for multiple owners.

An owner may work with multiple developers.

The relationship should be scoped to individual websites.
Example
Developer A creates a website for Owner B.

Initially:
- Developer A creates the website.
- Developer A is recorded as the creator.
- Owner B becomes the current owner.
- Developer A may receive technical access.
  Later:
- Owner B invites Developer C.
- Developer C accepts the invitation.
- Developer C receives website access.
- Owner B removes Developer A's access if required.
  The original creator information remains unchanged.
  6.2 Important Database Distinction
  The website should store:
- created_by_developer_id
- owner_id
  These fields represent different responsibilities.
  Field	Meaning	Can Change?
  created_by_developer_id	Original creator	No
  owner_id	Current website owner	Yes, through transfer

Recommended Relationship
WebsiteDeveloper 1 ---- N Website
WebsiteOwner     1 ---- N Website


A developer can create multiple websites.

An owner can own multiple websites.
6.3 Why This Separation Is Important
Without this separation:
- Ownership transfer becomes difficult.
- Developer deactivation may affect websites incorrectly.
- Historical creator information can be lost.
- Client access becomes difficult to manage.
- Multiple developers cannot collaborate cleanly.
  The creator, owner, and assigned developer must be treated as separate concepts.

7. API Specifications for Future Website Management
   These endpoints represent the future website module.

They are not part of the basic developer and owner account CRUD module.
7.1 Developer Creates Website
Endpoint
POST /api/v1/websites
Request
{
"websiteName": "ABC Business Website",
"domain": "abc.com"
}


Response
{
"id": 1001,
"websiteName": "ABC Business Website",
"domain": "abc.com",
"createdByDeveloperId": 101,
"ownerId": null,
"status": "DRAFT"
}


Business Logic
1. Identify the authenticated developer.
2. Check developer account status.
3. Check developer subscription.
4. Check website creation quota.
5. Validate website name.
6. Validate domain.
7. Check domain uniqueness.
8. Create website.
9. Set created_by_developer_id.
10. Set owner_id to null until ownership is assigned.
11. Save website.
12. Record audit event.
    Important
    The developer ID must eventually come from the authenticated principal.

Do not trust a developer ID supplied in the request body.

If the platform requires every website to have an owner immediately, use a pending ownership workflow instead of treating the developer as the permanent owner.
7.2 Owner Creates Website
Endpoint
POST /api/v1/websites
Request
{
"websiteName": "My Business Website",
"domain": "mybusiness.com"
}


Response
{
"id": 1002,
"websiteName": "My Business Website",
"domain": "mybusiness.com",
"createdByDeveloperId": null,
"ownerId": 501,
"status": "DRAFT"
}


Business Logic
1. Identify authenticated owner.
2. Verify owner is enabled.
3. Check owner subscription or trial policy.
4. Check website quota.
5. Validate website information.
6. Create website.
7. Set owner ID from authenticated principal.
8. Save website.
9. Record audit event.
   An owner must be able to create a website without a developer.
   7.3 List Websites for Developer
   Endpoint
   GET /api/v1/developer/websites?page=0&size=20
   Response
   {
   "content": [
   {
   "id": 1001,
   "websiteName": "ABC Business Website",
   "domain": "abc.com",
   "status": "ACTIVE",
   "accessType": "CREATOR"
   },
   {
   "id": 1005,
   "websiteName": "XYZ Website",
   "domain": "xyz.com",
   "status": "ACTIVE",
   "accessType": "ASSIGNED"
   }
   ],
   "page": 0,
   "size": 20,
   "totalElements": 2,
   "totalPages": 1
   }


Business Logic
Return websites that the authenticated developer:
- Created and is still authorized to access, or
- Has been explicitly assigned to manage.
  Do not expose websites merely because the developer's ID appears in an old record.
  7.4 List Websites for Owner
  Endpoint
  GET /api/v1/owner/websites?page=0&size=20
  Response
  {
  "content": [
  {
  "id": 1002,
  "websiteName": "My Business Website",
  "domain": "mybusiness.com",
  "status": "ACTIVE"
  },
  {
  "id": 1003,
  "websiteName": "My Second Website",
  "domain": "second.com",
  "status": "DRAFT"
  }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 2,
  "totalPages": 1
  }


Business Logic
1. Identify authenticated owner.
2. Find websites where owner_id matches the authenticated owner.
3. Apply pagination.
4. Return website summary DTOs.
   Never allow the user to change the owner ID to retrieve another owner's websites.

8. Business Logic and Validation Rules
   8.1 Account Creation
- Validate email format.
- Validate password.
- Encode passwords.
- Prevent duplicate accounts.
- Use database unique constraints.
- Support email verification.
- Save account information transactionally.
- Return response DTOs.
  8.2 Account Deactivation
- Use soft deactivation.
- Preserve historical relationships.
- Prevent new operations.
- Do not cascade-delete websites.
- Preserve subscription and audit records.
  8.3 Developer Access
  A developer can access a website when:
1. They are the creator and the system policy still permits creator access, or
2. They have an active website membership.
   The recommended long-term model is explicit membership-based authorization.

Creator status alone should not permanently guarantee access.
8.4 Owner Access
The current website owner has ownership-level authority.

However, ownership and membership should remain separate database concepts.
8.5 Domain Validation
Before enabling a domain:
- Normalize domain values.
- Validate domain syntax.
- Check uniqueness.
- Support subdomains if required.
- Verify domain ownership.
- Prevent unauthorized domain reassignment.
- Maintain domain history if necessary.
  8.6 Transactions
  Use transactions when multiple records must be updated together.

Examples:
- Website creation and initial membership.
- Invitation acceptance.
- Ownership transfer.
- Subscription activation.
- Discount redemption.
  8.7 Concurrency
  Two requests may arrive at nearly the same time.

For example, two developers may attempt to claim the same domain.

The database must enforce uniqueness.

Do not rely only on application-level checks.

9. Future Website Membership Architecture
   A website may contain multiple users.

Do not store all website users in the website table.

Create a separate membership system.
9.1 Website Membership Table
Suggested table:

website_memberships
Column	Type	Description
id	BIGINT	Primary key
website_id	BIGINT	Website reference
account_type	VARCHAR	DEVELOPER, OWNER, USER
account_id	BIGINT	Account identifier
status	VARCHAR	ACTIVE, PENDING, REVOKED
joined_at	TIMESTAMP	Membership date
created_at	TIMESTAMP	Creation time

Important Database Consideration
The combination of account_type and account_id is a polymorphic relationship.

A normal foreign key cannot enforce references to several unrelated account tables.

Possible solutions:
1. Separate membership tables for each account type.
2. Introduce a shared identity/account table.
3. Use a carefully controlled application-level reference model.
   For stronger database integrity, separate membership tables or a shared identity model are preferable.
   9.2 Why Membership Is Separate
   A website may have:
- One current owner.
- Multiple developers.
- Multiple administrators.
- Multiple editors.
- Multiple ordinary users.
  Membership allows access to be granted and revoked without transferring ownership.
  9.3 Example
  Website 1001:
  Account	Type	Membership
  Owner B	OWNER	ACTIVE
  Developer A	DEVELOPER	ACTIVE
  Developer C	DEVELOPER	ACTIVE
  Staff D	USER	ACTIVE

If Developer A is removed:
- Website remains active.
- Owner B remains owner.
- Developer C retains access.
- Developer A loses access.

10. Ownership Transfer
    Ownership transfer must be a controlled workflow.

Do not simply update owner_id without validation.
10.1 Transfer Flow
1. Current owner initiates transfer.
2. System creates a transfer invitation.
3. New owner receives an invitation.
4. New owner verifies their identity.
5. New owner accepts.
6. System validates invitation status and expiry.
7. System updates website ownership.
8. System records ownership history.
9. System updates memberships according to policy.
10. System records an audit event.
11. System sends notifications.
    10.2 Ownership History Table
    Suggested table:

website_ownership_history
Column	Type	Description
id	BIGINT	Primary key
website_id	BIGINT	Website reference
previous_owner_id	BIGINT	Previous owner
new_owner_id	BIGINT	New owner
transferred_by	BIGINT	Initiating account
transfer_reason	TEXT	Optional reason
transferred_at	TIMESTAMP	Transfer timestamp

10.3 Critical Rules
- Never delete the previous owner account during transfer.
- Never delete the website during transfer.
- Preserve ownership history.
- Do not automatically transfer subscriptions without a defined billing policy.
- Do not automatically preserve old owner access.
- The new owner must explicitly grant continued developer access.
- Record who initiated and accepted the transfer.
  10.4 Transaction Safety
  Ownership transfer should execute in a database transaction.

The system should prevent two simultaneous transfer operations from producing inconsistent ownership.

Use suitable optimistic or pessimistic locking where necessary.

11. Invitations and Membership
    A dedicated invitation system should manage website access.
    11.1 Website Invitation Table
    Suggested table:

website_invitations
Column	Type	Description
id	BIGINT	Primary key
website_id	BIGINT	Target website
email	VARCHAR	Invitee email
invited_by_account_type	VARCHAR	OWNER or DEVELOPER
invited_by_account_id	BIGINT	Inviter
invitation_type	VARCHAR	OWNER, DEVELOPER, ADMIN, USER
token_hash	VARCHAR	Hashed invitation token
status	VARCHAR	PENDING, ACCEPTED, EXPIRED, REVOKED
expires_at	TIMESTAMP	Expiration
accepted_at	TIMESTAMP	Acceptance date
created_at	TIMESTAMP	Creation time

11.2 Invitation Flow
1. Authorized user enters invitee email.
2. Backend validates inviter permissions.
3. Backend generates a secure random token.
4. Backend stores the token hash.
5. Backend creates an invitation record.
6. Backend sends invitation email.
7. Invitee opens invitation link.
8. Backend validates token and expiry.
9. Invitee registers or logs in.
10. Invitee accepts invitation.
11. Backend creates membership.
12. Invitation status becomes ACCEPTED.
    11.3 Invitation Rules
- Use cryptographically secure tokens.
- Store only token hashes.
- Set invitation expiry.
- Support invitation revocation.
- Prevent unauthorized invitations.
- Verify invitee email.
- Do not grant access before acceptance.
- Prevent replay of accepted invitations.
- Validate the website still exists and is active.
- Validate inviter still has permission.
  11.4 Invitation Status
  public enum InvitationStatus {
  PENDING,
  ACCEPTED,
  EXPIRED,
  REVOKED
  }


11.5 Invitation Types
public enum InvitationType {
OWNER,
DEVELOPER,
ADMIN,
USER
}


Each invitation type should have its own authorization and acceptance rules.

12. Roles and Permissions
    Roles and permissions should be scoped to a website.

A role on Website A must not automatically grant access to Website B.
12.1 Recommended Tables
- roles
- permissions
- role_permissions
- website_user_roles
  12.2 Example Permissions
  Permission	Description
  WEBSITE_VIEW	View website
  WEBSITE_UPDATE	Update website
  WEBSITE_DELETE	Delete website
  USER_VIEW	View website users
  USER_CREATE	Create website users
  USER_UPDATE	Update website users
  USER_DELETE	Remove website users
  ROLE_VIEW	View roles
  ROLE_CREATE	Create roles
  ROLE_UPDATE	Update roles
  ROLE_DELETE	Delete roles
  ROLE_ASSIGN	Assign roles
  SETTINGS_UPDATE	Update settings
  DOMAIN_MANAGE	Manage domains

12.3 Example Roles
Role	Typical Responsibility
WEBSITE_OWNER	Full ownership authority
WEBSITE_ADMIN	Manage website operations
DEVELOPER	Technical website management
WEBSITE_EDITOR	Edit permitted content
WEBSITE_VIEWER	Read-only access

12.4 Role-Permission Relationship
Role
|
|---- N RolePermission
|
|---- 1 Permission


One role can have multiple permissions.

One permission can belong to multiple roles.
12.5 Website User Role Relationship
A user can have different roles on different websites.

Example:
User	Website	Role
User A	Website 1	ADMIN
User A	Website 2	EDITOR
User B	Website 1	VIEWER

This is why role assignment must include website context.
12.6 Authorization Logic
For every protected request:
1. Identify authenticated account.
2. Identify requested website.
3. Verify active membership or ownership.
4. Load applicable role assignments.
5. Resolve permissions.
6. Check required permission.
7. Allow or deny the operation.
   Do not rely only on frontend button visibility.

Backend authorization is mandatory.

13. Subscription Architecture
    Subscriptions should be separate from developer and owner account records.

Developer and website owner subscriptions serve different purposes.
13.1 Subscription Categories
public enum PlanType {
WEBSITE_OWNER,
WEBSITE_DEVELOPER
}


13.2 Website Owner Subscription
A website owner subscription belongs to an individual website.

Example:

Owner A owns three websites.
Website	Subscription
Website 1	BASIC
Website 2	PROFESSIONAL
Website 3	FREE_TRIAL

Each website can have an independent plan.

Suggested table:

website_subscriptions

Relationship:
Website 1 ---- N WebsiteSubscription


Multiple records allow subscription history to be retained.
13.3 Developer Subscription
A developer subscription belongs to the developer account.

It may control:
- Maximum website creation.
- Maximum active client projects.
- Storage capacity.
- Developer dashboard features.
- API usage limits.
- Advanced developer tools.
  Suggested table:

developer_subscriptions

Relationship:
WebsiteDeveloper 1 ---- N DeveloperSubscription


13.4 Subscription Plan Table
Suggested table:

subscription_plans
Column	Description
id	Primary key
plan_name	Display name
plan_code	Unique plan identifier
plan_type	WEBSITE_OWNER or WEBSITE_DEVELOPER
description	Plan description
price	Plan price
currency	Currency
billing_interval	MONTHLY, QUARTERLY, YEARLY, LIFETIME
max_websites	Website limit
max_storage_mb	Storage limit
active	Plan availability
created_at	Creation time
updated_at	Last update

13.5 Subscription Status
public enum SubscriptionStatus {
PENDING,
ACTIVE,
EXPIRED,
CANCELLED,
SUSPENDED,
TRIAL
}


13.6 Discount Codes
Suggested tables:
- discount_codes
- discount_code_usages
  Discount codes should support:
- Percentage discounts.
- Fixed amount discounts.
- Start date.
- End date.
- Maximum usage.
- Maximum usage per account.
- Applicable plan type.
- Active/inactive status.
  13.7 Future Payment Integration
  Keep payment information separate from owner and developer tables.

Potential future tables:
- payments
- invoices
- payment_transactions
- refunds
- subscription_events
  Never store raw card details.

Store gateway transaction identifiers and payment statuses.

14. Database Scalability and Optimization
    The system may eventually contain:
- Thousands of developers.
- Thousands of owners.
- Thousands or millions of websites.
- Large numbers of website users.
- Many subscriptions and invitations.
  The database design must support growth.
  14.1 Pagination
  Avoid:
  repository.findAll();


for large datasets.

Use:
Page<WebsiteDeveloper> findAll(Pageable pageable);


And:
Page<WebsiteOwner> findAll(Pageable pageable);


Example API:

GET /api/v1/website-developers?page=0&size=20&sort=createdAt,desc

Always enforce a maximum page size.
14.2 Filtering and Sorting
Support filters such as:
- Developer status.
- Owner enabled status.
- Email.
- Registration date.
- Website status.
- Subscription status.
  Apply filtering in the database rather than loading all records and filtering in Java.
  14.3 Avoid N+1 Queries
  Example problem:

A dashboard loads 100 websites.

For each website, Hibernate separately loads the owner.

This can generate many unnecessary queries.

Solutions:
- DTO projections.
- Fetch joins.
- Entity graphs.
- Batch fetching.
- Purpose-built repository queries.
  Avoid setting every relationship to eager loading.
  14.4 DTO Projections
  Return only fields required by the frontend.

Example:
public record WebsiteSummaryResponse(
Long id,
String websiteName,
String domain,
String status
) {}


Do not load complete entity graphs for simple dashboard lists.
14.5 Database Indexes
Potential indexes:
- Developer email.
- Developer status.
- Owner email.
- Owner enabled status.
- Website owner ID.
- Website creator developer ID.
- Website status.
- Membership website ID.
- Invitation email and status.
- Subscription website ID and status.
- Subscription developer ID and status.
  Example:
  CREATE INDEX idx_website_owner_status
  ON websites(owner_id, status);


Indexes must be selected based on actual query patterns.

Too many indexes increase storage and write costs.
14.6 Database Constraints
Use:
- Unique constraints.
- Foreign keys.
- Not-null constraints.
- Check constraints where supported.
- Appropriate column types.
  Application validation alone is not sufficient to prevent concurrent duplicate records.
  14.7 Connection Pooling
  Spring Boot commonly uses HikariCP.

Monitor and configure:
- Maximum pool size.
- Minimum idle connections.
- Connection timeout.
- Idle timeout.
- Maximum lifetime.
  Do not increase connection pool size without considering database capacity.
  14.8 Caching
  Possible caching candidates:
- Subscription plan definitions.
- Public website settings.
- Frequently accessed read-only configuration.
- Permission definitions.
  Do not cache everything.

Ownership transfers, account suspension, and permission changes need reliable cache invalidation.

Redis can be introduced when actual traffic and measurements justify it.
14.9 Transactions
Use transactions for operations that modify multiple related records.

Examples:
- Create website and initial membership.
- Accept invitation and create membership.
- Transfer ownership and create history.
- Redeem discount and create subscription.
- Activate subscription and record payment.
  Use database locking or constraints to prevent concurrent inconsistent operations.
  14.10 Search Optimization
  For ordinary account and website searches:
- Use indexed fields.
- Avoid leading wildcard searches when possible.
- Limit returned results.
- Use database-side pagination.
- Consider full-text search only when the use case requires it.
  Do not introduce Elasticsearch prematurely.
  14.11 Background Processing
  Operations such as these may be moved to background processing as traffic increases:
- Sending emails.
- Generating reports.
- Processing large imports.
- Scheduled subscription expiry.
- Cleanup of expired invitations.
  The initial application can use Spring's scheduling and asynchronous execution where appropriate.

A message queue can be added later if reliability or throughput requires it.

15. Security Considerations
    Authentication may temporarily be skipped during development.

However, unauthenticated management APIs must never be exposed in production.
15.1 Password Security
Use Spring Security's PasswordEncoder.

Never store plain-text passwords.

Never return password hashes in API responses.
15.2 Account Type Separation
The platform has multiple account types.

Tokens must identify the account type.

Developer token example:
{
"sub": "101",
"account_type": "WEBSITE_DEVELOPER",
"authorities": [
"DEVELOPER"
]
}


Owner token example:
{
"sub": "501",
"account_type": "WEBSITE_OWNER",
"authorities": [
"OWNER"
]
}


The exact token claims must be validated consistently.

A developer token must not be accepted as an owner token.
15.3 Tenant Isolation
Every website-specific request must verify website access.

Example:

A developer must not access another developer's website merely by changing:

/api/v1/websites/1001

to:

/api/v1/websites/1002

The backend must verify:
- Account identity.
- Website identity.
- Active membership.
- Required permission.
- Account status.
  15.4 Creator ID Protection
  Do not trust client-supplied ownership fields.

For example:
{
"createdByDeveloperId": 101
}


In production, derive this ID from the authenticated developer principal.

The same rule applies to owner IDs.
15.5 Invitation Security
- Use secure random tokens.
- Store token hashes.
- Expire invitations.
- Support revocation.
- Verify email ownership.
- Prevent token replay.
- Validate inviter permissions.
  15.6 Rate Limiting
  Rate-limit:
- Login.
- Registration.
- OTP verification.
- OTP resend.
- Password reset.
- Invitation creation.
  This protects the application against abuse.
  15.7 Audit Logging
  Record important operations:
- Account creation.
- Account status changes.
- Website creation.
- Ownership transfer.
- Developer assignment.
- Role changes.
- Subscription changes.
- Domain changes.
  An audit record should contain:
- Actor.
- Target.
- Action.
- Timestamp.
- Relevant metadata.
  Never log passwords, OTP values, or raw invitation tokens.

16. Potential Problems and Solutions
    Problem	Cause	Recommended Solution
    Duplicate accounts	Same email registered repeatedly	Unique constraints and validation
    Cross-tenant access	Missing website authorization	Verify membership and permissions
    Developer retains access after transfer	Creator treated as permanent owner	Separate creator, owner, and membership
    Website deleted with developer	Cascade delete configuration	Soft deactivation
    Owner cannot create website	Owner registration tied to developer	Independent owner registration
    Large API responses	Returning all records	Pagination
    Slow dashboard	N+1 queries	DTO projections and fetch optimization
    Duplicate invitations	Concurrent invitation requests	Unique constraints and transactions
    Duplicate subscriptions	Concurrent subscription creation	Transactions and locking
    Quota exceeded	Concurrent website creation	Atomic quota enforcement
    Stale permissions	Cached authorization data	Cache invalidation
    Wrong account accepted	Shared token validation	Account-type-aware token validation
    Slow email operations	Synchronous email processing	Background email delivery
    Lost ownership history	Direct owner ID update	Ownership history table
    Database overload	Excessive queries or connections	Connection pool and query tuning
    Hard deletion breaks history	Removing referenced accounts	Soft deletion and retention policy
    Domain conflicts	Missing domain uniqueness rules	Unique constraints and domain verification
    Duplicate payment processing	Repeated payment callbacks	Idempotency keys and transaction checks
    Concurrent ownership transfer	Multiple transfer requests	Locking and transfer-state validation

16.1 Most Important Risks
Risk 1: Tenant Data Leakage
One of the most serious risks is allowing a user from Website A to access Website B.

Solution:

Every website-specific service operation must validate access using the authenticated account and website ID.
Risk 2: Ownership Confusion
A developer who created a website must not automatically remain its owner.

Solution:

Maintain separate creator and owner relationships.
Risk 3: Subscription Quota Race
Two simultaneous website creation requests may both pass a quota check.

Solution:

Use transaction-safe quota enforcement and database constraints or locking.
Risk 4: Inconsistent Account Status
A suspended developer might still access an old token.

Solution:

Check account status during authorization or use a reliable token revocation/expiry strategy.
Risk 5: Historical Data Loss
Deleting an account may break ownership or subscription records.

Solution:

Use soft deactivation and preserve historical relationships.

17. Future Database Architecture
    17.1 Conceptual Database Map
    PLATFORM
    |
    |---- platform_owners
    |
    |---- website_developers
    |
    |---- website_owners
    |
    |---- subscription_plans
    |
    |---- discount_codes


WEBSITE MANAGEMENT
|
|---- websites
|       |
|       |---- owner_id
|       |
|       |---- created_by_developer_id
|       |
|       |---- website_memberships
|       |
|       |---- website_invitations
|       |
|       |---- website_ownership_history
|       |
|       |---- website_settings
|       |
|       |---- website_domains
|
|---- roles
|
|---- permissions
|
|---- role_permissions
|
|---- website_user_roles


SUBSCRIPTIONS
|
|---- subscription_plans
|
|---- website_subscriptions
|
|---- developer_subscriptions
|
|---- discount_codes
|
|---- discount_code_usages
|
|---- payments
|
|---- invoices
|
|---- subscription_events


AUDIT
|
|---- audit_logs


17.2 Separate Account Tables vs Shared Identity Table
The current architecture uses:
- platform_owners
- website_developers
- website_owners
  This is acceptable for the initial implementation.

However, consider a future situation:

The same person may be both a developer and a website owner.

If separate account tables are used, the same email could exist in more than one account table.

That may be intentional, but authentication must distinguish the account type.
Option A: Separate Account Tables
Advantages:
- Simple initial implementation.
- Different account lifecycles.
- Separate account-specific fields.
- Easier module separation.
  Disadvantages:
- Duplicate email identities may exist.
- Authentication requires account-type selection.
- Shared profile information may be duplicated.
- Cross-account operations require additional logic.
  Option B: Shared Identity Table
  A future shared identity model could look like:
  users
  |
  |---- id
  |---- email
  |---- password_hash
  |---- enabled
  |
  |---- user_account_types
  |
  |---- PLATFORM_OWNER
  |---- WEBSITE_DEVELOPER
  |---- WEBSITE_OWNER


Advantages:
- One identity can have multiple account types.
- Shared authentication.
- Less duplicate profile information.
- Easier account switching.
  Disadvantages:
- More complex authorization.
- More complex role relationships.
- Migration required.
- Account-specific information still needs separate profile tables.
  Recommendation
  Keep separate account tables for the current implementation.

Introduce a shared identity model only when the product requires unified identity and account switching.

Do not prematurely restructure the existing system.
17.3 Future Database Design Rules
1. Use foreign keys wherever possible.
2. Avoid unnecessary polymorphic relationships.
3. Keep ownership history.
4. Keep subscription history.
5. Keep payment history.
6. Use unique constraints.
7. Avoid cascading deletion of important records.
8. Add indexes according to actual query patterns.
9. Use transactions for multi-table operations.
10. Keep tenant boundaries explicit.
11. Use timestamps consistently.
12. Consider audit fields for important entities.
13. Avoid storing large files directly in relational tables when object storage is more appropriate.
14. Plan database migrations carefully.
15. Monitor slow queries and table growth.

18. Recommended Development Roadmap
    Phase 1 — Account Modules
- [ ] Platform owner entity.
- [ ] Platform owner repository.
- [ ] Website developer entity.
- [ ] Website developer repository.
- [ ] Website owner entity.
- [ ] Website owner repository.
- [ ] Developer request DTOs.
- [ ] Developer response DTOs.
- [ ] Owner request DTOs.
- [ ] Owner response DTOs.
- [ ] Developer service.
- [ ] Owner service.
- [ ] Developer controller.
- [ ] Owner controller.
- [ ] Input validation.
- [ ] Password encoding.
- [ ] Postman testing.
  Phase 2 — Authentication
- [ ] Developer registration.
- [ ] Developer login.
- [ ] Owner registration.
- [ ] Owner login.
- [ ] Account-type-aware JWT.
- [ ] Email verification.
- [ ] OTP verification.
- [ ] OTP resend.
- [ ] Password reset.
- [ ] Token validation.
- [ ] Account status validation.
- [ ] Protected account endpoints.
  Phase 3 — Website Module
- [ ] Website entity.
- [ ] Website repository.
- [ ] Website service.
- [ ] Website controller.
- [ ] Developer website creation.
- [ ] Owner website creation.
- [ ] Website listing.
- [ ] Website details.
- [ ] Website update.
- [ ] Website status management.
- [ ] Domain validation.
- [ ] Website quota validation.
  Phase 4 — Membership and Invitations
- [ ] Website membership entity.
- [ ] Membership repository.
- [ ] Developer assignment.
- [ ] Owner invitation.
- [ ] Developer invitation.
- [ ] Admin invitation.
- [ ] User invitation.
- [ ] Invitation acceptance.
- [ ] Invitation expiry.
- [ ] Invitation revocation.
- [ ] Membership removal.
- [ ] Membership authorization.
  Phase 5 — Roles and Permissions
- [ ] Role entity.
- [ ] Permission entity.
- [ ] Role repository.
- [ ] Permission repository.
- [ ] Role-permission relationship.
- [ ] Website user-role relationship.
- [ ] Role creation.
- [ ] Role update.
- [ ] Role assignment.
- [ ] Permission checks.
- [ ] Website-level authorization.
- [ ] Role management APIs.
  Phase 6 — Subscription and Billing
- [ ] Subscription plan management.
- [ ] Website subscriptions.
- [ ] Developer subscriptions.
- [ ] Subscription status management.
- [ ] Discount codes.
- [ ] Discount usage.
- [ ] Quota enforcement.
- [ ] Payment integration.
- [ ] Invoice generation.
- [ ] Subscription history.
- [ ] Payment event processing.
  Phase 7 — Production Optimization
- [ ] Pagination.
- [ ] Database indexing.
- [ ] DTO projections.
- [ ] N+1 query optimization.
- [ ] Connection pool configuration.
- [ ] Rate limiting.
- [ ] Audit logging.
- [ ] Background email processing.
- [ ] Database backups.
- [ ] Monitoring.
- [ ] Error handling.
- [ ] Integration testing.
- [ ] Load testing.
  18.1 Recommended Architecture Decisions
  Area	Recommendation
  Architecture	Modular monolith
  Backend	Spring Boot
  Database	PostgreSQL or MariaDB
  Account separation	Separate tables initially
  Password storage	Spring Security PasswordEncoder
  API response	DTOs
  List endpoints	Pagination
  Website ownership	Separate owner relationship
  Developer access	Website membership
  Ownership transfer	Transaction and history
  Invitations	Dedicated invitation table
  Permissions	Website-scoped RBAC
  Subscriptions	Separate website and developer subscriptions
  Deactivation	Soft deactivation
  Caching	Add when needed
  Background jobs	Add for email and scheduled operations
  Microservices	Avoid until justified by measurable requirements

18.2 Why Modular Monolith?
The system contains multiple related modules:
- Authentication.
- Platform management.
- Developer management.
- Owner management.
- Website management.
- Membership.
- Roles and permissions.
- Subscriptions.
- Discounts.
- Billing.
  Initially, these modules should run in one Spring Boot application with clear package boundaries.

Benefits:
- Easier development.
- Easier debugging.
- Simpler deployment.
- Lower infrastructure costs.
- Easier database transactions.
- Less network overhead.
  Microservices can be introduced later when individual modules require independent deployment, scaling, or operational ownership.

Do not introduce Kafka, Redis, Elasticsearch, or multiple services without a concrete requirement.

Final Architecture Rules
1. Developer and owner accounts are separate concepts.
2. Website owners can register independently.
3. Developers can create multiple websites.
4. One website has one current owner under the initial ownership model.
5. Website creator and current owner are separate fields.
6. Developers manage websites through valid access.
7. Owners can invite developers.
8. Ownership transfer must be explicit and auditable.
9. Previous owners do not automatically retain access after transfer.
10. Developer and owner subscriptions remain separate.
11. Website subscriptions belong to individual websites.
12. Subscription history must be retained.
13. Account deactivation must not delete websites.
14. Website-specific authorization must be enforced by the backend.
15. Large list endpoints must use pagination.
16. Sensitive information must never be returned in response DTOs.
17. Database constraints must protect against duplicate records.
18. Multi-record operations must use transactions.
19. Tenant boundaries must be enforced in every website-specific operation.
20. Start with a modular monolith and optimize based on measured requirements.

## 4.2 Developer Status

```java
public enum DeveloperStatus {
    PENDING,
    ACTIVE,
    INACTIVE,
    SUSPENDED
}



```sql
CREATE UNIQUE INDEX uk_website_developers_email
ON website_developers(email);

CREATE INDEX idx_developer_status
ON website_developers(status);

CREATE INDEX idx_developer_creator
ON website_developers(created_by_platform_owner_id);

CREATE UNIQUE INDEX uk_website_owners_email
ON website_owners(email);

CREATE INDEX idx_website_owner_enabled
ON website_owners(enabled);



## Table of Contents

4. [Website Developer Module](#4-website-developer-module)
   - [Developer Account Lifecycle](#41-developer-account-lifecycle)
   - [Developer Status](#42-developer-status)
   - [Developer APIs](#43-developer-apis)
   - [Create Developer](#44-create-developer)
   - [Get All Developers](#45-get-all-developers)
   - [Get Developer By ID](#46-get-developer-by-id)
   - [Update Developer](#47-update-developer)
   - [Change Developer Status](#48-change-developer-status)
   - [Delete Developer](#49-delete-developer)

5. [Website Owner Module](#5-website-owner-module)
   - [Owner Account Lifecycle](#51-owner-account-lifecycle)
   - [Owner APIs](#52-owner-apis)
   - [Owner Registration](#53-owner-registration)
   - [Get All Owners](#54-get-all-owners)
   - [Get Owner By ID](#55-get-owner-by-id)
   - [Update Owner](#56-update-owner)
   - [Change Owner Status](#57-change-owner-status)

6. [Developer and Owner Relationship](#6-developer-and-owner-relationship)

7. [API Specifications for Future Website Management](#7-api-specifications-for-future-website-management)
   - [Developer Creates Website](#71-developer-creates-website)
   - [Owner Creates Website](#72-owner-creates-website)
   - [List Websites for Developer](#73-list-websites-for-developer)
   - [List Websites for Owner](#74-list-websites-for-owner)

8. [Business Logic and Validation Rules](#8-business-logic-and-validation-rules)

9. [Future Website Membership Architecture](#9-future-website-membership-architecture)

10. [Ownership Transfer](#10-ownership-transfer)

11. [Invitations and Membership](#11-invitations-and-membership)

12. [Roles and Permissions](#12-roles-and-permissions)

13. [Subscription Architecture](#13-subscription-architecture)

14. [Database Scalability and Optimization](#14-database-scalability-and-optimization)

15. [Security Considerations](#15-security-considerations)

16. [Potential Problems and Solutions](#16-potential-problems-and-solutions)

17. [Future Database Architecture](#17-future-database-architecture)

18. [Recommended Development Roadmap](#18-recommended-development-roadmap)