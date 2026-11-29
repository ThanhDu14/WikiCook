package com.wikicook.admin.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.wikicook.admin.dto.AdminUserDossierDto;
import com.wikicook.admin.dto.AdminUserDossierDto.InfractionHistoryItemDto;
import com.wikicook.admin.dto.AdminUserPageDto;
import com.wikicook.admin.exception.AdminDomainException;
import com.wikicook.admin.exception.AdminErrorCode;
import com.wikicook.admin.repository.AdminUserQueryRepository;
import com.wikicook.admin.repository.AdminUserQueryRepository.RawUserDossierHeader;
import com.wikicook.admin.repository.AdminUserQueryRepository.RawUserRow;
import com.wikicook.common.security.AccountStatus;
import com.wikicook.common.security.Role;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdminUserQueryServiceTest {

    @Mock
    private AdminUserQueryRepository repository;

    private AdminUserQueryService service;

    @BeforeEach
    void setUp() {
        service = new AdminUserQueryService(repository);
    }

    @Test
    @DisplayName("maskEmail formats standard, single-char, and malformed emails safely without leaking full local-part")
    void maskEmailFormatsCorrectly() {
        assertThat(AdminUserQueryService.maskEmail("nguyen.an@gmail.com")).isEqualTo("n***@gmail.com");
        assertThat(AdminUserQueryService.maskEmail("a@yahoo.vn")).isEqualTo("a***@yahoo.vn");
        assertThat(AdminUserQueryService.maskEmail(null)).isEqualTo("***");
        assertThat(AdminUserQueryService.maskEmail("invalid-email")).isEqualTo("***");
        assertThat(AdminUserQueryService.maskEmail("@domain.com")).isEqualTo("***");
    }

    @Test
    @DisplayName("searchUsers masks every returned email and computes pagination metadata")
    void searchUsersMasksEmailsAndComputesPages() {
        Instant now = Instant.parse("2026-11-28T09:00:00Z");
        RawUserRow raw = new RawUserRow(
                88L, "Nguyễn Văn An", "nguyen.an@gmail.com", "CONTRIBUTOR", "ACTIVE", null, now, 5L);
        when(repository.searchUsers("ng", Role.CONTRIBUTOR, AccountStatus.ACTIVE, 0, 20))
                .thenReturn(List.of(raw));
        when(repository.countUsers("ng", Role.CONTRIBUTOR, AccountStatus.ACTIVE))
                .thenReturn(1L);

        AdminUserPageDto page = service.searchUsers("  ng  ", Role.CONTRIBUTOR, AccountStatus.ACTIVE, 0, 20);

        assertThat(page.items()).hasSize(1);
        assertThat(page.items().getFirst().maskedEmail()).isEqualTo("n***@gmail.com");
        assertThat(page.items().getFirst().publishedRecipeCount()).isEqualTo(5L);
        assertThat(page.totalElements()).isEqualTo(1L);
        assertThat(page.totalPages()).isEqualTo(1);
    }

    @Test
    @DisplayName("getUserDossier combines masked summary with chronological infraction timeline or throws 404")
    void getUserDossierReturnsTimelineOrThrows404() {
        Instant t1 = Instant.parse("2026-11-20T10:00:00Z");
        Instant t2 = Instant.parse("2026-11-25T10:00:00Z");
        RawUserDossierHeader header = new RawUserDossierHeader(
                88L, "Trần Bình", "binh.tran@outlook.com", "MEMBER", "SUSPENDED",
                true, t1, 2L, 7L, 1L, 1L);
        List<InfractionHistoryItemDto> history = List.of(
                new InfractionHistoryItemDto("SANCTION", "SUSPENSION", "Tái phạm spam", t2, t2.plusSeconds(86400), null, null),
                new InfractionHistoryItemDto("MODERATION_ACTION", "WARN", "Cảnh cáo lần 1", t1, null, null, null));

        when(repository.findUserDossierHeader(88L)).thenReturn(Optional.of(header));
        when(repository.findUserInfractionHistory(88L)).thenReturn(history);
        when(repository.findUserDossierHeader(999L)).thenReturn(Optional.empty());

        AdminUserDossierDto dossier = service.getUserDossier(88L);
        assertThat(dossier.maskedEmail()).isEqualTo("b***@outlook.com");
        assertThat(dossier.warningCount()).isEqualTo(1L);
        assertThat(dossier.history()).hasSize(2);
        assertThat(dossier.history().getFirst().entryType()).isEqualTo("SANCTION");

        assertThatThrownBy(() -> service.getUserDossier(999L))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.RESOURCE_NOT_FOUND);
    }

    @Test
    @DisplayName("lookupActorNames deduplicates up to 100 IDs and rejects empty or oversized lists with 400")
    void lookupActorNamesDeduplicatesAndValidatesBounds() {
        when(repository.findActorDisplayNamesByIds(Set.of(1L, 12L)))
                .thenReturn(Map.of(1L, "Quản trị viên", 12L, "Kiểm duyệt viên"));

        Map<Long, String> result = service.lookupActorNames(List.of(1L, 12L, 1L));
        assertThat(result).containsEntry(1L, "Quản trị viên").containsEntry(12L, "Kiểm duyệt viên");

        assertThatThrownBy(() -> service.lookupActorNames(List.of()))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);

        List<Long> tooMany = new ArrayList<>();
        for (long i = 1; i <= 101; i++) {
            tooMany.add(i);
        }
        assertThatThrownBy(() -> service.lookupActorNames(tooMany))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
    }

    @Test
    @DisplayName("lookupActorNames rejects list containing only nulls without hitting repository")
    void lookupActorNamesRejectsNullOnlyList() {
        List<Long> nullList = new ArrayList<>();
        nullList.add(null);
        assertThatThrownBy(() -> service.lookupActorNames(nullList))
                .isInstanceOf(AdminDomainException.class)
                .extracting(ex -> ((AdminDomainException) ex).code())
                .isEqualTo(AdminErrorCode.VALIDATION_ERROR);
        verifyNoInteractions(repository);
    }
}
