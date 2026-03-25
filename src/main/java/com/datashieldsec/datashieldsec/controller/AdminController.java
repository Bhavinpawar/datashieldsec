package com.datashieldsec.datashieldsec.controller;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

import com.datashieldsec.datashieldsec.admin.AdminCredentialsProperties;
import com.datashieldsec.datashieldsec.admin.AdminPasswordHasher;
import com.datashieldsec.datashieldsec.admin.AdminSession;
import com.datashieldsec.datashieldsec.contact.ContactInquiry;
import com.datashieldsec.datashieldsec.contact.ContactInquiryRepository;
import jakarta.servlet.http.HttpSession;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class AdminController {

    private static final DateTimeFormatter FILE_DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a");

    private final ContactInquiryRepository contactInquiryRepository;
    private final AdminCredentialsProperties adminCredentialsProperties;
    private final AdminPasswordHasher adminPasswordHasher;

    public AdminController(
            ContactInquiryRepository contactInquiryRepository,
            AdminCredentialsProperties adminCredentialsProperties,
            AdminPasswordHasher adminPasswordHasher
    ) {
        this.contactInquiryRepository = contactInquiryRepository;
        this.adminCredentialsProperties = adminCredentialsProperties;
        this.adminPasswordHasher = adminPasswordHasher;
    }

    @GetMapping("/admin/login")
    public String loginPage(@RequestParam(required = false) String error, HttpSession session, Model model) {
        if (Boolean.TRUE.equals(session.getAttribute(AdminSession.ADMIN_AUTH_KEY))) {
            return "redirect:/admin/inquiries";
        }
        model.addAttribute("loginError", "true".equalsIgnoreCase(error));
        return "admin-login";
    }

    @PostMapping("/admin/login")
    public String login(
            @RequestParam String username,
            @RequestParam String password,
            HttpSession session
    ) {
        if (adminCredentialsProperties.getUsername().equals(username)
                && passwordMatches(password)) {
            session.setAttribute(AdminSession.ADMIN_AUTH_KEY, true);
            return "redirect:/admin/inquiries";
        }

        return "redirect:/admin/login?error=true";
    }

    @PostMapping("/admin/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/admin/login";
    }

    @GetMapping("/admin/inquiries")
    public String inquiries(@RequestParam(required = false) String keyword, Model model) {
        List<ContactInquiry> allInquiries = contactInquiryRepository.findAllByOrderByCreatedAtDesc();
        List<ContactInquiry> inquiries = filterInquiries(keyword);

        model.addAttribute("inquiries", inquiries);
        model.addAttribute("keyword", keyword == null ? "" : keyword);
        addDashboardStats(model, allInquiries, inquiries, keyword);
        return "inquiries";
    }

    @PostMapping("/admin/inquiries/{id}/delete")
    public String deleteInquiry(@PathVariable Long id, @RequestParam(required = false) String keyword) {
        contactInquiryRepository.deleteById(id);
        return isBlank(keyword)
                ? "redirect:/admin/inquiries"
                : "redirect:/admin/inquiries?keyword=" + keyword.trim();
    }

    @GetMapping("/admin/inquiries/export/csv")
    public ResponseEntity<byte[]> exportCsv(@RequestParam(required = false) String keyword) {
        List<ContactInquiry> inquiries = fetchInquiries(keyword);
        StringBuilder csv = new StringBuilder();
        csv.append("Id,Full Name,Email,Company,Message,Created At\n");

        for (ContactInquiry inquiry : inquiries) {
            csv.append(csvValue(String.valueOf(inquiry.getId()))).append(',')
                    .append(csvValue(inquiry.getFullName())).append(',')
                    .append(csvValue(inquiry.getEmail())).append(',')
                    .append(csvValue(inquiry.getCompany() == null ? "" : inquiry.getCompany())).append(',')
                    .append(csvValue(inquiry.getMessage())).append(',')
                    .append(csvValue(FILE_DATE_FORMAT.format(inquiry.getCreatedAt())))
                    .append('\n');
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=contact-inquiries.csv")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    @GetMapping("/admin/inquiries/export/excel")
    public ResponseEntity<byte[]> exportExcel(@RequestParam(required = false) String keyword) throws IOException {
        List<ContactInquiry> inquiries = fetchInquiries(keyword);

        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Inquiries");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Id");
            header.createCell(1).setCellValue("Full Name");
            header.createCell(2).setCellValue("Email");
            header.createCell(3).setCellValue("Company");
            header.createCell(4).setCellValue("Message");
            header.createCell(5).setCellValue("Created At");

            int rowIndex = 1;
            for (ContactInquiry inquiry : inquiries) {
                Row row = sheet.createRow(rowIndex++);
                row.createCell(0).setCellValue(inquiry.getId());
                row.createCell(1).setCellValue(inquiry.getFullName());
                row.createCell(2).setCellValue(inquiry.getEmail());
                row.createCell(3).setCellValue(inquiry.getCompany() == null ? "" : inquiry.getCompany());
                row.createCell(4).setCellValue(inquiry.getMessage());
                row.createCell(5).setCellValue(FILE_DATE_FORMAT.format(inquiry.getCreatedAt()));
            }

            for (int i = 0; i < 6; i++) {
                sheet.autoSizeColumn(i);
            }

            workbook.write(outputStream);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=contact-inquiries.xlsx")
                    .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                    .body(outputStream.toByteArray());
        }
    }

    private List<ContactInquiry> fetchInquiries(String keyword) {
        return filterInquiries(keyword);
    }

    private List<ContactInquiry> filterInquiries(String keyword) {
        return isBlank(keyword)
                ? contactInquiryRepository.findAllByOrderByCreatedAtDesc()
                : contactInquiryRepository
                .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrCompanyContainingIgnoreCaseOrMessageContainingIgnoreCaseOrderByCreatedAtDesc(
                        keyword.trim(),
                        keyword.trim(),
                        keyword.trim(),
                        keyword.trim()
                );
    }

    private void addDashboardStats(
            Model model,
            List<ContactInquiry> allInquiries,
            List<ContactInquiry> filteredInquiries,
            String keyword
    ) {
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY));

        long todayCount = allInquiries.stream()
                .filter(inquiry -> inquiry.getCreatedAt() != null && inquiry.getCreatedAt().toLocalDate().isEqual(today))
                .count();

        long weekCount = allInquiries.stream()
                .filter(inquiry -> inquiry.getCreatedAt() != null
                        && !inquiry.getCreatedAt().toLocalDate().isBefore(weekStart))
                .count();

        long uniqueEmailCount = allInquiries.stream()
                .map(ContactInquiry::getEmail)
                .filter(Objects::nonNull)
                .map(String::trim)
                .filter(email -> !email.isEmpty())
                .map(String::toLowerCase)
                .distinct()
                .count();

        ContactInquiry latestInquiry = allInquiries.isEmpty() ? null : allInquiries.get(0);
        ContactInquiry latestFilteredInquiry = filteredInquiries.isEmpty() ? null : filteredInquiries.get(0);

        model.addAttribute("totalInquiryCount", allInquiries.size());
        model.addAttribute("filteredInquiryCount", filteredInquiries.size());
        model.addAttribute("todayInquiryCount", todayCount);
        model.addAttribute("weekInquiryCount", weekCount);
        model.addAttribute("uniqueEmailCount", uniqueEmailCount);
        model.addAttribute("searchActive", !isBlank(keyword));
        model.addAttribute("latestInquiry", latestInquiry);
        model.addAttribute("latestFilteredInquiry", latestFilteredInquiry);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String csvValue(String value) {
        String sanitized = value == null ? "" : value.replace("\"", "\"\"");
        return "\"" + sanitized + "\"";
    }

    private boolean passwordMatches(String rawPassword) {
        if (adminCredentialsProperties.getPasswordHash() != null
                && !adminCredentialsProperties.getPasswordHash().isBlank()) {
            return adminPasswordHasher.matches(rawPassword, adminCredentialsProperties.getPasswordHash());
        }

        return adminCredentialsProperties.getPassword() != null
                && adminCredentialsProperties.getPassword().equals(rawPassword);
    }
}
