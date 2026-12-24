package com.manacommunity.operations.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class HrEmployeeService {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Verifies that the authenticated Mana user is an active (non-exited) employee
     * of the target organization and returns their organization-scoped employee ID.
     */
    public Long resolveAndVerifyMembership(Long orgId, Long manaUserId) {
        if (orgId == null || manaUserId == null) {
            throw new AccessDeniedException("Organization and user identity are required");
        }
        List<Long> employeeIds = jdbcTemplate.query(
                "SELECT id FROM hr_employees WHERE organization_id = ? AND mana_user_id = ? "
                        + "AND (employment_status IS NULL OR employment_status NOT IN ('TERMINATED', 'RESIGNED', 'RETIRED'))",
                (rs, rowNum) -> rs.getLong("id"),
                orgId,
                manaUserId
        );
        if (employeeIds.isEmpty()) {
            log.warn("Denied MW access: userId={} is not an active member of orgId={}", manaUserId, orgId);
            throw new AccessDeniedException("Not an active member of this organization");
        }
        return employeeIds.get(0);
    }

    /**
     * Verifies both active organization membership and an HR/Manager role in hr_employee_roles.
     */
    public void verifyManagerAccess(Long orgId, Long manaUserId) {
        Long employeeId = resolveAndVerifyMembership(orgId, manaUserId);
        Integer roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM hr_employee_roles WHERE organization_id = ? AND employee_id = ? "
                        + "AND role IN ('HR_ADMIN', 'HR_MANAGER', 'MANAGER') AND is_active = true",
                Integer.class,
                orgId,
                employeeId
        );
        if (roleCount == null || roleCount == 0) {
            log.warn("Denied MW manager action: userId={} employeeId={} lacks manager role in orgId={}",
                    manaUserId, employeeId, orgId);
            throw new AccessDeniedException("Manager or HR Admin role required for this organization");
        }
    }
}
