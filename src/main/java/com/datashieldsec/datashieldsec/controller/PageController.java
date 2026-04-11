package com.datashieldsec.datashieldsec.controller;

import java.util.List;
import java.util.regex.Pattern;

import com.datashieldsec.datashieldsec.admin.CsrfTokenService;
import com.datashieldsec.datashieldsec.contact.ContactInquiry;
import com.datashieldsec.datashieldsec.contact.ContactNotificationService;
import com.datashieldsec.datashieldsec.contact.ContactInquiryRepository;
import jakarta.servlet.http.HttpSession;
import org.springframework.ui.Model;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class PageController {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$", Pattern.CASE_INSENSITIVE);

    private final ContactInquiryRepository contactInquiryRepository;
    private final ContactNotificationService contactNotificationService;
    private final CsrfTokenService csrfTokenService;

    public PageController(
            ContactInquiryRepository contactInquiryRepository,
            ContactNotificationService contactNotificationService,
            CsrfTokenService csrfTokenService
    ) {
        this.contactInquiryRepository = contactInquiryRepository;
        this.contactNotificationService = contactNotificationService;
        this.csrfTokenService = csrfTokenService;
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

    @GetMapping("/services/symantec-dlp")
    public String symantecDlp(Model model) {
        return renderServiceDetail(
                model,
                "Enterprise DLP",
                "Symantec DLP",
                "End-to-end Symantec DLP implementation, policy tuning, incident response workflows, and long-term optimization for enterprise environments.",
                "We design and operate Symantec DLP programs that help your teams reduce data-loss exposure without slowing down business users.",
                List.of(
                        "Policy design and rule tuning for email, endpoint, and network channels",
                        "Incident triage workflows, remediation playbooks, and analyst enablement",
                        "System health checks, performance optimization, and upgrade support"
                ),
                List.of(
                        "Reduced false positives and stronger policy accuracy",
                        "Better incident handling and governance visibility",
                        "A scalable DLP operating model for ongoing compliance"
                )
        );
    }

    @GetMapping("/services/microsoft-purview")
    public String microsoftPurview() {
        return "microsoft-purview";
    }

    @GetMapping("/services/dlp-migration")
    public String dlpMigration(Model model) {
        return renderServiceDetail(
                model,
                "Tool Migration",
                "DLP Migration",
                "Seamless migration from one DLP platform to another with minimal disruption, preserved intent, and controlled rollout planning.",
                "We translate existing policies, controls, and response models into a clean migration path so you can modernize without losing protection.",
                List.of(
                        "Current-state assessment and migration roadmap",
                        "Policy mapping, validation, and staged transition planning",
                        "Parallel run support, cutover coordination, and stabilization"
                ),
                List.of(
                        "Lower migration risk and fewer business interruptions",
                        "Preserved security intent during platform changes",
                        "A cleaner target-state DLP posture after cutover"
                )
        );
    }

    @GetMapping("/services/casb-deployment")
    public String casbDeployment(Model model) {
        return renderServiceDetail(
                model,
                "Cloud Security",
                "CASB Deployment",
                "Enterprise CASB implementation for visibility, policy enforcement, shadow IT discovery, and cloud risk reduction across modern SaaS environments.",
                "We help teams deploy and operationalize CASB controls that give better insight into cloud usage while supporting secure adoption.",
                List.of(
                        "CASB architecture, connector setup, and policy baseline design",
                        "Shadow IT discovery and sanctioned application governance",
                        "Integration support with identity, DLP, and incident workflows"
                ),
                List.of(
                        "Improved visibility into cloud application usage",
                        "More consistent security policy enforcement across SaaS tools",
                        "Stronger control of data movement in cloud ecosystems"
                )
        );
    }

    @GetMapping("/expertise")
    public String expertise() {
        return "expertise";
    }

    @GetMapping("/expertise/software-testing")
    public String softwareTesting() {
        return "software-testing";
    }

    @GetMapping("/about")
    public String about() {
        return "about";
    }

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "privacy-policy";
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
            @RequestParam(defaultValue = "contact") String originPage,
            @RequestParam("_csrf") String csrfToken,
            HttpSession session
    ) {
        if (!csrfTokenService.isValid(session, csrfToken)) {
            return redirectTarget(originPage, "error");
        }

        if (!isValidContactPayload(fullName, email, company, message)) {
            return redirectTarget(originPage, "error");
        }

        ContactInquiry inquiry = new ContactInquiry();
        inquiry.setFullName(fullName.trim());
        inquiry.setEmail(email.trim());
        inquiry.setCompany(normalizeOptional(company));
        inquiry.setMessage(message.trim());
        contactInquiryRepository.save(inquiry);
        contactNotificationService.sendAdminNotification(inquiry);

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

    private boolean isValidContactPayload(String fullName, String email, String company, String message) {
        if (isBlank(fullName) || isBlank(email) || isBlank(message)) {
            return false;
        }

        String trimmedFullName = fullName.trim();
        String trimmedEmail = email.trim();
        String trimmedMessage = message.trim();
        String trimmedCompany = normalizeOptional(company);

        if (trimmedFullName.length() > 120 || trimmedEmail.length() > 160 || trimmedMessage.length() > 2000) {
            return false;
        }

        if (trimmedCompany != null && trimmedCompany.length() > 160) {
            return false;
        }

        return EMAIL_PATTERN.matcher(trimmedEmail).matches();
    }

    private String renderServiceDetail(
            Model model,
            String eyebrow,
            String title,
            String summary,
            String lead,
            List<String> capabilities,
            List<String> outcomes
    ) {
        model.addAttribute("serviceEyebrow", eyebrow);
        model.addAttribute("serviceTitle", title);
        model.addAttribute("serviceSummary", summary);
        model.addAttribute("serviceLead", lead);
        model.addAttribute("serviceCapabilities", capabilities);
        model.addAttribute("serviceOutcomes", outcomes);
        return "service-detail";
    }
}
