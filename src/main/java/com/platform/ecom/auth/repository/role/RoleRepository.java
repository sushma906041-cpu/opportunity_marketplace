package com.platform.ecom.auth.repository.role;

import com.platform.ecom.auth.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    List<Role> findAllByWebsiteIdAndEnabledTrue(Long websiteId);

    Optional<Role> findByIdAndWebsiteId(Long id, Long websiteId);

    Optional<Role> findByWebsiteIdAndRoleCode(
            Long websiteId,
            String roleCode
    );

    boolean existsByWebsiteIdAndRoleCode(
            Long websiteId,
            String roleCode
    );

    boolean existsByWebsiteIdAndNameIgnoreCase(
            Long websiteId,
            String name
    );

    List<Role> findAllByWebsiteIsNullAndEnabledTrue();

    Optional<Role> findByRoleCodeAndWebsiteIsNull(String roleCode);

    List<Role> findAllByWebsiteIdOrderByCreatedAtDesc(Long websiteId);



    boolean existsByWebsiteIdAndRoleCodeAndIdNot(
            Long websiteId,
            String roleCode,
            Long id
    );

    @Query("""
        SELECT COUNT(u)
        FROM User u
        JOIN u.roles r
        WHERE r.id = :roleId
    """)
    long countUsersAssignedToRole(@Param("roleId") Long roleId);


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

    //User → Role → Website → Permission


}
