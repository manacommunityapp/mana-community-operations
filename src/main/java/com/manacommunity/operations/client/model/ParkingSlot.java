package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "parking_slot")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ParkingSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;
}
