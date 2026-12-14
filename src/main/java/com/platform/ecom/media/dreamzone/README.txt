Dream.ZONE initial JWT-sheet implementation

Copy the com/ directory into:
src/main/java/com/platform/ecom/dreamzone/

Copy V14__create_dreamzone_calculations.sql into:
src/main/resources/db/migration/

This code assumes the V13 migration has already created dreamzone_country_master.
It uses the JWT worksheet only (country master A28:E187 and calculation cells G1:G2, B11:F14).
The SRB/JV detailed financial worksheets are not implemented in this first stage.

Endpoints:
GET  /api/v1/dreamzone/countries
POST /api/v1/dreamzone/calculations
GET  /api/v1/dreamzone/calculations/my
GET  /api/v1/dreamzone/calculations/{calculationId}

All endpoints expect the existing API-key filter to set WEBSITE_ID. Calculation records are scoped
by WEBSITE_ID and Authentication.getName(). The app must require authentication for the calculation
endpoints. Permission-key enforcement is intentionally not added here because the exact Dream.ZONE
permission keys and role grants have not yet been seeded in the user's database.

Assumptions are currently fixed to JWT!J2:J9 values from the workbook and are snapshotted per row.
The workbook's J6 assumption is stored but not used by formulas in JWT rows 11-14.
Amounts are rounded to 6 decimal places for persistence. Validate these outputs against Excel before
using them for commercial decisions.
