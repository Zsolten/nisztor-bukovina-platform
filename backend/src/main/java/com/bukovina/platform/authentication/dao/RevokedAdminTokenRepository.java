package com.bukovina.platform.authentication.dao;

import com.bukovina.platform.authentication.model.RevokedAdminToken;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RevokedAdminTokenRepository extends JpaRepository<RevokedAdminToken, UUID> {}
