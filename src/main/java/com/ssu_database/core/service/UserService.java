package com.ssu_database.core.service;

import com.ssu_database.core.domain.User;
import com.ssu_database.core.dto.request.UserCreateRequest;
import com.ssu_database.core.dto.request.UserUpdateRequest;
import com.ssu_database.core.dto.response.UserResponse;

public interface UserService {

    UserResponse findById(Long id);

    UserResponse findByEmail(String email);

    UserResponse findByName(String name);

    UserResponse create(UserCreateRequest request);

    UserResponse update(Long userId, Long id, UserUpdateRequest request);

    UserResponse getMyInfo(Long userId);

    void delete(Long userId, Long id);

}
