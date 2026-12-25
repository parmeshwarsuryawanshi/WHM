package com.warehouseos.identity.application;

import com.warehouseos.identity.domain.AppUser;
import com.warehouseos.identity.domain.PasswordHasher;
import com.warehouseos.identity.infrastructure.AppUserRepository;
import com.warehouseos.shared.api.WosErrorCode;
import com.warehouseos.shared.api.WosException;
import com.warehouseos.shared.security.TenantScopeGuard;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final AppUserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final TenantScopeGuard scopeGuard;

    public UserService(
            AppUserRepository userRepository,
            PasswordHasher passwordHasher,
            TenantScopeGuard scopeGuard) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.scopeGuard = scopeGuard;
    }

    @Transactional
    public AppUser registerUser(String email, String rawPassword, String fullName, AppUser.Status initialStatus) {
        UUID tenantId = scopeGuard.requireTenant().value();
        String normalizedEmail = email.trim().toLowerCase();
        if (userRepository.existsByTenantIdAndEmail(tenantId, normalizedEmail)) {
            throw new WosException(WosErrorCode.IDEMPOTENCY_CONFLICT, "User email already exists in tenant: " + normalizedEmail);
        }
        String hash = passwordHasher.hash(rawPassword);
        AppUser user = new AppUser(UUID.randomUUID(), tenantId, normalizedEmail, hash, fullName.trim(), initialStatus);
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public AppUser authenticate(UUID tenantId, String email, String rawPassword) {
        String normalizedEmail = email.trim().toLowerCase();
        AppUser user = userRepository.findByTenantIdAndEmail(tenantId, normalizedEmail)
                .orElseThrow(() -> new WosException(WosErrorCode.UNAUTHORIZED, "Invalid email or password."));
        if (user.getStatus() != AppUser.Status.ACTIVE) {
            throw new WosException(WosErrorCode.FORBIDDEN, "User account is not active.");
        }
        if (!passwordHasher.verify(rawPassword, user.getPasswordHash())) {
            throw new WosException(WosErrorCode.UNAUTHORIZED, "Invalid email or password.");
        }
        return user;
    }

    @Transactional(readOnly = true)
    public List<AppUser> listUsers() {
        return userRepository.findAllByTenantId(scopeGuard.requireTenant().value());
    }
}
