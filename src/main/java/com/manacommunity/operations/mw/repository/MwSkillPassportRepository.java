package com.manacommunity.operations.mw.repository;

import com.manacommunity.operations.mw.entity.MwSkillPassport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MwSkillPassportRepository extends JpaRepository<MwSkillPassport, Long> {
    Optional<MwSkillPassport> findByManaUserId(Long manaUserId);
    List<MwSkillPassport> findByIsPublicTrue();
}
