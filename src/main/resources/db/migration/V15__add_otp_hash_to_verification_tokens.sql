
-- Add OTP hash column
ALTER TABLE verification_tokens
    ADD COLUMN otp_hash VARCHAR(64);

-- Allow NULL token_hash for OTP-only verification records
ALTER TABLE verification_tokens
    ALTER COLUMN token_hash DROP NOT NULL;
