package com.sro.authclient;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Date;
import java.util.List;

public class AuthToken implements UserDetails {

    private final String email;
    private final List<String> roles;
    private final String token;
    private final Date expiration;

    public AuthToken(String email, List<String> roles, String token, Date expiration) {
        this.email = email;
        this.roles = roles;
        this.token = token;
        this.expiration = expiration;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
    }

    @Override
    public String getPassword() {
        return null;
    }

    @Override
    public String getUsername() {
        return email;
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

    public String getEmail() {
        return email;
    }

    public List<String> getRoles() {
        return roles;
    }

    public String getToken() {
        return token;
    }

    public Date getExpiration() {
        return expiration;
    }

    public boolean isExpired() {
        return expiration != null && expiration.before(new Date());
    }

    public boolean isExpired(long toleranceMs) {
        return expiration != null && expiration.before(new Date(System.currentTimeMillis() - toleranceMs));
    }
}
