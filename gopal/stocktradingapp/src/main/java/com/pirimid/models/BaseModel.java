package com.pirimid.models;


import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.Date;
import java.util.UUID;


@Getter
@EntityListeners(AuditingEntityListener.class)
@MappedSuperclass
public class BaseModel {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;

    @Column(nullable = false, updatable = false)
    @CreatedDate // this annotation tells spring that only handles for create obj.
    protected Date createdAt;

    @Column(nullable = false)
    @LastModifiedDate // this annotation tells spring that only handle for Last update obj.
    protected Date updatedAt;

}
