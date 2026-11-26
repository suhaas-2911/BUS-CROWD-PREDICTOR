package com.buspredict.model;

// The five crowd levels (Low ... Very High) and the colours used for them.
public enum CrowdLevel {
    LOW("Low Crowd", "Plenty of seats available", "#10B981", "#ECFDF5", "crowd-green"),
    MODERATE("Moderate Crowd", "Few seats left, light standing", "#F59E0B", "#FFFBEB", "crowd-yellow"),
    HIGH("High Crowd", "Standing room only, tight commute", "#EA580C", "#FFF7ED", "crowd-orange"),
    VERY_HIGH("Very High Crowd", "Packed bus, boarding delays likely", "#DC2626", "#FEF2F2", "crowd-red");

    private final String label;
    private final String description;
    private final String hexColor;
    private final String bgLightColor;
    private final String cssClass;

    CrowdLevel(String label, String description, String hexColor, String bgLightColor, String cssClass) {
        this.label = label;
        this.description = description;
        this.hexColor = hexColor;
        this.bgLightColor = bgLightColor;
        this.cssClass = cssClass;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }

    public String getHexColor() {
        return hexColor;
    }

    public String getBgLightColor() {
        return bgLightColor;
    }

    public String getCssClass() {
        return cssClass;
    }

    public static CrowdLevel fromOccupancy(double occupancyPercentage) {
        if (occupancyPercentage <= 40.0) {
            return LOW;
        } else if (occupancyPercentage <= 70.0) {
            return MODERATE;
        } else if (occupancyPercentage <= 90.0) {
            return HIGH;
        } else {
            return VERY_HIGH;
        }
    }
}
