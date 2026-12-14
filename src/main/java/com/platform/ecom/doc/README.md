# Marketplace API Documentation

This folder contains one Markdown document per API module:

1. `01-cart-api.md`
2. `02-category-api.md`
3. `03-opportunity-api.md`
4. `04-opportunity-proposal-api.md`

## Important
These documents are based on the controller and DTO source shared so far. Items explicitly marked pending must be verified from source before treating this as a final integration contract. In particular:
- Cart: `AddCartItemRequest`
- Proposal: `OpportunityProposalResponseDto` and `ProposalStatus`
- Category: `CategoryStatus`
- Opportunity: `OpportunityStatus`, `PublicationMode`, and `MediaAttachmentResponseDto`
- All modules: exact website API-key header and global error response format

Example JSON values are illustrative where noted. Confirm actual behavior with Postman against the deployed API before using these documents as the final WordPress integration specification.
