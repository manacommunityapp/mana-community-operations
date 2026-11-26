package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_journal")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditJournalEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    @Enumerated(EnumType.STRING)
    private AuditCategory category;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}
