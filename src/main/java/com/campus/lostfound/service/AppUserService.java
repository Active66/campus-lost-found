package com.campus.lostfound.service;

import com.campus.lostfound.entity.AppUser;

import java.util.List;
import java.util.Optional;

public interface AppUserService {

    AppUser register(String username, String password, String displayName);

    Optional<AppUser> findByUsername(String username);

    Optional<AppUser> findById(Long id);

    boolean checkPassword(AppUser user, String rawPassword);

    List<AppUser> listAll();

    /** 切换普通用户 / 管理员角色 */
    AppUser toggleRole(Long userId);
}
