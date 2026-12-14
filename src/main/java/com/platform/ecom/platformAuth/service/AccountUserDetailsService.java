package com.platform.ecom.platformAuth.service;

import com.platform.ecom.auth.repository.UserRepository;
import com.platform.ecom.auth.service.CustomDetailsService;
import com.platform.ecom.platform.entity.PlatformOwner;
import com.platform.ecom.platform.repository.PlatformOwnerRepository;
import com.platform.ecom.website.website.access.AccountUserPrincipal;
import com.platform.ecom.website.website_member.entity.MemberAccountType;
import com.platform.ecom.website_developer.entity.DeveloperStatus;
import com.platform.ecom.website_developer.entity.WebsiteDeveloper;
import com.platform.ecom.website_developer.repository.WebsiteDeveloperRepository;
import com.platform.ecom.website_owner.entity.WebsiteOwner;
import com.platform.ecom.website_owner.repository.WebsiteOwnerRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountUserDetailsService {
    private final UserRepository userRepository;
    private final CustomDetailsService customDetailsService;
    private final PlatformOwnerRepository platformOwnerRepository;
    private final WebsiteDeveloperRepository websiteDeveloperRepository;
    private final WebsiteOwnerRepository websiteOwnerRepository;

    public AccountUserDetailsService(
            UserRepository userRepository, CustomDetailsService customDetailsService,
            PlatformOwnerRepository platformOwnerRepository,
            WebsiteDeveloperRepository websiteDeveloperRepository,
            WebsiteOwnerRepository websiteOwnerRepository
    ) {
        this.userRepository = userRepository;
        this.customDetailsService = customDetailsService;
        this.platformOwnerRepository = platformOwnerRepository;
        this.websiteDeveloperRepository = websiteDeveloperRepository;
        this.websiteOwnerRepository = websiteOwnerRepository;
    }

    public UserDetails loadUser(String email, String accountType) {

        return switch (accountType) {

            case "USER" ->  {
                com.platform.ecom.auth.entity.User account =
                        userRepository.findWithRolesAndPermissionsByEmail(email)
                                .orElseThrow(() ->
                                        new UsernameNotFoundException(
                                                "User not found"
                                        )
                                );

                List<SimpleGrantedAuthority> authorities =
                        account.getRoles().stream()
                                .map(role -> new SimpleGrantedAuthority(
                                        "ROLE_" + role.getRoleCode()
                                ))
                                .toList();

                yield new AccountUserPrincipal(
                        account.getId(),
                        account.getEmail(),
                        account.getPassword(),
                        MemberAccountType.USER,
                        account.isEnabled(),
                        authorities
                );
            }



            case "PLATFORM_OWNER" -> {
                PlatformOwner owner = platformOwnerRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new UsernameNotFoundException("Platform owner not found"));

                yield User.withUsername(owner.getEmail())
                        .password(owner.getPassword())
                        .authorities("ROLE_PLATFORM_OWNER")
                        .disabled(!owner.isEnabled())
                        .build();
            }

            case "WEBSITE_DEVELOPER" -> {
                WebsiteDeveloper developer =
                        websiteDeveloperRepository.findByEmail(email)
                                .orElseThrow(() ->
                                        new UsernameNotFoundException("Website developer not found"));

                boolean active = developer.isEmailVerified()
                        && developer.getStatus() == DeveloperStatus.ACTIVE;

                yield new AccountUserPrincipal(
                        developer.getId(),
                        developer.getEmail(),
                        developer.getPassword(),
                        MemberAccountType.WEBSITE_DEVELOPER,
                        active,
                        List.of(new SimpleGrantedAuthority("ROLE_WEBSITE_DEVELOPER"))
                );
            }

            case "WEBSITE_OWNER" -> {
                WebsiteOwner owner = websiteOwnerRepository.findByEmail(email)
                        .orElseThrow(() ->
                                new UsernameNotFoundException("Website owner not found"));

                boolean active = owner.isEnabled() && owner.isEmailVerified();

                yield User.withUsername(owner.getEmail())
                        .password(owner.getPassword())
                        .authorities("ROLE_WEBSITE_OWNER")
                        .disabled(!active)
                        .build();
            }

            default -> throw new UsernameNotFoundException(
                    "Unsupported account type"
            );
        };
    }
}
