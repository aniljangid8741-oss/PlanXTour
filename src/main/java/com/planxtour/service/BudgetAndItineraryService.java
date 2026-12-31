package com.planxtour.service;

import com.lowagie.text.*;
import com.lowagie.text.Font;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.planxtour.dto.Dtos.BudgetRequest;
import com.planxtour.dto.Dtos.BudgetResponse;
import com.planxtour.dto.Dtos.TripGenerateRequest;
import com.planxtour.entity.*;
import com.planxtour.exception.BadRequestException;
import com.planxtour.exception.ResourceNotFoundException;
import com.planxtour.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.List;

@Service
public class BudgetAndItineraryService {

    private final DestinationRepository destinationRepository;
    private final AttractionRepository attractionRepository;
    private final GuideProfileRepository guideProfileRepository;
    private final TripRepository tripRepository;
    private final ItineraryRepository itineraryRepository;

    public BudgetAndItineraryService(
        DestinationRepository destinationRepository,
        AttractionRepository attractionRepository,
        GuideProfileRepository guideProfileRepository,
        TripRepository tripRepository,
        ItineraryRepository itineraryRepository
    ) {
        this.destinationRepository = destinationRepository;
        this.attractionRepository = attractionRepository;
        this.guideProfileRepository = guideProfileRepository;
        this.tripRepository = tripRepository;
        this.itineraryRepository = itineraryRepository;
    }

    public BudgetResponse calculateBudget(BudgetRequest req) {
        Destination dest = destinationRepository.findById(req.destinationId())
            .orElseThrow(() -> new ResourceNotFoundException("Destination not found."));

        BigDecimal accPerDay = req.customAccommodationPerDay() != null ? req.customAccommodationPerDay() : dest.getAccommodationPerDay();
        BigDecimal foodPerDay = req.customFoodPerDay() != null ? req.customFoodPerDay() : dest.getFoodPerDay();
        BigDecimal transPerDay = req.customTransportPerDay() != null ? req.customTransportPerDay() : dest.getTransportPerDay();
        BigDecimal sightPerDay = req.customSightseeingPerDay() != null ? req.customSightseeingPerDay() : dest.getSightseeingPerDay();

        // Accommodation scales by rooms (approx 2 tourists per room)
        int rooms = Math.max(1, (int) Math.ceil(req.tourists() / 2.0));
        BigDecimal accommodationTotal = accPerDay.multiply(BigDecimal.valueOf(req.days())).multiply(BigDecimal.valueOf(rooms));
        BigDecimal foodTotal = foodPerDay.multiply(BigDecimal.valueOf(req.days())).multiply(BigDecimal.valueOf(req.tourists()));
        BigDecimal transportTotal = transPerDay.multiply(BigDecimal.valueOf(req.days())).multiply(BigDecimal.valueOf(Math.max(1, Math.ceil(req.tourists() / 4.0))));
        BigDecimal sightseeingTotal = sightPerDay.multiply(BigDecimal.valueOf(req.days())).multiply(BigDecimal.valueOf(req.tourists()));

        BigDecimal guideTotal = BigDecimal.ZERO;
        if (req.guideId() != null) {
            GuideProfile guide = guideProfileRepository.findById(req.guideId())
                .orElseThrow(() -> new ResourceNotFoundException("Guide not found."));
            int units = req.guideDaysOrHours() != null && req.guideDaysOrHours() > 0 ? req.guideDaysOrHours() : req.days();
            String type = req.guideRateType() == null ? "FULL_DAY" : req.guideRateType().toUpperCase();
            guideTotal = switch (type) {
                case "HOURLY" -> guide.getHourlyRate().multiply(BigDecimal.valueOf(units));
                case "HALF_DAY" -> guide.getHalfDayRate().multiply(BigDecimal.valueOf(units));
                default -> guide.getDailyRate().multiply(BigDecimal.valueOf(units));
            };
        }

        BigDecimal grandTotal = accommodationTotal.add(foodTotal).add(transportTotal).add(sightseeingTotal).add(guideTotal);
        BigDecimal perPerson = grandTotal.divide(BigDecimal.valueOf(req.tourists()), 2, RoundingMode.HALF_UP);

        return new BudgetResponse(
            dest.getName(),
            req.days(),
            req.tourists(),
            accommodationTotal.setScale(2, RoundingMode.HALF_UP),
            foodTotal.setScale(2, RoundingMode.HALF_UP),
            transportTotal.setScale(2, RoundingMode.HALF_UP),
            sightseeingTotal.setScale(2, RoundingMode.HALF_UP),
            guideTotal.setScale(2, RoundingMode.HALF_UP),
            grandTotal.setScale(2, RoundingMode.HALF_UP),
            perPerson,
            "Estimates are indicative for planning and coordination only. PlanXTour does not collect payments or charge commissions."
        );
    }

    @Transactional
    public Trip generateTripAndItinerary(User tourist, TripGenerateRequest req) {
        if (req.endDate().isBefore(req.startDate())) {
            throw new BadRequestException("End date must be on or after start date.");
        }
        int days = (int) (ChronoUnit.DAYS.between(req.startDate(), req.endDate()) + 1);
        if (days > 30) {
            throw new BadRequestException("Itinerary generation supports trips up to 30 days.");
        }

        Destination dest = destinationRepository.findById(req.destinationId())
            .orElseThrow(() -> new ResourceNotFoundException("Destination not found."));

        List<Attraction> selected;
        if (req.attractionIds() != null && !req.attractionIds().isEmpty()) {
            selected = attractionRepository.findAllById(req.attractionIds());
        } else {
            selected = attractionRepository.findByDestinationIdOrderByRecommendedSlotAscNameAsc(dest.getId());
        }

        BudgetResponse budget = calculateBudget(new BudgetRequest(
            dest.getId(), days, req.numTourists(), null, null, null, null,
            req.guideId(), req.guideRateType(), days
        ));

        Trip trip = new Trip();
        trip.setTourist(tourist);
        trip.setDestination(dest);
        trip.setTitle(req.title());
        trip.setStartDate(req.startDate());
        trip.setEndDate(req.endDate());
        trip.setNumTourists(req.numTourists());
        trip.setAccommodationTotal(budget.accommodationTotal());
        trip.setFoodTotal(budget.foodTotal());
        trip.setTransportTotal(budget.transportTotal());
        trip.setSightseeingTotal(budget.sightseeingTotal());
        trip.setGuideTotal(budget.guideTotal());
        trip.setTotalEstimatedCost(budget.grandTotal());
        trip.setNotes(req.notes());
        trip = tripRepository.save(trip);

        // Deterministic rule-based day-wise scheduler (Zero AI required!)
        // Sort attractions cleanly by recommended time slot
        List<String> slotOrder = List.of("MORNING", "AFTERNOON", "EVENING");
        List<Attraction> ordered = new ArrayList<>(selected);
        ordered.sort(Comparator.comparingInt(a -> {
            int idx = slotOrder.indexOf(a.getRecommendedSlot().toUpperCase());
            return idx < 0 ? 1 : idx;
        }));

        int attrIdx = 0;
        for (int day = 1; day <= days; day++) {
            LocalDate dayDate = req.startDate().plusDays(day - 1);
            String dayTitle = day == 1 ? "Arrival & " + dest.getName() + " Highlights"
                : day == days ? "Final Exploration & Departure"
                : "Discovering " + dest.getName() + " — Day " + day;

            int order = 1;
            int assignedToday = 0;
            // Assign up to 3 attractions per day spread across Morning/Afternoon/Evening
            int targetForDay = Math.min(3, ordered.size() - attrIdx);
            if (targetForDay > 0) {
                for (int i = 0; i < targetForDay && attrIdx < ordered.size(); i++) {
                    Attraction attr = ordered.get(attrIdx++);
                    Itinerary item = new Itinerary();
                    item.setTrip(trip);
                    item.setDayNumber(day);
                    item.setDayDate(dayDate);
                    item.setDayTitle(dayTitle);
                    item.setAttraction(attr);
                    item.setTimeSlot(prettySlot(attr.getRecommendedSlot(), assignedToday));
                    item.setActivityTitle(attr.getName());
                    item.setActivityNotes(attr.getDescription() + " (Approx. " + attr.getVisitDurationHours() + " hrs)");
                    item.setEstimatedCost(attr.getEntryFee().multiply(BigDecimal.valueOf(req.numTourists())));
                    item.setSortOrder(order++);
                    itineraryRepository.save(item);
                    assignedToday++;
                }
            } else {
                // Add helpful local leisure/exploration items so every day is meaningful
                Itinerary freeDay = new Itinerary();
                freeDay.setTrip(trip);
                freeDay.setDayNumber(day);
                freeDay.setDayDate(dayDate);
                freeDay.setDayTitle(dayTitle);
                freeDay.setTimeSlot("Morning (09:30 AM)");
                freeDay.setActivityTitle(day == days ? "Local market souvenir walk & check-out" : "Explore local bazaars & regional cuisine in " + dest.getCity());
                freeDay.setActivityNotes("Use this flexible day to revisit favorite spots, relax, or join an optional guided walk.");
                freeDay.setEstimatedCost(BigDecimal.ZERO);
                freeDay.setSortOrder(order++);
                itineraryRepository.save(freeDay);
            }

            // Always include a lunch/cuisine break slot for realistic planning
            Itinerary meal = new Itinerary();
            meal.setTrip(trip);
            meal.setDayNumber(day);
            meal.setDayDate(dayDate);
            meal.setDayTitle(dayTitle);
            meal.setTimeSlot("Afternoon (01:00 PM)");
            meal.setActivityTitle("Local cuisine break in " + dest.getCity());
            meal.setActivityNotes("Sample regional specialties near the day's sightseeing route.");
            meal.setEstimatedCost(dest.getFoodPerDay().multiply(BigDecimal.valueOf(0.4)).multiply(BigDecimal.valueOf(req.numTourists())).setScale(2, RoundingMode.HALF_UP));
            meal.setSortOrder(order);
            itineraryRepository.save(meal);
        }

        return trip;
    }

    private String prettySlot(String slot, int idx) {
        return switch (slot == null ? "" : slot.toUpperCase()) {
            case "MORNING" -> "Morning (09:00 AM)";
            case "AFTERNOON" -> "Afternoon (02:30 PM)";
            case "EVENING" -> "Evening (05:30 PM)";
            default -> idx == 0 ? "Morning (09:00 AM)" : idx == 1 ? "Afternoon (02:30 PM)" : "Evening (05:30 PM)";
        };
    }

    /**
     * Computes clean minimal settlement transfers for group expense splitting.
     */
    public Map<String, Object> calculateExpenseSplit(List<GroupExpense> expenses) {
        Map<String, BigDecimal> balances = new LinkedHashMap<>();
        BigDecimal totalSpent = BigDecimal.ZERO;

        for (GroupExpense e : expenses) {
            totalSpent = totalSpent.add(e.getAmount());
            String payer = e.getPaidByName().trim();
            balances.put(payer, balances.getOrDefault(payer, BigDecimal.ZERO).add(e.getAmount()));

            List<String> participants = Arrays.stream(e.getSplitBetweenCsv().split(","))
                .map(String::trim).filter(s -> !s.isEmpty()).toList();
            if (!participants.isEmpty()) {
                BigDecimal share = e.getAmount().divide(BigDecimal.valueOf(participants.size()), 2, RoundingMode.HALF_UP);
                for (String p : participants) {
                    balances.put(p, balances.getOrDefault(p, BigDecimal.ZERO).subtract(share));
                }
            }
        }

        List<Map<String, Object>> settlements = new ArrayList<>();
        List<Map.Entry<String, BigDecimal>> debtors = new ArrayList<>();
        List<Map.Entry<String, BigDecimal>> creditors = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : balances.entrySet()) {
            BigDecimal val = entry.getValue().setScale(2, RoundingMode.HALF_UP);
            if (val.compareTo(BigDecimal.valueOf(-0.01)) < 0) debtors.add(Map.entry(entry.getKey(), val.negate()));
            else if (val.compareTo(BigDecimal.valueOf(0.01)) > 0) creditors.add(Map.entry(entry.getKey(), val));
        }

        int i = 0, j = 0;
        while (i < debtors.size() && j < creditors.size()) {
            String from = debtors.get(i).getKey();
            BigDecimal owe = debtors.get(i).getValue();
            String to = creditors.get(j).getKey();
            BigDecimal get = creditors.get(j).getValue();
            BigDecimal pay = owe.min(get);
            settlements.add(Map.of("from", from, "to", to, "amount", pay.setScale(2, RoundingMode.HALF_UP)));
            debtors.set(i, Map.entry(from, owe.subtract(pay)));
            creditors.set(j, Map.entry(to, get.subtract(pay)));
            if (debtors.get(i).getValue().compareTo(BigDecimal.valueOf(0.01)) <= 0) i++;
            if (creditors.get(j).getValue().compareTo(BigDecimal.valueOf(0.01)) <= 0) j++;
        }

        return Map.of(
            "totalSpent", totalSpent.setScale(2, RoundingMode.HALF_UP),
            "balances", balances,
            "settlements", settlements
        );
    }

    /**
     * Generates a downloadable, styled PDF itinerary completely offline using OpenPDF.
     */
    public byte[] exportItineraryPdf(Trip trip, List<Itinerary> items) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 40, 40, 44, 44);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Color teal = new Color(15, 76, 76);
            Color terracotta = new Color(212, 101, 47);
            Color sand = new Color(250, 248, 245);

            Font brandFont = new Font(Font.HELVETICA, 11, Font.BOLD, terracotta);
            Font titleFont = new Font(Font.HELVETICA, 22, Font.BOLD, teal);
            Font subFont = new Font(Font.HELVETICA, 11, Font.NORMAL, Color.DARK_GRAY);
            Font h2Font = new Font(Font.HELVETICA, 13, Font.BOLD, teal);
            Font bodyFont = new Font(Font.HELVETICA, 10, Font.NORMAL, Color.BLACK);
            Font boldFont = new Font(Font.HELVETICA, 10, Font.BOLD, Color.BLACK);
            Font whiteBold = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);

            doc.add(new Paragraph("PLANXTOUR · SMART TRAVEL ITINERARY", brandFont));
            doc.add(new Paragraph(trip.getTitle(), titleFont));
            doc.add(new Paragraph(
                trip.getDestination().getName() + ", " + trip.getDestination().getStateOrUt()
                    + "  |  " + trip.getStartDate() + " to " + trip.getEndDate()
                    + "  |  " + trip.getNumTourists() + " Tourist(s)",
                subFont
            ));
            doc.add(Chunk.NEWLINE);

            // Budget summary table
            PdfPTable budgetTbl = new PdfPTable(6);
            budgetTbl.setWidthPercentage(100);
            budgetTbl.setSpacingAfter(14);
            String[] bHeaders = {"Accommodation", "Food", "Transport", "Sightseeing", "Guide (Est.)", "Total Est."};
            BigDecimal[] bVals = {
                trip.getAccommodationTotal(), trip.getFoodTotal(), trip.getTransportTotal(),
                trip.getSightseeingTotal(), trip.getGuideTotal(), trip.getTotalEstimatedCost()
            };
            for (String h : bHeaders) {
                PdfPCell c = new PdfPCell(new Phrase(h, whiteBold));
                c.setBackgroundColor(teal);
                c.setPadding(6);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                budgetTbl.addCell(c);
            }
            for (BigDecimal v : bVals) {
                PdfPCell c = new PdfPCell(new Phrase("INR " + v.setScale(0, RoundingMode.HALF_UP), boldFont));
                c.setBackgroundColor(sand);
                c.setPadding(6);
                c.setHorizontalAlignment(Element.ALIGN_CENTER);
                budgetTbl.addCell(c);
            }
            doc.add(budgetTbl);

            // Group itinerary by day
            Map<Integer, List<Itinerary>> byDay = new TreeMap<>();
            for (Itinerary it : items) {
                byDay.computeIfAbsent(it.getDayNumber(), k -> new ArrayList<>()).add(it);
            }

            for (Map.Entry<Integer, List<Itinerary>> entry : byDay.entrySet()) {
                List<Itinerary> dayItems = entry.getValue();
                String header = "Day " + entry.getKey() + ": " + dayItems.get(0).getDayTitle()
                    + (dayItems.get(0).getDayDate() != null ? "  (" + dayItems.get(0).getDayDate() + ")" : "");
                Paragraph dp = new Paragraph(header, h2Font);
                dp.setSpacingBefore(10);
                dp.setSpacingAfter(4);
                doc.add(dp);

                PdfPTable tbl = new PdfPTable(new float[]{22, 28, 36, 14});
                tbl.setWidthPercentage(100);
                for (String col : List.of("Time Slot", "Activity", "Notes", "Est. Cost")) {
                    PdfPCell c = new PdfPCell(new Phrase(col, whiteBold));
                    c.setBackgroundColor(terracotta);
                    c.setPadding(5);
                    tbl.addCell(c);
                }
                for (Itinerary it : dayItems) {
                    tbl.addCell(cell(it.getTimeSlot(), bodyFont));
                    tbl.addCell(cell(it.getActivityTitle(), boldFont));
                    tbl.addCell(cell(it.getActivityNotes() == null ? "" : it.getActivityNotes(), bodyFont));
                    tbl.addCell(cell("INR " + it.getEstimatedCost().setScale(0, RoundingMode.HALF_UP), bodyFont));
                }
                doc.add(tbl);
            }

            doc.add(Chunk.NEWLINE);
            Paragraph foot = new Paragraph(
                "Note: All budgets and guide charges are indicative for planning and coordination only. "
                    + "PlanXTour does not process online payments or deduct platform commission.",
                new Font(Font.HELVETICA, 8, Font.ITALIC, Color.GRAY)
            );
            doc.add(foot);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new BadRequestException("Could not generate itinerary PDF: " + e.getMessage());
        }
    }

    private PdfPCell cell(String text, Font font) {
        PdfPCell c = new PdfPCell(new Phrase(text, font));
        c.setPadding(5);
        c.setBorderColor(new Color(220, 218, 212));
        return c;
    }
}
