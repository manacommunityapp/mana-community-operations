package com.manacommunity.operations.mw.repository;

import com.manacommunity.operations.mw.entity.MwPassportSkill;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MwPassportSkillRepository extends JpaRepository<MwPassportSkill, Long> {
    List<MwPassportSkill> findByPassportId(Long passportId);
    List<MwPassportSkill> findByPassportIdAndSkillNameContainingIgnoreCase(Long passportId, String skill);
}
