package com.datashieldsec.datashieldsec.tracking;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "app.tracking")
public class TrackingProperties {

    private boolean googleAnalyticsEnabled;
    private String googleAnalyticsMeasurementId;
    private boolean clarityEnabled;
    private String clarityProjectId;

    public boolean isGoogleAnalyticsEnabled() {
        return googleAnalyticsEnabled;
    }

    public void setGoogleAnalyticsEnabled(boolean googleAnalyticsEnabled) {
        this.googleAnalyticsEnabled = googleAnalyticsEnabled;
    }

    public String getGoogleAnalyticsMeasurementId() {
        return googleAnalyticsMeasurementId;
    }

    public void setGoogleAnalyticsMeasurementId(String googleAnalyticsMeasurementId) {
        this.googleAnalyticsMeasurementId = googleAnalyticsMeasurementId;
    }

    public boolean isClarityEnabled() {
        return clarityEnabled;
    }

    public void setClarityEnabled(boolean clarityEnabled) {
        this.clarityEnabled = clarityEnabled;
    }

    public String getClarityProjectId() {
        return clarityProjectId;
    }

    public void setClarityProjectId(String clarityProjectId) {
        this.clarityProjectId = clarityProjectId;
    }
}
