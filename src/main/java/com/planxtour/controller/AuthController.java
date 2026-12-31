package com.planxtour.controller;

import com.planxtour.dto.Dtos.*;
import com.planxtour.entity.*;
import com.planxtour.exception.BadRequestException;
import com.planxtour.exception.ConflictException;
import com.planxtour.repository.*;
import com.planxtour.security.CurrentUserProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthenticationManager authManager;
    private final SecurityContextRepository contextRepo;
    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final TouristProfileRepository touristProfileRepo;
    private final GuideProfileRepository guideProfileRepo;
    private final DestinationRepository destinationRepo;
    private final GuideDestinationRepository guideDestRepo;
    private final GuideLanguageRepository guideLangRepo;
    private final GuideSpecializationRepository guideSpecRepo;
    private final PasswordEncoder passwordEncoder;
    private final CurrentUserProvider currentUserProvider;

    public AuthController(
        AuthenticationManager authManager, SecurityContextRepository contextRepo,
        UserRepository userRepo, RoleRepository roleRepo, TouristProfileRepository touristProfileRepo,
        GuideProfileRepository guideProfileRepo, DestinationRepository destinationRepo,
        GuideDestinationRepository guideDestRepo, GuideLanguageRepository guideLangRepo,
        GuideSpecializationRepository guideSpecRepo, PasswordEncoder passwordEncoder,
        CurrentUserProvider currentUserProvider
    ) {
        this.authManager = authManager; this.contextRepo = contextRepo;
        this.userRepo = userRepo; this.roleRepo = roleRepo;
        this.touristProfileRepo = touristProfileRepo; this.guideProfileRepo = guideProfileRepo;
        this.destinationRepo = destinationRepo; this.guideDestRepo = guideDestRepo;
        this.guideLangRepo = guideLangRepo; this.guideSpecRepo = guideSpecRepo;
        this.passwordEncoder = passwordEncoder; this.currentUserProvider = currentUserProvider;
    }

    @PostMapping("/register/tourist")
    @Transactional
    public ResponseEntity<UserSummary> registerTourist(
        @Valid @RequestBody TouristRegisterRequest req,
        HttpServletRequest httpReq, HttpServletResponse httpRes
    ) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("An account with this email already exists.");
        }
        Role role = roleRepo.findByName("ROLE_TOURIST").orElseThrow(() -> new BadRequestException("Tourist role not initialized."));
        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setRole(role);
        user = userRepo.save(user);

        TouristProfile tp = new TouristProfile();
        tp.setUser(user);
        tp.setPreferredCity(req.preferredCity());
        tp.setTravelStyle(req.travelStyle());
        tp.setPreferredLanguage(req.preferredLanguage());
        touristProfileRepo.save(tp);

        establishSession(req.email().trim().toLowerCase(), req.password(), httpReq, httpRes);
        return ResponseEntity.status(HttpStatus.CREATED).body(toSummary(user));
    }

    @PostMapping("/register/guide")
    @Transactional
    public ResponseEntity<UserSummary> registerGuide(
        @Valid @RequestBody GuideRegisterRequest req,
        HttpServletRequest httpReq, HttpServletResponse httpRes
    ) {
        if (userRepo.existsByEmailIgnoreCase(req.email())) {
            throw new ConflictException("An account with this email already exists.");
        }
        Role role = roleRepo.findByName("ROLE_GUIDE").orElseThrow(() -> new BadRequestException("Guide role not initialized."));
        User user = new User();
        user.setFullName(req.fullName().trim());
        user.setEmail(req.email().trim().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(req.password()));
        user.setPhone(req.phone());
        user.setRole(role);
        user = userRepo.save(user);

        GuideProfile g = new GuideProfile();
        g.setUser(user);
        g.setBio(req.bio());
        g.setExperienceYears(req.experienceYears() == null ? 0 : req.experienceYears());
        g.setServiceCity(req.serviceCity());
        g.setDailyRate(req.dailyRate() != null ? req.dailyRate() : BigDecimal.valueOf(2000));
        g.setHalfDayRate(req.halfDayRate() != null ? req.halfDayRate() : BigDecimal.valueOf(1200));
        g.setHourlyRate(req.hourlyRate() != null ? req.hourlyRate() : BigDecimal.valueOf(350));
        g.setApprovalStatus("PENDING");
        g.setIdentityVerified(false);
        g.setQuizPassed(false);
        final GuideProfile savedGuide = guideProfileRepo.save(g);

        if (req.destinationIds() != null) {
            for (Long destId : req.destinationIds()) {
                destinationRepo.findById(destId).ifPresent(d ->
                    guideDestRepo.save(new GuideDestination(savedGuide, d, false))
                );
            }
            if (!req.destinationIds().isEmpty()) {
                destinationRepo.findById(req.destinationIds().get(0)).ifPresent(d -> {
                    savedGuide.setBaseLatitude(d.getLatitude());
                    savedGuide.setBaseLongitude(d.getLongitude());
                    if (savedGuide.getServiceCity() == null || savedGuide.getServiceCity().isBlank()) {
                        savedGuide.setServiceCity(d.getCity());
                    }
                    guideProfileRepo.save(savedGuide);
                });
            }
        }
        if (req.languages() != null) {
            req.languages().stream().map(String::trim).filter(s -> !s.isEmpty()).distinct()
                .forEach(l -> guideLangRepo.save(new GuideLanguage(savedGuide, l)));
        }
        if (req.specializations() != null) {
            req.specializations().stream().map(String::trim).filter(s -> !s.isEmpty()).distinct()
                .forEach(s -> guideSpecRepo.save(new GuideSpecialization(savedGuide, s)));
        }

        establishSession(req.email().trim().toLowerCase(), req.password(), httpReq, httpRes);
        return ResponseEntity.status(HttpStatus.CREATED).body(toSummary(user));
    }

    @PostMapping("/login")
    public ResponseEntity<UserSummary> login(
        @Valid @RequestBody LoginRequest req,
        HttpServletRequest httpReq, HttpServletResponse httpRes
    ) {
        establishSession(req.email().trim().toLowerCase(), req.password(), httpReq, httpRes);
        User user = userRepo.findByEmailIgnoreCase(req.email()).orElseThrow();
        return ResponseEntity.ok(toSummary(user));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, String>> logout(HttpServletRequest req) {
        SecurityContextHolder.clearContext();
        HttpSession session = req.getSession(false);
        if (session != null) session.invalidate();
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<?> me() {
        User u = currentUserProvider.getOptionalUser();
        if (u == null) return ResponseEntity.ok(Map.of("authenticated", false));
        return ResponseEntity.ok(Map.of("authenticated", true, "user", toSummary(u)));
    }

    private void establishSession(String email, String rawPass, HttpServletRequest req, HttpServletResponse res) {
        Authentication auth = authManager.authenticate(new UsernamePasswordAuthenticationToken(email, rawPass));
        SecurityContext ctx = SecurityContextHolder.createEmptyContext();
        ctx.setAuthentication(auth);
        SecurityContextHolder.setContext(ctx);
        contextRepo.saveContext(ctx, req, res);
    }

    private UserSummary toSummary(User u) {
        GuideProfile g = guideProfileRepo.findByUserId(u.getId()).orElse(null);
        return new UserSummary(
            u.getId(), u.getFullName(), u.getEmail(), u.getPhone(),
            u.getRole().getName(), u.isActive(),
            g != null ? g.getId() : null,
            g != null ? g.getApprovalStatus() : null
        );
    }
}
