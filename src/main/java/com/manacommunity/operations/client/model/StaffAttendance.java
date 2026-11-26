package com.manacommunity.operations.client.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Entity
@Table(name = "staff_attendance")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StaffAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "community_id")
    private Long communityId;

    @Column(name = "staff_community_id")
    private Long staffCommunityId;

    @Column(name = "staff_name")
    private String staffName;

    @Column(name = "shift_date")
    private LocalDate shiftDate;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private AttendanceStatus status;

    public enum AttendanceStatus { CHECKED_IN, CHECKED_OUT, ON_LEAVE, ABSENT }
}
