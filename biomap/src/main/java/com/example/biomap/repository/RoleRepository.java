package com.example.biomap.repository;

import com.example.biomap.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {

    //根據角色名稱查詢
    Optional<Role> findByName(String name);
}
