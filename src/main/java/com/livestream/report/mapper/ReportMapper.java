package com.livestream.report.mapper;

import com.livestream.report.dto.request.ReportRequest;
import com.livestream.report.dto.response.ReportResponse;
import com.livestream.report.entity.Report;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReportMapper {
    Report toReport(ReportRequest request);

    ReportResponse toReportResponse(Report report);
}
