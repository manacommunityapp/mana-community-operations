package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.StaffAttendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StaffAttendanceRepository extends JpaRepository<StaffAttendance, Long> {
    long countByCommunityIdAndShiftDateAndStatus(Long communityId, LocalDate shiftDate, StaffAttendance.AttendanceStatus status);
    long countByCommunityIdAndShiftDate(Long communityId, LocalDate shiftDate);
    List<StaffAttendance> findByStaffCommunityIdAndDateOrderByStaffNameAsc(Long staffCommunityId, LocalDate date);
}
