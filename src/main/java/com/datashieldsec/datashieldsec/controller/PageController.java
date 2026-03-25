package com.datashieldsec.datashieldsec.controller;

import com.datashieldsec.datashieldsec.contact.ContactInquiry;
import com.datashieldsec.datashieldsec.contact.ContactInquiryRepository;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private final ContactInquiryRepository contactInquiryRepository;

    public PageController(ContactInquiryRepository contactInquiryRepository) {
        this.contactInquiryRepository = contactInquiryRepository;
    }

    @GetMapping("/")
    public String home(@RequestParam(required = false) String contactStatus, Model model) {
        model.addAttribute("contactStatus", contactStatus);
        return "index";
    }

    @GetMapping("/services")
    public String services() {
        return "services";
    }

    @GetMapping("/expertise")
    public String expertise() {
        return "expertise";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/contact")
    public String contact(@RequestParam(required = false) String contactStatus, Model model) {
        model.addAttribute("contactStatus", contactStatus);
        return "contact";
    }

    @PostMapping("/contact")
    public String submitContact(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam(required = false) String company,
            @RequestParam String message,
            @RequestParam(defaultValue = "contact") String originPage
    ) {
        if (isBlank(fullName) || isBlank(email) || isBlank(message)) {
            return redirectTarget(originPage, "error");
        }

        ContactInquiry inquiry = new ContactInquiry();
        inquiry.setFullName(fullName.trim());
        inquiry.setEmail(email.trim());
        inquiry.setCompany(normalizeOptional(company));
        inquiry.setMessage(message.trim());
        contactInquiryRepository.save(inquiry);

        return redirectTarget(originPage, "success");
    }

    private String redirectTarget(String originPage, String status) {
        return "redirect:/contact?contactStatus=" + status;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private String normalizeOptional(String value) {
        return isBlank(value) ? null : value.trim();
    }
}
