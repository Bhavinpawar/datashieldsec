const currentPath = window.location.pathname.replace(/\/+$/, "") || "/";
const homeSections = Array.from(document.querySelectorAll("[data-section]"));
const navLinks = Array.from(document.querySelectorAll("[data-nav-link]"));
const homeSectionLinks = Array.from(document.querySelectorAll("[data-home-section]"));
const isHomePage = currentPath === "/" && homeSections.length > 0;

function setActiveNav(activeSection) {
    navLinks.forEach((link) => {
        const matchesHomeSection = activeSection && link.dataset.homeSection === activeSection;
        const matchesPath = !isHomePage && (
            link.dataset.navLink === currentPath ||
            (link.dataset.navLink !== "/" && currentPath.startsWith(`${link.dataset.navLink}/`))
        );
        link.classList.toggle("is-active", matchesHomeSection || matchesPath);
    });

    if (!isHomePage) {
        return;
    }

    homeSections.forEach((section) => {
        section.classList.toggle("is-current", section.dataset.section === activeSection);
    });
}

if (isHomePage) {
    const scrollToSection = (sectionId) => {
        const target = document.getElementById(sectionId);
        if (!target) {
            return;
        }

        const header = document.querySelector(".site-header");
        const headerHeight = header ? header.getBoundingClientRect().height : 0;
        const targetTop = target.getBoundingClientRect().top + window.scrollY;

        window.scrollTo({
            top: Math.max(0, targetTop - headerHeight),
            behavior: "smooth"
        });
    };

    homeSectionLinks.forEach((link) => {
        link.addEventListener("click", (event) => {
            const sectionId = link.dataset.homeSection;
            if (!sectionId) {
                return;
            }

            const href = link.getAttribute("href") || "";
            if (href.startsWith("#") || href.includes("/#")) {
                event.preventDefault();
                setActiveNav(sectionId);
                scrollToSection(sectionId);
                window.history.replaceState(null, "", sectionId === "home" ? "/" : `/#${sectionId}`);
            }
        });
    });

    const observer = new IntersectionObserver(
        (entries) => {
            const visibleEntry = entries
                .filter((entry) => entry.isIntersecting)
                .sort((a, b) => b.intersectionRatio - a.intersectionRatio)[0];

            if (!visibleEntry) {
                return;
            }

            const activeSection = visibleEntry.target.dataset.section;
            setActiveNav(activeSection);
        },
        {
            threshold: [0.35, 0.55, 0.72],
            rootMargin: "-15% 0px -25% 0px"
        }
    );

    homeSections.forEach((section) => observer.observe(section));

    const initialHash = window.location.hash.replace("#", "");
    if (initialHash) {
        window.setTimeout(() => {
            scrollToSection(initialHash);
            setActiveNav(initialHash);
        }, 120);
    } else {
        setActiveNav("home");
    }
} else {
    setActiveNav(null);
}

window.handleContactSubmit = (form) => {
    if (form.dataset.submitting === "true") {
        return false;
    }

    const submitButton = form.querySelector(".contact-form-card__submit");
    form.dataset.submitting = "true";

    if (submitButton) {
        submitButton.disabled = true;
        submitButton.dataset.originalText = submitButton.textContent;
        submitButton.textContent = "Sending...";
    }

    return true;
};

const trackingConfig = window.dataShieldTrackingConfig || {
    googleAnalyticsEnabled: false,
    googleAnalyticsMeasurementId: "",
    clarityEnabled: false,
    clarityProjectId: ""
};

const trackingConsentKey = "datashieldsec_tracking_consent";
const cookieBanner = document.getElementById("cookie-banner");
const cookieAcceptBtn = document.getElementById("cookie-accept-btn");
const cookieRejectBtn = document.getElementById("cookie-reject-btn");

function hasValue(value) {
    return typeof value === "string" && value.trim().length > 0;
}

function loadGoogleAnalytics(measurementId) {
    if (!hasValue(measurementId) || document.querySelector('script[data-ds-ga="true"]')) {
        return;
    }

    window.dataLayer = window.dataLayer || [];
    window.gtag = window.gtag || function () {
        window.dataLayer.push(arguments);
    };

    const script = document.createElement("script");
    script.async = true;
    script.src = `https://www.googletagmanager.com/gtag/js?id=${encodeURIComponent(measurementId)}`;
    script.dataset.dsGa = "true";
    document.head.appendChild(script);

    window.gtag("js", new Date());
    window.gtag("config", measurementId, {
        anonymize_ip: true
    });
}

function loadClarity(projectId) {
    if (!hasValue(projectId) || window.clarity) {
        return;
    }

    ((c, l, a, r, i, t, y) => {
        c[a] = c[a] || function () {
            (c[a].q = c[a].q || []).push(arguments);
        };
        t = l.createElement(r);
        t.async = 1;
        t.src = "https://www.clarity.ms/tag/" + i;
        y = l.getElementsByTagName(r)[0];
        y.parentNode.insertBefore(t, y);
    })(window, document, "clarity", "script", projectId);
}

function applyTrackingConsent(consentValue) {
    if (consentValue === "accepted") {
        if (trackingConfig.googleAnalyticsEnabled) {
            loadGoogleAnalytics(trackingConfig.googleAnalyticsMeasurementId);
        }
        if (trackingConfig.clarityEnabled) {
            loadClarity(trackingConfig.clarityProjectId);
        }
    }

    if (cookieBanner) {
        cookieBanner.hidden = consentValue === "accepted" || consentValue === "rejected";
    }
}

function setTrackingConsent(consentValue) {
    window.localStorage.setItem(trackingConsentKey, consentValue);
    applyTrackingConsent(consentValue);
}

const savedTrackingConsent = window.localStorage.getItem(trackingConsentKey);
if (cookieBanner && !savedTrackingConsent) {
    cookieBanner.hidden = false;
}

if (cookieAcceptBtn) {
    cookieAcceptBtn.addEventListener("click", () => setTrackingConsent("accepted"));
}

if (cookieRejectBtn) {
    cookieRejectBtn.addEventListener("click", () => setTrackingConsent("rejected"));
}

if (savedTrackingConsent) {
    applyTrackingConsent(savedTrackingConsent);
}
