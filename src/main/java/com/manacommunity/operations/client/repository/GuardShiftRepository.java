package com.manacommunity.operations.client.repository;

import com.manacommunity.operations.client.model.GuardShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface GuardShiftRepository extends JpaRepository<GuardShift, Long> {
    long countByCommunityIdAndShiftDateAndStatus(Long communityId, LocalDate shiftDate, GuardShift.ShiftStatus status);
    long countByCommunityIdAndShiftDate(Long communityId, LocalDate shiftDate);
    List<GuardShift> findByCommunityIdAndShiftDateOrderByStartTimeAsc(Long communityId, LocalDate shiftDate);
}
