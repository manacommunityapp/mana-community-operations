package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "committee_elections")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CommitteeElection {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    private String status;
}
