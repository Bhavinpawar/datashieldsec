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
