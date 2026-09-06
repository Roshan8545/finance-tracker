package com.fintrack.entity;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Set;

/**
 * User Entity - Root owner for all tenant-isolated financial records (Pure Java).
 */
@Entity
@Table(name = "users")
public class User extends BaseAuditableEntity {

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "phone", length = 20)
    private String phone;

    @Column(name = "profile_image_url")
    private String profileImageUrl;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "USD";

    @Column(name = "country", length = 50)
    private String country;

    @Column(name = "timezone", nullable = false, length = 50)
    private String timezone = "UTC";

    @Column(name = "is_enabled", nullable = false)
    private boolean isEnabled = true;

    @Column(name = "is_locked", nullable = false)
    private boolean isLocked = false;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    public User() {
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getProfileImage() { return profileImageUrl; }
    public String getProfileImageUrl() { return profileImageUrl; }
    public void setProfileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getCountry() { return country; }
    public void setCountry(String country) { this.country = country; }

    public String getTimezone() { return timezone; }
    public void setTimezone(String timezone) { this.timezone = timezone; }

    public boolean isEnabled() { return isEnabled; }
    public void setEnabled(boolean enabled) { isEnabled = enabled; }

    public boolean isLocked() { return isLocked; }
    public void setLocked(boolean locked) { isLocked = locked; }

    public Set<Role> getRoles() { return roles; }
    public void setRoles(Set<Role> roles) { this.roles = roles; }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private String email;
        private String passwordHash;
        private String fullName;
        private String phone;
        private String profileImageUrl;
        private String currency = "USD";
        private String country;
        private String timezone = "UTC";
        private boolean isEnabled = true;
        private boolean isLocked = false;
        private Set<Role> roles = new HashSet<>();

        public Builder email(String email) { this.email = email; return this; }
        public Builder passwordHash(String passwordHash) { this.passwordHash = passwordHash; return this; }
        public Builder fullName(String fullName) { this.fullName = fullName; return this; }
        public Builder phone(String phone) { this.phone = phone; return this; }
        public Builder profileImageUrl(String profileImageUrl) { this.profileImageUrl = profileImageUrl; return this; }
        public Builder currency(String currency) { this.currency = currency; return this; }
        public Builder country(String country) { this.country = country; return this; }
        public Builder timezone(String timezone) { this.timezone = timezone; return this; }
        public Builder isEnabled(boolean isEnabled) { this.isEnabled = isEnabled; return this; }
        public Builder isLocked(boolean isLocked) { this.isLocked = isLocked; return this; }
        public Builder roles(Set<Role> roles) { this.roles = roles; return this; }

        public User build() {
            User user = new User();
            user.setEmail(this.email);
            user.setPasswordHash(this.passwordHash);
            user.setFullName(this.fullName);
            user.setPhone(this.phone);
            user.setProfileImageUrl(this.profileImageUrl);
            user.setCurrency(this.currency != null ? this.currency : "USD");
            user.setCountry(this.country);
            user.setTimezone(this.timezone != null ? this.timezone : "UTC");
            user.setEnabled(this.isEnabled);
            user.setLocked(this.isLocked);
            user.setRoles(this.roles != null ? this.roles : new HashSet<>());
            return user;
        }
    }
}
