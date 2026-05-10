package com.university.lost.found.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "items")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 1000)
    private String description;

    private String imageUrl;   // store image path or URL

    @Column(nullable = false)
    private String location;

    @Column(name = "lost_date")
    private LocalDate lostDate; // when item was lost/found

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ItemType type; // LOST or FOUND

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ItemStatus status = ItemStatus.PENDING; // default

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user; // the student who posted it

    @CreationTimestamp
    private LocalDateTime createdAt;

    public enum ItemType {
        LOST, FOUND
    }

    public enum ItemStatus {
        PENDING,   // waiting for claim or verification
        CLAIMED,   // claimed and approved
        RESOLVED,  // item returned
        CLOSED
    }
}