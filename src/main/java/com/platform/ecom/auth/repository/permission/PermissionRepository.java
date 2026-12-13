package com.platform.ecom.auth.repository.permission;

import com.platform.ecom.auth.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PermissionRepository extends JpaRepository<Permission , Long> {

    Optional<Permission> findByPermissionKey(String permissionKey);

    boolean existsByPermissionKey(String permissionKey);

    List<Permission> findByModule(String module);

    List<Permission> findAllByPermissionKeyIn(
            List<String> permissionKeys
    );



    List<Permission> findAllByModuleIgnoreCase(String module);

    List<Permission> findAllByIdIn(List<Long> ids);

    List<Permission> findAllByOrderByModuleAscPermissionKeyAsc();




}
