package com.college.marks.controller;

import com.college.marks.entity.Marks;
import com.college.marks.service.MarksService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/marks")
@RequiredArgsConstructor
public class MarksController {

    private final MarksService marksService;

    // Teacher enters marks for a student
    @PostMapping("/enter")
    public ResponseEntity<?> enterMarks(@RequestBody Map<String, Object> req,
                                         Authentication auth) {
        try {
            UUID teacherId = UUID.fromString(auth.getName()); // from JWT
            UUID studentId = UUID.fromString((String) req.get("studentId"));
            Integer subjectId = ((Number) req.get("subjectId")).intValue();

            Marks marks = marksService.enterMarks(
                    studentId, subjectId, teacherId,
                    parseBd(req.get("internal1")),
                    parseBd(req.get("internal2")),
                    parseBd(req.get("internal3")),
                    parseBd(req.get("practical")),
                    parseBd(req.get("semesterExam")),
                    (String) req.get("remarks")
            );
            return ok(marksToMap(marks));
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // Bulk marks entry (from scanning or batch)
    @PostMapping("/bulk")
    public ResponseEntity<?> enterBulkMarks(@RequestBody Map<String, Object> req,
                                              Authentication auth) {
        try {
            UUID teacherId = UUID.fromString(auth.getName());
            Integer subjectId = ((Number) req.get("subjectId")).intValue();

            @SuppressWarnings("unchecked")
            List<Map<String, Object>> entriesRaw = (List<Map<String, Object>>) req.get("entries");

            List<MarksService.BulkEntry> entries = entriesRaw.stream().map(e ->
                    new MarksService.BulkEntry(
                            UUID.fromString((String) e.get("studentId")),
                            parseBd(e.get("internal1")),
                            parseBd(e.get("internal2")),
                            parseBd(e.get("internal3")),
                            parseBd(e.get("practical")),
                            parseBd(e.get("semesterExam")),
                            (String) e.get("remarks")
                    )
            ).toList();

            List<Marks> result = marksService.enterBulkMarks(subjectId, teacherId, entries);
            return ok(result.stream().map(this::marksToMap).toList());
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // Teacher/Admin: get marks by subject
    @GetMapping("/subject/{subjectId}")
    public ResponseEntity<?> getMarksBySubject(@PathVariable Integer subjectId) {
        try {
            List<Marks> marks = marksService.getMarksBySubject(subjectId);
            return ok(marks.stream().map(this::marksToMap).toList());
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // Student: get own marks (uses JWT identity)
    @GetMapping("/my")
    public ResponseEntity<?> getMyMarks(Authentication auth) {
        try {
            UUID studentId = UUID.fromString(auth.getName());
            List<Marks> marks = marksService.getMarksByStudent(studentId);
            return ok(marks.stream().map(this::marksToMap).toList());
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // Admin/Teacher: get marks for a specific student
    @GetMapping("/student/{studentId}")
    public ResponseEntity<?> getMarksForStudent(@PathVariable UUID studentId) {
        try {
            List<Marks> marks = marksService.getMarksByStudent(studentId);
            return ok(marks.stream().map(this::marksToMap).toList());
        } catch (Exception e) {
            return error(e.getMessage());
        }
    }

    // ===== Helpers =====

    private BigDecimal parseBd(Object val) {
        if (val == null) return BigDecimal.ZERO;
        if (val instanceof Number n) return BigDecimal.valueOf(n.doubleValue());
        try { return new BigDecimal(val.toString()); } catch (Exception e) { return BigDecimal.ZERO; }
    }

    private Map<String, Object> marksToMap(Marks m) {
        return Map.ofEntries(
                Map.entry("id",             m.getId().toString()),
                Map.entry("studentId",      m.getStudent().getId().toString()),
                Map.entry("studentName",    m.getStudent().getName()),
                Map.entry("registerNumber", m.getStudent().getRegisterNumber()),
                Map.entry("subjectId",      m.getSubject().getId()),
                Map.entry("subjectName",    m.getSubject().getName()),
                Map.entry("subjectCode",    m.getSubject().getCode()),
                Map.entry("internal1",      m.getInternal1()),
                Map.entry("internal2",      m.getInternal2()),
                Map.entry("internal3",      m.getInternal3()),
                Map.entry("practical",      m.getPractical()),
                Map.entry("semesterExam",   m.getSemesterExam()),
                Map.entry("total",          m.getTotal() != null ? m.getTotal() : BigDecimal.ZERO),
                Map.entry("grade",          m.getGrade() != null ? m.getGrade() : ""),
                Map.entry("remarks",        m.getRemarks() != null ? m.getRemarks() : ""),
                Map.entry("updatedAt",      m.getUpdatedAt().toString())
        );
    }

    private ResponseEntity<Map<String, Object>> ok(Object data) {
        return ResponseEntity.ok(Map.of("success", true, "data", data));
    }

    private ResponseEntity<Map<String, Object>> error(String msg) {
        return ResponseEntity.badRequest().body(Map.of("success", false, "message", msg));
    }
}
