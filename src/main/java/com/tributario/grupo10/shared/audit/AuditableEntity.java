package com.tributario.grupo10.shared.audit;

import com.tributario.grupo10.config.AuditProvider;
import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PreUpdate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Getter
@Setter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class AuditableEntity {

    @CreatedDate
    @Column(name = "created_in", updatable = false, nullable = false)
    private LocalDateTime createdIn;

    @CreatedBy
    @Column(name = "created_by", updatable = false, nullable = false)
    private Long createdBy;

    @LastModifiedDate
    @Column(name = "updated_in")
    private LocalDateTime updatedIn;

    @LastModifiedBy
    @Column(name = "updated_by")
    private Long updatedBy;

    @Column(name = "deleted_in")
    private LocalDateTime deletedIn;

    @Column(name = "deleted_by")
    private Long deletedBy;

    @Column(name = "deleted", nullable = false)
    private boolean deleted = false;

    @PreUpdate
    private void onPreUpdate() {
        if (deleted && deletedIn == null) {
            deletedIn = LocalDateTime.now();
            deletedBy = AuditProvider.getCurrentAuditorId();
        }
    }
}
