# Website Permissions API and Authorization --- JWT EUWEB

**Status:** Proposed API and authorization specification based on the
architecture discussed. It does not confirm that the endpoints or
security integration are already implemented.

## 1. Permission model

The platform maintains a **global catalog** of supported permission
definitions. A website does not create arbitrary permission strings.
Website members select catalog entries and attach them to
website-specific roles.

Example keys: - `products.view` - `products.create` -
`products.update` - `products.update_own` - `products.delete` -
`products.delete_own` - `orders.view` - `orders.view_own` -
`orders.manage` - `orders.cancel_own` - `enquiries.view` -
`enquiries.view_own` - `enquiries.manage`

A `Role` belongs to one website. `Role.permissions` maps to the global
`Permission` catalog through `role_permissions`. A user may have
multiple roles on a website; effective permissions are the union of
permissions from all enabled roles assigned to that user for that exact
website.

## 2. Separate management access from application authorization

**Website management access** uses `WebsiteMember`. It verifies that the
authenticated management account is an active member of the requested
website. Under the current project rule, every active member role
(`OWNER`, `ADMIN`, `DEVELOPER`, `EDITOR`, `VIEWER`) can manage business
role definitions and configure their permissions.

**Website application authorization** uses `User -> Role -> Permission`.
It protects business operations such as creating products, viewing
orders, or managing enquiries.

A website management membership must not automatically grant business
permissions to the person's application `User` account. Keep
`WebsiteMemberIdentity` and `WebsiteUserIdentity` separate unless the
actual authentication design intentionally supports both identities.

## 3. Permission entity and catalog rules

Suggested fields: `id`, `permission_key`, `description`, `module`,
`created_at`.

Recommended constraints: - Unique `permission_key`. - Stable keys; do
not casually rename keys used by API authorization. - Catalog
creation/update/deprecation is controlled by platform-level
administration or database migrations. - Ordinary website members
configure role-to-permission mappings; they do not create arbitrary
catalog capabilities.

The existing `Permission` entity fields (`permissionKey`, `description`,
`module`) fit this design. Its `roles` collection is the inverse side of
`Role.permissions`.

## 4. API contracts

Base path: `/api/v1/websites/{websiteId}`

### List available permission definitions

`GET /api/v1/websites/{websiteId}/permissions`

Success --- `200 OK`:

``` json
[
  {
    "id": 1,
    "permissionKey": "products.view",
    "description": "View products in this website",
    "module": "PRODUCTS"
  },
  {
    "id": 2,
    "permissionKey": "products.create",
    "description": "Create products in this website",
    "module": "PRODUCTS"
  },
  {
    "id": 3,
    "permissionKey": "products.update",
    "description": "Update any product in this website",
    "module": "PRODUCTS"
  },
  {
    "id": 4,
    "permissionKey": "products.update_own",
    "description": "Update products owned by the current user",
    "module": "PRODUCTS"
  }
]
```

The endpoint is website-scoped so the server can require active
membership, even though the catalog itself is global.

Future query parameters: `module=PRODUCTS`, `search=product`, `page=0`,
`size=50`.

### Configure permissions on a role

`PUT /api/v1/websites/{websiteId}/roles/{roleId}/permissions`

Request:

``` json
{"permissionIds": [1, 2, 4]}
```

Success --- `200 OK`: return the updated role with the complete
resulting permission list. This operation replaces the set exactly with
the submitted IDs.

Validate: - Caller is an active member of the exact website. - Role
belongs to the exact website. - Every permission ID exists in the global
catalog. - Decide whether an empty set is allowed; document and test
that rule.

### Runtime permission check

This is an internal service check, not a public endpoint. Do not expose
an endpoint that accepts arbitrary `userId` and reveals whether that
user has a permission.

Conceptual service call:

``` java
websitePermission.requirePermission(
    websiteId,
    currentUserId,
    "products.create"
);
```

The trusted user ID must come from the authenticated application-user
principal, not request JSON or a caller-controlled query parameter.

## 5. Example protected business API

Example:

`POST /api/v1/websites/12/products`

Headers:

``` http
Authorization: Bearer <application-user-access-token>
Content-Type: application/json
```

Request:

``` json
{
  "name": "Wireless Headphones",
  "description": "Bluetooth over-ear headphones",
  "price": 2499.00
}
```

If the authenticated user has `products.create` through an enabled role
on website 12, the API may proceed.

Success --- `201 Created`:

``` json
{
  "id": 9001,
  "websiteId": 12,
  "name": "Wireless Headphones",
  "description": "Bluetooth over-ear headphones",
  "price": 2499.00,
  "createdByUserId": 305,
  "createdAt": "2026-12-11T12:15:00"
}
```

Without the permission, return `403 Forbidden`. A website ID in the URL
is not proof of access. The server must check website status and a
permission attached to a role belonging to that exact website.

## 6. Own-resource permissions

`products.update_own` alone is not sufficient. The service must also
verify that the target resource belongs to the requested website and is
owned by the authenticated user.

Recommended flow: 1. Load the product by both `productId` and
`websiteId`. 2. If not found in that website, return `404`. 3. Check
broad `products.update`. 4. If broad permission is absent, check
`products.update_own` and verify
`product.createdByUserId == currentUserId`. 5. Otherwise return `403`.

Example:

``` java
Product product = productRepository
    .findByIdAndWebsiteId(productId, websiteId)
    .orElseThrow(() -> new ResourceNotFoundException("Product not found"));

resourceAccessService.requireOwnOrManagePermission(
    websiteId,
    currentUserId,
    product.getCreatedByUserId(),
    "products.update",
    "products.update_own"
);
```

Apply the same tenant-first pattern to `delete_own`, `view_own`,
`cancel_own`, etc. Use the actual ownership field in each entity.

## 7. Starter permission catalog

  Module      Permission key          Meaning
  ----------- ----------------------- ----------------------------
  PRODUCTS    `products.view`         View all products
  PRODUCTS    `products.create`       Create products
  PRODUCTS    `products.update`       Update any product
  PRODUCTS    `products.update_own`   Update own products
  PRODUCTS    `products.delete`       Delete any product
  PRODUCTS    `products.delete_own`   Delete own products
  ORDERS      `orders.view`           View all orders
  ORDERS      `orders.view_own`       View own orders
  ORDERS      `orders.create`         Create orders
  ORDERS      `orders.manage`         Manage order lifecycle
  ORDERS      `orders.cancel_own`     Cancel own eligible orders
  ENQUIRIES   `enquiries.view`        View all enquiries
  ENQUIRIES   `enquiries.view_own`    View own enquiries
  ENQUIRIES   `enquiries.manage`      Manage enquiries

Naming guidance: - Use lowercase dotted keys and a consistent
`module.action_scope` convention. - Change descriptions rather than keys
when possible. - Do not assume `view` implies `update` or `manage`. -
Add only permissions corresponding to real business operations.

## 8. Common error response

Suggested shape:

``` json
{
  "timestamp": "2026-12-11T12:20:00",
  "status": 403,
  "error": "Forbidden",
  "code": "INSUFFICIENT_PERMISSION",
  "message": "You do not have permission to perform this operation on this website.",
  "path": "/api/v1/websites/12/products"
}
```

Status guidance: - `400`: malformed body or invalid permission IDs. -
`401`: missing/invalid application-user token. - `403`: authenticated
user lacks the required permission. - `404`: website/resource not found
in the requested tenant. - `409`: conflict during controlled catalog
maintenance. - `500`: unexpected error; do not expose stack traces.

## 9. Postman test plan

Use separate application-user tokens for users with/without permissions
and own-resource cases. Also test a management-member token separately.

1.  List catalog as active website member --- `200`.
2.  List catalog as non-member --- `403`.
3.  Attach valid permission IDs to a role --- `200`.
4.  Attach unknown permission ID --- validation failure.
5.  Call `products.create` with permission on the correct website ---
    success.
6.  Call without permission --- `403`.
7.  Give permission only through a role on website 13, then call website
    12 --- `403`.
8.  Disable the role and repeat --- `403`.
9.  Disable the user and repeat --- reject according to the
    authentication policy (`401` or `403`).
10. `update_own` on own product --- success.
11. `update_own` on another user's product --- `403`.
12. Request a product ID from another website --- `404`.
13. Confirm a management identity does not pass application-user checks
    unless it intentionally implements the application-user identity
    contract.

## 10. Future problems, solutions, and recommendations

  ------------------------------------------------------------------------
  Potential problem        Why it happens          Solution /
                                                   recommendation
  ------------------------ ----------------------- -----------------------
  Permission leakage       Query omits website     Filter by
  across websites          scope                   `role.website.id` in
                                                   every
                                                   effective-permission
                                                   query

  Stale authorization      Permission data cached  Short token lifetime;
                           or embedded in JWT      invalidate cache after
                                                   role changes; avoid
                                                   long-lived permission
                                                   claims

  `own` permission grants  Code checks permission  Validate resource
  too much                 but not ownership       website and owner in
                                                   the service layer

  Catalog changes break    Key renamed/removed     Treat keys as stable
  clients                                          identifiers; deprecate
                                                   before removal

  Permission explosion     Every small action      Group by module and
                           becomes a new           maintain a permission
                           permission              matrix

  Management/application   One generic             Keep identity contracts
  identities get mixed     principal/role          and authorization
                           abstraction             checks separate

  Disabled role still      Query ignores           Require
  grants access            `Role.enabled`          `r.enabled=true`

  Disabled user still      Query ignores           Require
  grants access            `User.enabled`          `u.enabled=true` and
                                                   enforce account status
                                                   in authentication

  Inactive website accepts Runtime check ignores   Check website is active
  calls                    website status          before executing
                                                   business operation

  Changes cannot be        Join-table changes      Add role-permission
  audited                  leave no history        audit records with
                                                   actor, timestamp,
                                                   old/new values

  Excessive database       Roles/permissions       Start with indexed
  queries                  repeatedly loaded       existence query; cache
                                                   only after measuring
                                                   and adding invalidation

  Concurrent edits         Multiple admins update  Add optimistic locking
  overwrite each other     the same role           (`@Version`) and return
                                                   `409` on version
                                                   conflict
  ------------------------------------------------------------------------

## 11. Implementation guidance

### Repository permission query

The proposed query filters by the exact website and enabled user/role:

``` java
@Query("""
    SELECT CASE WHEN COUNT(r) > 0 THEN true ELSE false END
    FROM User u
    JOIN u.roles r
    JOIN r.permissions p
    WHERE u.id = :userId
      AND r.website.id = :websiteId
      AND r.enabled = true
      AND p.permissionKey = :permissionKey
      AND u.enabled = true
""")
boolean userHasWebsitePermission(
    @Param("userId") Long userId,
    @Param("websiteId") Long websiteId,
    @Param("permissionKey") String permissionKey
);
```

The service must additionally check that the website is active. Confirm
the actual entity and enum names before implementation.

### Method-level security

Enable method security in the existing security configuration (do not
create a second configuration):

``` java
@EnableMethodSecurity
```

Example:

``` java
@PreAuthorize(
    "@websitePermission.hasPermission(#websiteId, authentication, 'products.create')"
)
@PostMapping("/api/v1/websites/{websiteId}/products")
public ResponseEntity<?> createProduct(
    @P("websiteId") @PathVariable Long websiteId,
    @Valid @RequestBody CreateProductRequest request
) {
    // delegate to the application service
}
```

The actual authenticated principal must implement `WebsiteUserIdentity`
and return the trusted authenticated `User.id`. Do not invent or replace
the project's JWT flow.

**Integration dependency:** the actual `SecurityConfig`, JWT filter,
`UserDetailsService`, and principal class have not yet been reviewed.
Integrate the identity interface into the real principal only after
inspecting those classes.

## 12. Implementation checklist

-   [ ] Global permission catalog has unique stable keys.
-   [ ] Catalog changes are controlled by platform
    administration/migrations.
-   [ ] Website members select catalog permissions for roles.
-   [ ] `Role.permissions` maps through `role_permissions`.
-   [ ] Runtime query filters by exact website ID.
-   [ ] Runtime query filters disabled users and roles.
-   [ ] Website active status is checked.
-   [ ] Trusted application-user identity comes from the authenticated
    principal.
-   [ ] Management identity is not accidentally treated as an
    application user.
-   [ ] Own-resource checks validate both website and owner.
-   [ ] Permission changes are auditable.
-   [ ] Postman tests include cross-website and disabled-account cases.

**Implementation note:** Confirm the actual security principal, token
types, DTOs, repository names, and database before implementing or
exposing these APIs.
