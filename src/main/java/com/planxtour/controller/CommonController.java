package com.planxtour.controller;

import com.planxtour.dto.Dtos.ComplaintRequest;
import com.planxtour.entity.Booking;
import com.planxtour.entity.Complaint;
import com.planxtour.entity.GuideProfile;
import com.planxtour.entity.User;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.BookingRepository;
import com.planxtour.repository.ComplaintRepository;
import com.planxtour.repository.GuideProfileRepository;
import com.planxtour.security.CurrentUserProvider;
import com.planxtour.service.FileStorageService;
import jakarta.validation.Valid;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CommonController {

    private final ComplaintRepository complaintRepo;
    private final BookingRepository bookingRepo;
    private final GuideProfileRepository guideRepo;
    private final CurrentUserProvider currentUserProvider;
    private final FileStorageService fileStorageService;

    public CommonController(
        ComplaintRepository complaintRepo, BookingRepository bookingRepo,
        GuideProfileRepository guideRepo, CurrentUserProvider currentUserProvider,
        FileStorageService fileStorageService
    ) {
        this.complaintRepo = complaintRepo; this.bookingRepo = bookingRepo;
        this.guideRepo = guideRepo; this.currentUserProvider = currentUserProvider;
        this.fileStorageService = fileStorageService;
    }

    @PostMapping("/common/complaints")
    public Complaint submitComplaint(@Valid @RequestBody ComplaintRequest req) {
        User u = currentUserProvider.requireUser();
        Complaint c = new Complaint();
        c.setSubmittedBy(u);
        if (req.bookingId() != null) {
            Booking b = bookingRepo.findById(req.bookingId()).orElse(null);
            c.setBooking(b);
        }
        c.setSubject(req.subject());
        c.setDescription(req.description());
        c.setStatus("OPEN");
        return complaintRepo.save(c);
    }

    @GetMapping("/common/complaints/mine")
    public List<Complaint> myComplaints() {
        User u = currentUserProvider.requireUser();
        return complaintRepo.findBySubmittedByIdOrderByCreatedAtDesc(u.getId());
    }

    /**
     * Secure Identity Document download endpoint: accessible ONLY to ADMIN or the owning GUIDE.
     */
    @GetMapping("/files/identity/{guideId}")
    public ResponseEntity<Resource> downloadIdentityDocument(@PathVariable Long guideId) {
        User actor = currentUserProvider.requireUser();
        GuideProfile guide = guideRepo.findById(guideId)
            .orElseThrow(() -> new ResourceNotFoundException("Guide not found."));

        boolean isAdmin = "ROLE_ADMIN".equals(actor.getRole().getName());
        boolean isOwner = guide.getUser().getId().equals(actor.getId());
        if (!isAdmin && !isOwner) {
            throw new AccessDeniedException("Only the guide owner or an administrator may access identity documents.");
        }
        if (guide.getIdDocumentPath() == null || guide.getIdDocumentPath().isBlank()) {
            throw new ResourceNotFoundException("No identity document uploaded yet.");
        }

        try {
            Path path = fileStorageService.resolveIdentityDocument(guide.getIdDocumentPath());
            if (!Files.exists(path)) {
                throw new ResourceNotFoundException("Identity document file missing on server.");
            }
            Resource resource = new UrlResource(path.toUri());
            String contentType = Files.probeContentType(path);
            if (contentType == null) contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;

            return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + path.getFileName().toString() + "\"")
                .header("X-Content-Type-Options", "nosniff")
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
        } catch (ResourceNotFoundException e) {
            throw e;
        } catch (Exception e) {
            throw new ResourceNotFoundException("Unable to read identity document.");
        }
    }
}
