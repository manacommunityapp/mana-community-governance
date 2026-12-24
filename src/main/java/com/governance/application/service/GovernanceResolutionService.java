package com.governance.application.service;

import com.governance.domain.resolution.model.GovernanceResolution;
import com.governance.domain.resolution.model.ResolutionActionItem;
import com.governance.domain.resolution.repository.ActionItemRepository;
import com.governance.domain.resolution.repository.ResolutionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceResolutionService {

    private final ResolutionRepository resolutionRepository;
    private final ActionItemRepository actionItemRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public List<GovernanceResolution> getAllResolutions(Long communityId) {
        List<GovernanceResolution> list = resolutionRepository.findByCommunityIdOrderByPassedDateDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return List.of(seedSampleResolution(communityId));
        }
        return list;
    }

    @Transactional(readOnly = true)
    public GovernanceResolution getResolutionById(UUID id) {
        return resolutionRepository.findById(id).orElse(null);
    }

    @Transactional
    public GovernanceResolution createResolution(Long communityId, GovernanceResolution res) {
        res.setCommunityId(communityId);
        if (res.getResolutionCode() == null || res.getResolutionCode().isBlank()) {
            res.setResolutionCode("RES-" + LocalDate.now().getYear() + "-" + String.format("%04d", (int)(Math.random() * 9000 + 1000)));
        }
        res.setPassedDate(LocalDate.now());
        res.setPublished(true);
        return resolutionRepository.save(res);
    }

    @Transactional(readOnly = true)
    public ResolutionActionItem getActionItemById(UUID actionId) {
        return actionItemRepository.findById(actionId).orElse(null);
    }

    @Transactional
    public ResolutionActionItem addActionItem(UUID resolutionId, ResolutionActionItem item) {
        GovernanceResolution res = resolutionRepository.findById(resolutionId)
                .orElseThrow(() -> new IllegalArgumentException("Resolution not found: " + resolutionId));
        item.setResolution(res);
        return actionItemRepository.save(item);
    }

    @Transactional
    public ResolutionActionItem updateActionStatus(UUID actionId, ResolutionActionItem.ActionItemStatus newStatus, BigDecimal actualExpense, String notes) {
        ResolutionActionItem item = actionItemRepository.findById(actionId)
                .orElseThrow(() -> new IllegalArgumentException("Action item not found: " + actionId));
        item.setStatus(newStatus);
        if (actualExpense != null) item.setActualExpense(actualExpense);
        if (notes != null) item.setCompletionNotes(notes);
        return actionItemRepository.save(item);
    }

    private GovernanceResolution seedSampleResolution(Long communityId) {
        GovernanceResolution res = GovernanceResolution.builder()
                .resolutionCode("RES-2026-0042")
                .title("Approval of Basement EV Fast-Charging Station Installation & Vendor SLA")
                .result(GovernanceResolution.ResolutionResult.APPROVED)
                .resolutionSummary("The General Body hereby resolves to approve ₹8,50,000 for the procurement and commissioning of 12 dedicated EV chargers in Basement 1 & 2. Facility Management is directed to float RFPs and complete installation by 30 Nov 2026.")
                .votesFor(612)
                .votesAgainst(143)
                .votesAbstained(27)
                .totalVotesCast(782)
                .passedDate(LocalDate.now().minusDays(10))
                .approvedBudget(BigDecimal.valueOf(850000.00))
                .financeBudgetCode("BDG-CAPEX-2026-EV01")
                .isPublished(true)
                .build();
        res.setCommunityId(communityId);

        ResolutionActionItem a1 = ResolutionActionItem.builder()
                .resolution(res)
                .title("Obtain 3 Comparative Vendor Quotations (Tata Power, Statiq, Ather)")
                .ownerName("Facility Operations / Arjun Rao")
                .ownerRole("Operations Lead")
                .dueDate(LocalDate.now().plusDays(10))
                .status(ResolutionActionItem.ActionItemStatus.COMPLETED)
                .estimatedBudget(BigDecimal.valueOf(25000.00))
                .actualExpense(BigDecimal.valueOf(20000.00))
                .completionNotes("Quotations received and evaluated in joint committee meeting.")
                .build();

        ResolutionActionItem a2 = ResolutionActionItem.builder()
                .resolution(res)
                .title("Finalize Vendor Contract & Sanction Electrical Load with BESCOM")
                .ownerName("Executive Committee / Sandeep K.")
                .ownerRole("President")
                .dueDate(LocalDate.now().plusDays(20))
                .status(ResolutionActionItem.ActionItemStatus.IN_PROGRESS)
                .estimatedBudget(BigDecimal.valueOf(450000.00))
                .build();

        ResolutionActionItem a3 = ResolutionActionItem.builder()
                .resolution(res)
                .title("Civil Cabling, Mounting & RFID Resident Access Provisioning")
                .ownerName("Lead Electrical Contractor")
                .ownerRole("Vendor Technical Partner")
                .dueDate(LocalDate.now().plusDays(35))
                .status(ResolutionActionItem.ActionItemStatus.OPEN)
                .estimatedBudget(BigDecimal.valueOf(375000.00))
                .build();

        res.getActionItems().addAll(List.of(a1, a2, a3));
        return resolutionRepository.save(res);
    }
}
