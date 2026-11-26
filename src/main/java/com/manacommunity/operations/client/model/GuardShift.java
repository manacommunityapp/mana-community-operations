package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "guard_shift")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GuardShift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    @Column(name = "shift_date")
    private LocalDate shiftDate;

    @Column(name = "start_time")
    private LocalTime startTime;

    @Enumerated(EnumType.STRING)
    private ShiftStatus status;

    public enum ShiftStatus { SCHEDULED, IN_PROGRESS, COMPLETED, CANCELLED }
}
