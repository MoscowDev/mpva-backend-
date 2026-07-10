package com.mpva.reports.application;

import java.util.Map;

public interface ReportGenerator {
    byte[] generate(String templateName, Map<String, Object> data);
}
