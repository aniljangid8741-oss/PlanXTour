package com.planxtour.service;

import com.planxtour.dto.Dtos.QuizQuestionPublicDto;
import com.planxtour.dto.Dtos.QuizSubmitRequest;
import com.planxtour.entity.*;
import com.planxtour.exception.BadRequestException;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

@Service
public class QuizService {

    public static final BigDecimal PASS_THRESHOLD_PERCENT = BigDecimal.valueOf(80.0);

    private final QuizQuestionRepository questionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final DestinationRepository destinationRepository;
    private final GuideDestinationRepository guideDestinationRepository;
    private final GuideProfileRepository guideProfileRepository;

    public QuizService(
        QuizQuestionRepository questionRepository,
        QuizAttemptRepository attemptRepository,
        DestinationRepository destinationRepository,
        GuideDestinationRepository guideDestinationRepository,
        GuideProfileRepository guideProfileRepository
    ) {
        this.questionRepository = questionRepository;
        this.attemptRepository = attemptRepository;
        this.destinationRepository = destinationRepository;
        this.guideDestinationRepository = guideDestinationRepository;
        this.guideProfileRepository = guideProfileRepository;
    }

    public List<QuizQuestionPublicDto> getQuestionsForGuide(Long destinationId) {
        List<QuizQuestion> questions = questionRepository.findByDestinationIdAndActiveTrueOrderByIdAsc(destinationId);
        if (questions.isEmpty()) {
            throw new ResourceNotFoundException("No active quiz available for this destination yet.");
        }
        return questions.stream()
            .map(q -> new QuizQuestionPublicDto(
                q.getId(),
                q.getDestination().getId(),
                q.getQuestionText(),
                q.getOptionA(),
                q.getOptionB(),
                q.getOptionC(),
                q.getOptionD()
            )).toList();
    }

    @Transactional
    public QuizAttempt submitQuiz(GuideProfile guide, QuizSubmitRequest req) {
        Destination dest = destinationRepository.findById(req.destinationId())
            .orElseThrow(() -> new ResourceNotFoundException("Destination not found"));
        List<QuizQuestion> questions = questionRepository.findByDestinationIdAndActiveTrueOrderByIdAsc(req.destinationId());
        if (questions.isEmpty()) {
            throw new BadRequestException("No active quiz questions found for " + dest.getName());
        }

        int total = questions.size();
        int correct = 0;
        Map<Long, String> answers = req.answers();
        for (QuizQuestion q : questions) {
            String given = answers.get(q.getId());
            if (given != null && given.trim().equalsIgnoreCase(q.getCorrectOption())) {
                correct++;
            }
        }

        BigDecimal scorePercent = BigDecimal.valueOf(correct * 100.0)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);
        boolean passed = scorePercent.compareTo(PASS_THRESHOLD_PERCENT) >= 0;

        QuizAttempt attempt = new QuizAttempt();
        attempt.setGuide(guide);
        attempt.setDestination(dest);
        attempt.setTotalQuestions(total);
        attempt.setCorrectAnswers(correct);
        attempt.setScorePercentage(scorePercent);
        attempt.setPassed(passed);
        QuizAttempt saved = attemptRepository.save(attempt);

        if (passed) {
            guide.setQuizPassed(true);
            guideProfileRepository.save(guide);
            GuideDestination gd = guideDestinationRepository.findByGuideIdAndDestinationId(guide.getId(), dest.getId())
                .orElseGet(() -> new GuideDestination(guide, dest, true));
            gd.setQuizPassed(true);
            guideDestinationRepository.save(gd);
        }
        return saved;
    }
}
