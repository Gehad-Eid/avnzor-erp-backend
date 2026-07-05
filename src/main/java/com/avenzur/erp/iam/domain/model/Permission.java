package com.avenzur.erp.iam.domain.model;

import com.avenzur.erp.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "permissions", uniqueConstraints = @UniqueConstraint(columnNames = {"module", "action"}))
@Getter
@Setter
@NoArgsConstructor
public class Permission extends BaseEntity {

    @Column(nullable = false)
    private String module;

    @Column(nullable = false)
    private String action;

    private String description;

    public Permission(String module, String action, String description) {
        this.module = module;
        this.action = action;
        this.description = description;
    }

    /** Returns the authority string used in @PreAuthorize, e.g. "sales.create". */
    public String toAuthority() {
        return module + "." + action;
    }
}
