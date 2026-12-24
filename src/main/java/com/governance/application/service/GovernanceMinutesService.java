package com.governance.application.service;

import com.governance.domain.minutes.model.GovernanceMinutes;
import com.governance.domain.minutes.repository.MinutesRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class GovernanceMinutesService {

    private final MinutesRepository minutesRepository;
    private final DemoData demoData;

    @Transactional(readOnly = true)
    public List<GovernanceMinutes> getAllMinutes(Long communityId) {
        List<GovernanceMinutes> list = minutesRepository.findByCommunityIdOrderByMeetingDateDesc(communityId);
        if (list.isEmpty() && demoData.isFor(communityId)) {
            return List.of(seedSampleMinutes(communityId));
        }
        return list;
    }

    @Transactional(readOnly = true)
    public GovernanceMinutes getMinutesById(UUID id) {
        return minutesRepository.findById(id).orElse(null);
    }

    @Transactional
    public GovernanceMinutes saveMinutes(Long communityId, GovernanceMinutes minutes) {
        minutes.setCommunityId(communityId);
        // New minutes are always an unsigned draft; signing happens on publication.
        minutes.setPublished(false);
        minutes.setPublishedAt(null);
        minutes.setSignedAt(null);
        minutes.setSignedBySecretaryName(null);
        minutes.setSignedByPresidentName(null);
        minutes.setDocumentHash(calculateHash(minutes.getMinutesBody()));
        return minutesRepository.save(minutes);
    }

    @Transactional
    public GovernanceMinutes publishMinutes(UUID minutesId, String secretarySignature, String presidentSignature) {
        GovernanceMinutes min = minutesRepository.findById(minutesId)
                .orElseThrow(() -> new IllegalArgumentException("Minutes not found: " + minutesId));
        if (min.isPublished()) {
            throw new IllegalStateException("These minutes are already published and can no longer change.");
        }
        min.setSignedBySecretaryName(secretarySignature);
        min.setSignedByPresidentName(presidentSignature);
        min.setSignedAt(LocalDateTime.now());
        min.setPublished(true);
        min.setPublishedAt(LocalDateTime.now());
        min.setDocumentHash(calculateHash(min.getMinutesBody() + secretarySignature + presidentSignature));
        return minutesRepository.save(min);
    }

    private String calculateHash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder();
            for (byte b : hash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            return "HASH-" + UUID.randomUUID();
        }
    }

    private GovernanceMinutes seedSampleMinutes(Long communityId) {
        GovernanceMinutes min = GovernanceMinutes.builder()
                .meetingId(UUID.fromString("44444444-4444-4444-4444-444444444444"))
                .title("Official Minutes of the Annual General Body Meeting (AGM) 2025")
                .meetingDate(LocalDate.now().minusYears(1).plusMonths(1))
                .membersPresentCount(462)
                .quorumAchieved(true)
                .minutesBody("## Proceedings of Annual General Meeting 2025\n\n1. **Quorum Verification**: 462 voting members present exceeding required 50% threshold.\n2. **Financial Accounts**: Audited P&L approved unanimously by voice vote.\n3. **Maintenance Tariff**: Fixed at ₹3.80/sq.ft for FY 2025-26.\n4. **Security Protocols**: Authorized ANPR barrier deployment at Main Gate.")
                .decisionsSummary("Accounts audited & adopted; FY26 Maintenance fixed; Security barrier system approved.")
                .signedBySecretaryName("Rahul V. (Secretary)")
                .signedByPresidentName("Sandeep Kumar (President)")
                .signedAt(LocalDateTime.now().minusYears(1))
                .documentHash("e3b0c44298fc1c149afbf4c8996fb92427ae41e4649b934ca495991b7852b855")
                .isPublished(true)
                .publishedAt(LocalDateTime.now().minusYears(1))
                .build();
        min.setCommunityId(communityId);
        return minutesRepository.save(min);
    }
}
