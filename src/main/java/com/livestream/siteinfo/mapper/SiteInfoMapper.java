package com.livestream.siteinfo.mapper;

import com.livestream.siteinfo.dto.response.SiteInfoResponse;
import com.livestream.siteinfo.entity.SiteInfo;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SiteInfoMapper {
    SiteInfoResponse toSiteInfoResponse(SiteInfo siteInfo);
}
