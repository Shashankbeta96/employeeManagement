package org.employeeManagement.employeemanagement.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Table(name = "idempotency_records",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "idempotency_key")})

@Entity
public class IdempotencyRecord {

    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Id
    private long id;
    private String idempotencyKey;
    private String response;
    private LocalDateTime createdAt;
    @Enumerated(EnumType.STRING)
    private IdempotencyStatus status;
    private String requestHash;

    public IdempotencyRecord() {

    }

    public String idempotencyKey() {
        return idempotencyKey;
    }

    public void setIdempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public IdempotencyStatus getStatus() {
        return status;
    }

    public void setStatus(IdempotencyStatus status) {
        this.status = status;
    }

    public String getRequestHash() {
        return requestHash;
    }

    public void setRequestHash(String requestHash) {
        this.requestHash = requestHash;
    }
}
