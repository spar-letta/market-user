package auth.service;

import auth.entity.County;
import auth.entity.SubCounty;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.UUID;

public interface CountyService {
    void createCountyAndSubCounty(County item);

    Page<County> getCounties(String countyName, Pageable pageable);

    Page<SubCounty> getSubCounties(String countyName, UUID countyPublicId, Pageable pageable);
}
