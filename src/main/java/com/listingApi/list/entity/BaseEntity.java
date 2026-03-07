package com.listingApi.list.entity;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseEntity {

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    protected LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    protected LocalDateTime updatedAt;

    protected BaseEntity() {}

//    @PrePersist
//    public void onCreate(){
//        LocalDateTime now = LocalDateTime.now();
//        this.createdAt = now;
//        this.updatedAt = now;
//    }
//
//    @PreUpdate
//    public void onUpdate(){
//        this.updatedAt = LocalDateTime.now();
//    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}

/*
@MappedSuperclass
What it means

@MappedSuperclass tells JPA that:
This class is not an entity itself, but its fields should be inherited by entity classes.
So:
No table will be created for this class(The fields are merged into the child entity table.)
The fields inside this class will become columns in the child entity tables
Why it is used

It helps when multiple entities need common fields, for example:
createdAt
updatedAt
createdBy
updatedBy
Instead of repeating them in every entity.

@EntityListeners(AuditingEntityListener.class)
What it means

This tells JPA:
When certain lifecycle events happen on this entity, call the AuditingEntityListener.
A listener is a class that listens to entity events like:
INSERT
UPDATE
DELETE
LOAD

Lifecycle events in JPA

Some common events:

@PrePersist
@PostPersist
@PreUpdate
@PostUpdate
@PreRemove

Spring provides a built-in listener:
AuditingEntityListener
This listener automatically manages auditing fields.

What the listener does
It automatically fills fields annotated with:
@CreatedDate
@LastModifiedDate
@CreatedBy
@LastModifiedBy
So you do not need to manually write lifecycle methods.

@CreatedDate
private LocalDateTime createdAt;
What it does

@CreatedDate marks a field that should store the timestamp when the entity is first created.
When an entity is saved for the first time:
repository.save(entity)
Spring automatically sets:
createdAt = current timestamp

@LastModifiedDate
private LocalDateTime updatedAt;
What it does

This field stores the timestamp of the last update.
Whenever the entity is updated:
repository.save(entity)
Spring automatically updates:
updatedAt = current timestamp
 */
