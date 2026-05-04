package com.xch.myblog.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class JwtPrincipal implements UserDetails {
    private final Long uid;
    private final String username;
    private final String role;
    private final Collection<? extends GrantedAuthority> authorities;

    public JwtPrincipal(Long uid, String username, String role, Collection<? extends GrantedAuthority> authorities) {
        this.uid = uid;
        this.username = username;
        this.role = role;
        this.authorities = authorities;
    }

    public Long getUid() {
        return uid;
    }

    public String getRole() {
        return role;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }
}

