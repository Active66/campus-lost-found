package com.campus.lostfound.repository;

import com.campus.lostfound.entity.AppUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AppUserRepository extends JpaRepository<AppUser, Long> {

    Optional<AppUser> findByUsername(String username);

    boolean existsByUsername(String username);

    /** 用户列表：管理后台与个人中心使用 */
    List<AppUser> findAllByOrderByIdAsc();
}
