package com.wikicook.admin.repository;

import com.wikicook.admin.domain.ModerationAction;
import com.wikicook.admin.domain.ModerationActionType;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ModerationActionRepository extends JpaRepository<ModerationAction, Long> {

    long countByTargetUserIdAndAction(Long targetUserId, ModerationActionType action);

    List<ModerationAction> findByTargetUserIdOrderByCreatedAtDesc(Long targetUserId);
}
