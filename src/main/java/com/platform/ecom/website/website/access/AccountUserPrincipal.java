package com.platform.ecom.website.website.access;

import com.platform.ecom.website.website_member.entity.MemberAccountType;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class AccountUserPrincipal implements UserDetails , WebsiteMemberIdentity , WebsiteUserIdentity {

    private final Long accountId;
    private final String email;
    private final String password;
    private final MemberAccountType accountType;
    private final boolean enabled;
    private final Collection<? extends GrantedAuthority> authorities;

    public AccountUserPrincipal(
            Long accountId,
            String email,
            String password,
            MemberAccountType accountType,
            boolean enabled,
            Collection<? extends GrantedAuthority> authorities
    ) {
        this.accountId = accountId;
        this.email = email;
        this.password = password;
        this.accountType = accountType;
        this.enabled = enabled;
        this.authorities = authorities;
    }


    public Long getUserId() {
        if (accountType != MemberAccountType.USER) {
            return null;
        }
        return accountId;
    }

    @Override
    public Long getAccountId() {
        return accountId;
    }

    @Override
    public MemberAccountType getAccountType() {
        return accountType;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return enabled;
    }
}
