package com.arati.portfolio.tasks;
import jakarta.persistence.*;
import java.time.Instant;
@Entity
@Table(name = "tasks")
public class Task {
    public enum Status { TODO, IN_PROGRESS, DONE }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false) private String ownerEmail;
    @Column(nullable = false) private String title;
    @Column(length = 1000) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable = false) private Status status = Status.TODO;
    @Column(nullable = false) private Instant createdAt = Instant.now();
    protected Task() {}
    public Task(String ownerEmail, String title, String description) {
        this.ownerEmail = ownerEmail; this.title = title; this.description = description;
    }
    public void update(String title, String description, Status status) {
        if (title != null) this.title = title;
        if (description != null) this.description = description;
        if (status != null) this.status = status;
    }
    public Long getId() { return id; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Status getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
}
