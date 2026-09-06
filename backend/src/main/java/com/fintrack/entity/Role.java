package com.fintrack.entity;

import com.fintrack.entity.enums.RoleType;
import jakarta.persistence.*;

/**
 * Security Role Entity (Pure Java)
 */
@Entity
@Table(name = "roles")
public class Role extends BaseAuditableEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "name", nullable = false, unique = true, length = 50)
    private RoleType name;

    public Role() {
    }

    public Role(RoleType name) {
        this.name = name;
    }

    public RoleType getName() {
        return name;
    }

    public void setName(RoleType name) {
        this.name = name;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private RoleType name;

        public Builder name(RoleType name) {
            this.name = name;
            return this;
        }

        public Role build() {
            Role role = new Role();
            role.setName(this.name);
            return role;
        }
    }
}
