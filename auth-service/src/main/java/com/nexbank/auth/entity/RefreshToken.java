package com.nexbank.auth.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table (name = "refresh_tokens")
public class RefreshToken extends BaseEntity {

    // SHA-256 hash of the token, never the token itself
    @Column (nullable = false, unique = true, length = 64)
    private String tokenHash;

    @ManyToOne (fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private User user;
  
    @Column (nullable=false)
    private Instant expiresAt;

    @Column (nullable=false)
    private boolean revoked = false;

    protected RefreshToken(){
        // required by JPA
    }
    
public RefreshToken(String tokenHash, User user,Instant expiresAt){

    this.tokenHash = tokenHash;
    this.user = user;
    this.expiresAt = expiresAt; 

}
public String getTokenHash(){
    return tokenHash;
}

public User getUser(){
    return user;
}

public Instant getExpiresAt(){
    return expiresAt;
}

public boolean isRevoked(){
    return revoked;
}

public void setRevoked(boolean revoked){
    this.revoked = revoked;
}

}
