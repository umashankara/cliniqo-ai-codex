package com.cliniqo.common.security;

import com.cliniqo.auth.entity.User;
import com.cliniqo.auth.enums.UserRole;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class UserPrincipal implements UserDetails {
    private final UUID id;
    private final UUID clinicId;
    private final String email;
    private final String passwordHash;
    private final String fullName;
    private final UserRole role;
    private final boolean active;

    public UserPrincipal(User user) {
        id = user.getId();
        clinicId = user.getClinicId();
        email = user.getEmail();
        passwordHash = user.getPasswordHash();
        fullName = user.getFullName();
        role = user.getRole();
        active = user.getActive();
    }

    public UUID getId() { return id; }
    public UUID getClinicId() { return clinicId; }
    public String getFullName() { return fullName; }
    public UserRole getRole() { return role; }
    @Override public Collection<? extends GrantedAuthority> getAuthorities() { return List.of(new SimpleGrantedAuthority("ROLE_" + role.name())); }
    @Override public String getPassword() { return passwordHash; }
    @Override public String getUsername() { return email; }
    @Override public boolean isAccountNonExpired() { return active; }
    @Override public boolean isAccountNonLocked() { return active; }
    @Override public boolean isCredentialsNonExpired() { return active; }
    @Override public boolean isEnabled() { return active; }
}
