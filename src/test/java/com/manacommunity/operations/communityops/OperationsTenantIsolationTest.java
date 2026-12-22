package com.manacommunity.operations.communityops;

import com.manacommunity.common.exception.UnauthorizedActionException;
import com.manacommunity.common.model.Community;
import com.manacommunity.common.user.model.AppUser;
import com.manacommunity.common.user.security.UserPrincipal;
import com.manacommunity.operations.communityops.asset.*;
import com.manacommunity.operations.communityops.attendance.StaffAttendanceService;
import com.manacommunity.operations.communityops.attendance.StaffLeaveRequest;
import com.manacommunity.operations.communityops.attendance.StaffLeaveRequestRepository;
import com.manacommunity.operations.communityops.attendance.StaffShiftRepository;
import com.manacommunity.operations.communityops.manager.CommunityManagerController;
import com.manacommunity.operations.communityops.manager.CommunityManagerService;
import com.manacommunity.operations.communityops.move.*;
import com.manacommunity.operations.communityops.parcel.*;
import com.manacommunity.operations.communityops.pass.*;
import com.manacommunity.operations.communityops.watchlist.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OperationsTenantIsolationTest {

    @Mock
    private ParcelLogRepository parcelLogRepository;
    @Mock
    private DigitalPassRepository digitalPassRepository;
    @Mock
    private WatchlistEntryRepository watchlistEntryRepository;
    @Mock
    private MoveRequestRepository moveRequestRepository;
    @Mock
    private MoveChecklistItemRepository moveChecklistItemRepository;
    @Mock
    private MoveChecklistCompletionRepository moveChecklistCompletionRepository;
    @Mock
    private CommunityAssetRepository assetRepository;
    @Mock
    private AssetMaintenanceScheduleRepository scheduleRepository;
    @Mock
    private AssetMaintenanceLogRepository assetLogRepository;
    @Mock
    private StaffShiftRepository shiftRepository;
    @Mock
    private StaffLeaveRequestRepository leaveRepository;
    @Mock
    private CommunityManagerService communityManagerService;

    private UserPrincipal principal(Long userId, Long communityId, String role) {
        Community community = new Community();
        community.setId(communityId);
        AppUser user = new AppUser();
        user.setId(userId);
        user.setRole(role);
        user.setCommunity(community);
        return new UserPrincipal(
                userId,
                "user" + userId + "@mana.test",
                "hash",
                List.of(new SimpleGrantedAuthority("ROLE_" + role)),
                user
        );
    }

    @Test
    void parcelAndDigitalPassRejectCrossCommunityAndNonOwnerAccess() {
        ParcelService parcelService = new ParcelService(parcelLogRepository);
        when(parcelLogRepository.findById(10L)).thenReturn(Optional.of(
                ParcelLog.builder().id(10L).communityId(2L).residentUserId(200L).pickupOtp("123456").build()));
        assertThrows(UnauthorizedActionException.class,
                () -> parcelService.acknowledge(10L, 200L, 1L, false, "123456"));

        when(parcelLogRepository.findById(11L)).thenReturn(Optional.of(
                ParcelLog.builder().id(11L).communityId(1L).residentUserId(200L).pickupOtp("123456").build()));
        assertThrows(UnauthorizedActionException.class,
                () -> parcelService.acknowledge(11L, 10L, 1L, false, "123456"));

        DigitalPassService passService = new DigitalPassService(digitalPassRepository);
        when(digitalPassRepository.findByToken("tok-2")).thenReturn(Optional.of(
                DigitalPass.builder().id(5L).communityId(2L).createdBy(200L).token("tok-2").build()));
        assertThrows(UnauthorizedActionException.class,
                () -> passService.scan("tok-2", 99L, 1L));

        when(digitalPassRepository.findById(6L)).thenReturn(Optional.of(
                DigitalPass.builder().id(6L).communityId(1L).createdBy(200L).build()));
        assertThrows(UnauthorizedActionException.class,
                () -> passService.revoke(6L, 10L, 1L, false));
    }

    @Test
    void moveAssetWatchlistAndLeaveRejectCrossCommunityAccess() {
        MoveRequestService moveService = new MoveRequestService(
                moveRequestRepository, moveChecklistItemRepository, moveChecklistCompletionRepository);
        when(moveRequestRepository.findById(30L)).thenReturn(Optional.of(
                MoveRequest.builder().id(30L).communityId(2L).residentUserId(200L).build()));
        assertThrows(UnauthorizedActionException.class,
                () -> moveService.approve(30L, 1L, 1L, "ok"));
        assertThrows(UnauthorizedActionException.class,
                () -> moveService.getChecklist(30L, 200L, 1L, false));

        AssetMaintenanceService assetService = new AssetMaintenanceService(
                assetRepository, scheduleRepository, assetLogRepository);
        when(assetRepository.findById(40L)).thenReturn(Optional.of(
                CommunityAsset.builder().id(40L).communityId(2L).name("Lift 1").build()));
        assertThrows(UnauthorizedActionException.class,
                () -> assetService.getHistory(40L, 1L));

        WatchlistService watchlistService = new WatchlistService(watchlistEntryRepository);
        when(watchlistEntryRepository.findById(50L)).thenReturn(Optional.of(
                WatchlistEntry.builder().id(50L).communityId(2L).build()));
        assertThrows(UnauthorizedActionException.class,
                () -> watchlistService.deactivate(50L, 1L, 1L));

        StaffAttendanceService attendanceService = new StaffAttendanceService(shiftRepository, leaveRepository);
        when(leaveRepository.findById(60L)).thenReturn(Optional.of(
                StaffLeaveRequest.builder().id(60L).communityId(2L).build()));
        assertThrows(UnauthorizedActionException.class,
                () -> attendanceService.reviewLeave(60L, 1L, 1L, true, "ok"));
    }

    @Test
    void communityManagerRejectsCrossCommunitySnapshotRequest() {
        CommunityManagerController controller = new CommunityManagerController(communityManagerService);
        UserPrincipal adminComm1 = principal(10L, 1L, "COMMUNITY_ADMIN");
        assertThrows(UnauthorizedActionException.class, () -> controller.getSnapshot(2L, adminComm1));
        assertThrows(UnauthorizedActionException.class, () -> controller.refreshSnapshot(2L, adminComm1));
    }
}
