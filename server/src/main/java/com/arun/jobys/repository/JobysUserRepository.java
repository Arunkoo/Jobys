package com.arun.jobys.repository;

import com.arun.jobys.entity.JobysUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JobysUserRepository extends JpaRepository<JobysUser, Long> {
    //TODO: write abstraction...
}
