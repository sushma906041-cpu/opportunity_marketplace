# Website Roles API --- JWT EUWEB

**Status:** Proposed API contract based on the architecture discussed;
this is documentation, not confirmation that the endpoints are
implemented.

## 1. Purpose and rules

A `Role` belongs to exactly one website. `roleCode` is unique within
that website, not globally. Example codes include `BUYER`, `SELLER`,
`BROKER`, `VERIFIER`, `CUSTOMER`, and `PROVIDER`.

Keep these concepts separate: - `WebsiteMember` grants
website-management access. - `Role` grants application-user capabilities
inside one website. - `Permission` is a capability from the platform's
global permission catalog.

Project rule confirmed so far: every **active** website member,
regardless of member role (`OWNER`, `ADMIN`, `DEVELOPER`, `EDITOR`,
`VIEWER`), may create/update/delete business roles and configure their
permissions. The backend must still verify active membership in the
exact website.

Base path: `/api/v1/websites/{websiteId}`

The authenticated management principal must implement
`WebsiteMemberIdentity` and supply trusted `accountId` and
`accountType`. Never accept the acting account identity from the request
body.

## 2. Role database requirements

Suggested fields: `id`, `website_id`, `name`, `role_code`,
`description`, `enabled`, `system_role`, `created_at`, `updated_at`.

Required constraints: - Foreign key `roles.website_id -> websites.id`. -
Unique `(website_id, role_code)`. - Index on `website_id`. - Review and
migrate the old global unique constraint on `roles.name`. - Backfill
existing roles with a valid website and role code before making new
columns non-null.

## 3. API contracts

### Create role

`POST /api/v1/websites/{websiteId}/roles`

Request:

``` json
{
  "name": "Seller",
  "roleCode": "SELLER",
  "description": "Can manage their own product listings",
  "permissionIds": [1, 2, 5]
}
```

Response --- `201 Created`:

``` json
{
  "id": 41,
  "websiteId": 12,
  "name": "Seller",
  "roleCode": "SELLER",
  "description": "Can manage their own product listings",
  "enabled": true,
  "systemRole": false,
  "permissions": [
    {"id": 1, "permissionKey": "products.view", "description": "View products", "module": "PRODUCTS"},
    {"id": 2, "permissionKey": "products.create", "description": "Create products", "module": "PRODUCTS"},
    {"id": 5, "permissionKey": "products.update_own", "description": "Update own products", "module": "PRODUCTS"}
  ],
  "createdAt": "2026-12-11T10:30:00",
  "updatedAt": "2026-12-11T10:30:00"
}
```

Rules: name required/max 100; roleCode required/max 50 and normalized
consistently (for example uppercase); description max 255; all
permission IDs must exist; roleCode must be unique within this website;
caller must be an active website member.

### List roles

`GET /api/v1/websites/{websiteId}/roles`

Response --- `200 OK`:

``` json
[
  {
    "id": 41,
    "websiteId": 12,
    "name": "Seller",
    "roleCode": "SELLER",
    "description": "Can manage their own product listings",
    "enabled": true,
    "systemRole": false,
    "permissions": [],
    "createdAt": "2026-12-11T10:30:00",
    "updatedAt": "2026-12-11T10:30:00"
  }
]
```

Add pagination (`page`, `size`, `sort`) if role counts can grow.

### Get one role

`GET /api/v1/websites/{websiteId}/roles/{roleId}`

Response --- `200 OK`: one role object using the create-response shape.
Query by both `roleId` and `websiteId`; never fetch by role ID alone.

### Update role details

`PUT /api/v1/websites/{websiteId}/roles/{roleId}`

Request:

``` json
{
  "name": "Verified Seller",
  "roleCode": "VERIFIED_SELLER",
  "description": "Seller account that passed verification",
  "enabled": true
}
```

Response --- `200 OK`: updated role object.

Do not update permissions through this endpoint. Use the dedicated
permissions endpoint. Recommended safeguard: make `roleCode` immutable
once assigned to users or referenced by integrations; edit the display
name instead.

### Replace role permissions

`PUT /api/v1/websites/{websiteId}/roles/{roleId}/permissions`

Request:

``` json
{"permissionIds": [1, 5, 8]}
```

Response --- `200 OK`: updated role object with the complete resulting
permission list.

This is a **replace** operation: the final set is exactly the submitted
IDs. A client adding one permission must submit the complete desired
set. Consider a separate PATCH/add-remove API later if needed.

### Delete role

`DELETE /api/v1/websites/{websiteId}/roles/{roleId}`

Response --- `204 No Content`.

Reject deletion if `systemRole=true` or users are still assigned. Prefer
disabling (`enabled=false`) when audit history or historical references
matter. Do not cascade-delete users.

### Assign roles to a user

`PUT /api/v1/websites/{websiteId}/users/{userId}/roles`

Request:

``` json
{"roleIds": [41, 42]}
```

Response --- `200 OK`:

``` json
{
  "userId": 305,
  "websiteId": 12,
  "roles": [
    {"id": 41, "name": "Seller", "roleCode": "SELLER"},
    {"id": 42, "name": "Verified Customer", "roleCode": "VERIFIED_CUSTOMER"}
  ]
}
```

Current proposed behavior is additive: add these roles without removing
existing roles. Validate that the user exists, every role exists and is
enabled, and every role belongs to this website. Recommended future
improvement: require a website application-user enrollment record; a
globally existing `User` does not necessarily mean the person belongs to
this website.

### Remove one user role

`DELETE /api/v1/websites/{websiteId}/users/{userId}/roles/{roleId}`

Response --- `204 No Content`. Verify that the role belongs to this
website and is assigned to the user. Do not affect roles on other
websites.

## 4. Common error response

Suggested shape:

``` json
{
  "timestamp": "2026-12-11T11:10:00",
  "status": 409,
  "error": "Conflict",
  "code": "ROLE_CODE_ALREADY_EXISTS",
  "message": "A role with this code already exists for this website.",
  "path": "/api/v1/websites/12/roles"
}
```

Status guidance: - `400`: invalid body or validation failure. - `401`:
missing/invalid token. - `403`: authenticated account is not an active
member of this website. - `404`: website/role not found within the
requested website. - `409`: duplicate role code, protected deletion, or
role still assigned. - `500`: unexpected error; never expose stack
traces.

For a role ID belonging to another website, returning `404` is a useful
way to avoid disclosing another tenant's data.

## 5. Postman test checklist

1.  Create valid role --- `201`.
2.  Create duplicate roleCode on same website --- `409`.
3.  Create same roleCode on another website --- should succeed if
    authorized.
4.  List roles --- only current website's roles appear.
5.  Fetch role through wrong website ID --- `404`.
6.  Update role details --- `200`.
7.  Replace permissions --- verify exact resulting set.
8.  Assign multiple valid roles --- `200`.
9.  Assign a role from another website --- reject.
10. Delete assigned role --- `409`.
11. Remove assignment, then delete non-system role --- `204`.
12. Repeat management request as inactive/non-member --- `403`.

## 6. Future problems, solutions, and recommendations

  -----------------------------------------------------------------------
  Potential problem       Why it may happen       Solution /
                                                  recommendation
  ----------------------- ----------------------- -----------------------
  Cross-tenant role       Queries use role ID     Always query with both
  access                  only                    website ID and role ID;
                                                  test cross-tenant
                                                  access

  Duplicate code race     Two requests pass an    Keep DB unique
                          existence check         constraint; translate
                          concurrently            constraint violation to
                                                  `409`

  Role code changes break Other systems store the Treat roleCode as
  integrations            code                    stable/immutable after
                                                  use

  Deletion breaks audit   Past records refer to   Disable/archive rather
  history                 the role                than hard-delete

  Stale permissions in    Role changed after      Short token lifetime;
  JWT/cache               token/cache creation    cache invalidation on
                                                  role changes; avoid
                                                  long-lived permission
                                                  claims

  User assigned to        Global User exists      Add website
  unrelated tenant        without website         application-user
                          enrollment              enrollment and validate
                                                  it

  Permission changes      Multiple admins edit    Add `@Version`
  overwrite each other    concurrently            optimistic locking and
                                                  return `409` on
                                                  conflict

  Role count becomes      Unstructured custom     Add templates, module
  large                   roles                   grouping, search,
                                                  pagination, and
                                                  reasonable limits

  Ownership transfer      Owner and membership    Explicitly
  leaves old access       are separate            revoke/retain old
                                                  membership during
                                                  audited transfer
                                                  workflow
  -----------------------------------------------------------------------

## 7. Suggested improvements

1.  Add pagination and filters to role listing.
2.  Add audit history for role creation, edits, deletion, assignments,
    and permission changes.
3.  Record `createdBy` and `updatedBy` from the authenticated principal.
4.  Add templates by website type; copy permissions into a new role
    rather than sharing mutable role records.
5.  Add a website application-user enrollment model if website
    participation must be explicit.
6.  Add optimistic locking if concurrent edits are possible.
7.  Use database migrations in production; do not depend on Hibernate
    auto-update.

## 8. Implementation checklist

-   [ ] Website foreign key and unique `(website_id, role_code)`
    constraint.
-   [ ] Existing role data safely migrated.
-   [ ] Every management endpoint checks active membership.
-   [ ] Every role read/write is tenant-scoped.
-   [ ] Permission IDs are resolved from the global catalog.
-   [ ] Assignment rejects roles from other websites.
-   [ ] Delete checks system-role flag and user assignments.
-   [ ] Common error response and Postman negative tests exist.

**Implementation note:** Confirm actual DTOs, controller paths, enum
names, database engine, and security principal before treating this
proposal as a final implementation contract.
