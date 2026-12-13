
INSERT INTO permissions (permission_key, description, module, created_at)
VALUES
-- CATEGORY
('category.create', 'Create categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.view', 'View categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.update', 'Update categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.delete', 'Delete categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.review', 'Review pending categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.approve', 'Approve categories', 'CATEGORY', CURRENT_TIMESTAMP),
('category.reject', 'Reject categories', 'CATEGORY', CURRENT_TIMESTAMP),

-- OPPORTUNITY
('opportunity.create', 'Create opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.view', 'View opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.update', 'Update opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.delete', 'Delete opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.submit', 'Submit opportunities for approval', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.publish', 'Publish opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.close', 'Close opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.review', 'Review pending opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.approve', 'Approve opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.reject', 'Reject opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),
('opportunity.suspend', 'Suspend opportunities', 'OPPORTUNITY', CURRENT_TIMESTAMP),

-- PROPOSAL
('proposal.create', 'Submit proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.view', 'View authorized proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.update', 'Update own proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.withdraw', 'Withdraw own proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.review', 'Review received proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.accept', 'Accept proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.reject', 'Reject proposals', 'PROPOSAL', CURRENT_TIMESTAMP),
('proposal.respond', 'Respond to proposals', 'PROPOSAL', CURRENT_TIMESTAMP),

-- CART
('cart.create', 'Create or initialize a cart', 'CART', CURRENT_TIMESTAMP),
('cart.view', 'View own cart', 'CART', CURRENT_TIMESTAMP),
('cart.add', 'Add items to own cart', 'CART', CURRENT_TIMESTAMP),
('cart.update', 'Update own cart items', 'CART', CURRENT_TIMESTAMP),
('cart.remove', 'Remove items from own cart', 'CART', CURRENT_TIMESTAMP),
('cart.clear', 'Clear own cart', 'CART', CURRENT_TIMESTAMP)

    ON CONFLICT (permission_key) DO NOTHING;
