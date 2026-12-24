package com.arun.jobys.repository;

import com.arun.jobys.entity.JobysUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface JobysUserRepository extends JpaRepository<JobysUser, Long> {
    Optional<JobysUser> readUserByNumberOrEmail(String number, String email);
    Optional<JobysUser> readUserByEmail(String email);
}
