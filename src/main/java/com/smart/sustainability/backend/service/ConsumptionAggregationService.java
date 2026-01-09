package com.smart.sustainability.backend.service;

import com.smart.sustainability.backend.model.dto.SolarAggregateDto;

public interface ConsumptionAggregationService {

    SolarAggregateDto aggregateDaily();

    SolarAggregateDto aggregateMonthly();

    SolarAggregateDto aggregateYearly();

    void seedMockDataIfEmpty();
}
