package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "visitor_pass")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitorPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    @Enumerated(EnumType.STRING)
    private PassStatus status;

    public enum PassStatus { PENDING, APPROVED, EXPECTED, CHECKED_IN, CHECKED_OUT, REJECTED, EXPIRED, LEAVE_AT_GATE, DENIED, CANCELLED }
}
