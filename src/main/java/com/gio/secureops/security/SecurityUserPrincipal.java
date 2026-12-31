package com.gio.secureops.security;

import java.util.Collection;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

public class SecurityUserPrincipal implements UserDetails {
    
    private final Long id;
    private final String email;
    private final String passwordHash;
    private final Collection<? extends GrantedAuthority> grantedAuthorities;

    public SecurityUserPrincipal(
        Long id,
        String email,
        String passwordHash,
        Collection<? extends GrantedAuthority> grantedAuthorities
    ) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.grantedAuthorities = grantedAuthorities;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public String getPassword() {
        return passwordHash;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return grantedAuthorities;
    }
    
    //no need to override isAccountNonExpired, isAccountNonLocker, etc because
    //they are default methods returning true.
}
