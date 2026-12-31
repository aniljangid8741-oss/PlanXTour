package com.planxtour.service;

import com.planxtour.dto.Dtos.GuideCardDto;
import com.planxtour.entity.GuideDestination;
import com.planxtour.entity.GuideLanguage;
import com.planxtour.entity.GuideProfile;
import com.planxtour.entity.GuideSpecialization;
import com.planxtour.repository.GuideDestinationRepository;
import com.planxtour.repository.GuideLanguageRepository;
import com.planxtour.repository.GuideSpecializationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GuideMapperService {

    private final GuideDestinationRepository guideDestinationRepository;
    private final GuideLanguageRepository guideLanguageRepository;
    private final GuideSpecializationRepository guideSpecializationRepository;

    public GuideMapperService(
        GuideDestinationRepository guideDestinationRepository,
        GuideLanguageRepository guideLanguageRepository,
        GuideSpecializationRepository guideSpecializationRepository
    ) {
        this.guideDestinationRepository = guideDestinationRepository;
        this.guideLanguageRepository = guideLanguageRepository;
        this.guideSpecializationRepository = guideSpecializationRepository;
    }

    public GuideCardDto toDto(GuideProfile g, boolean includeSensitiveAdminFields) {
        List<GuideDestination> gds = guideDestinationRepository.findByGuideId(g.getId());
        List<String> destNames = gds.stream().map(gd -> gd.getDestination().getName()).toList();
        List<Long> destIds = gds.stream().map(gd -> gd.getDestination().getId()).toList();
        List<String> languages = guideLanguageRepository.findByGuideId(g.getId()).stream()
            .map(GuideLanguage::getLanguageName).toList();
        List<String> specs = guideSpecializationRepository.findByGuideId(g.getId()).stream()
            .map(GuideSpecialization::getSpecializationName).toList();

        return new GuideCardDto(
            g.getId(),
            g.getUser().getId(),
            g.getUser().getFullName(),
            g.getBio(),
            g.getExperienceYears(),
            g.getServiceCity(),
            g.getServiceRadiusKm(),
            g.getBaseLatitude(),
            g.getBaseLongitude(),
            g.getDailyRate(),
            g.getHalfDayRate(),
            g.getHourlyRate(),
            g.getProfilePhotoPath(),
            g.isIdentityVerified(),
            g.isQuizPassed(),
            g.getApprovalStatus(),
            g.getAverageRating(),
            g.getTotalReviews(),
            g.getCompletedTours(),
            destNames,
            destIds,
            languages,
            specs,
            includeSensitiveAdminFields ? g.getIdType() : null,
            includeSensitiveAdminFields ? g.getIdNumberMasked() : null,
            g.getIdDocumentPath() != null && !g.getIdDocumentPath().isBlank(),
            includeSensitiveAdminFields ? g.getAdminRemarks() : null
        );
    }
}
