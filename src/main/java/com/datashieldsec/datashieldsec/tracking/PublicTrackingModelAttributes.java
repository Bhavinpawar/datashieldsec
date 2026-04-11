package com.datashieldsec.datashieldsec.tracking;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class PublicTrackingModelAttributes {

    private final TrackingProperties trackingProperties;

    public PublicTrackingModelAttributes(TrackingProperties trackingProperties) {
        this.trackingProperties = trackingProperties;
    }

    @ModelAttribute("trackingGoogleAnalyticsEnabled")
    public boolean trackingGoogleAnalyticsEnabled(HttpServletRequest request) {
        return isPublicPage(request) && trackingProperties.isGoogleAnalyticsEnabled();
    }

    @ModelAttribute("trackingGoogleAnalyticsMeasurementId")
    public String trackingGoogleAnalyticsMeasurementId(HttpServletRequest request) {
        return isPublicPage(request) ? safe(trackingProperties.getGoogleAnalyticsMeasurementId()) : "";
    }

    @ModelAttribute("trackingClarityEnabled")
    public boolean trackingClarityEnabled(HttpServletRequest request) {
        return isPublicPage(request) && trackingProperties.isClarityEnabled();
    }

    @ModelAttribute("trackingClarityProjectId")
    public String trackingClarityProjectId(HttpServletRequest request) {
        return isPublicPage(request) ? safe(trackingProperties.getClarityProjectId()) : "";
    }

    private boolean isPublicPage(HttpServletRequest request) {
        String uri = request.getRequestURI();
        return uri == null || !uri.startsWith("/admin");
    }

    private String safe(String value) {
        return value == null ? "" : value;
    }
}
