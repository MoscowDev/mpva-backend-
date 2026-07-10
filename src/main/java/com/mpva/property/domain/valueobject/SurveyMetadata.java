package com.mpva.property.domain.valueobject;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Embeddable
@NoArgsConstructor
@AllArgsConstructor
public class SurveyMetadata {

    @Column(name = "survey_plan_number", length = 100)
    private String surveyPlanNumber;

    @Column(name = "plot_number", length = 100)
    private String plotNumber;

    @Column(name = "block_number", length = 100)
    private String blockNumber;

    @Column(name = "land_area_sqm", precision = 12, scale = 4)
    private BigDecimal landAreaSqm;

    @Column(name = "land_use", length = 100)
    private String landUse;

    @Column(name = "gps_latitude", precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(name = "gps_longitude", precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "gps_accuracy_meters", precision = 6, scale = 2)
    private BigDecimal gpsAccuracyMeters;
}
