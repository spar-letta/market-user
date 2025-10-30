package auth.service;

import auth.entity.County;
import auth.entity.SubCounty;
import auth.repository.CountyRepository;
import auth.repository.SubCountyRepository;
import auth.utils.exceptions.BadRequestRestApiException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CountyServiceImpl implements CountyService {

    private final CountyRepository countyRepository;
    private final SubCountyRepository subCountyRepository;


    @Override
    public void createCountyAndSubCounty(County item) {
        if (item.getName() != null && item.getCode() != null && (item.getSubCountyNames() != null)) {
            Optional<County> optionalCounty = countyRepository.findByNameIgnoreCaseAndDeletedIsFalse(item.getName());
            if (!optionalCounty.isPresent()) {
                County county = new County();
                county.setName(item.getName());
                county.setCode(item.getCode());
                County savedCounty = countyRepository.save(county);
                createSubCounty(savedCounty, item.getSubCountyNames());
            }
        }
    }

    @Override
    public Page<County> getCounties(String countyName, Pageable pageable)  {
        if (countyName != null){
            County county = countyRepository.findByNameIgnoreCaseAndDeletedIsFalse(countyName).orElse(null);
            if (county == null){
                return new PageImpl<>(Collections.emptyList(), pageable, 0);
            }
            List<County> counties = Collections.singletonList(county);
            return new PageImpl<>(counties, pageable, counties.size());
        }
        return countyRepository.findAll(pageable);
    }

    @Override
    public Page<SubCounty> getSubCounties(String subCountyName, UUID countyPublicId, Pageable pageable) {
        County county = countyRepository.findByPublicId(countyPublicId).orElse(null);
        if (county == null) {
            return new PageImpl<>(Collections.emptyList(), pageable, 0);
        }

        if (subCountyName != null) {
            return subCountyRepository.findByNameIgnoreCaseAndCountyAndDeletedIsFalse(subCountyName, county)
                    .map(subCounty -> new PageImpl<>(Collections.singletonList(subCounty), pageable, 1))
                    .orElseGet(() -> new PageImpl<>(Collections.emptyList(), pageable, 0));
        }

        return subCountyRepository.findByCounty(county, pageable);
    }


    private void createSubCounty(County savedCounty, List<String> subCountyNames) {
        if (subCountyNames != null && !subCountyNames.isEmpty()) {
            subCountyNames.forEach(subCountyName -> {
                String[] names = subCountyName.split(",");
                Arrays.stream(names).forEach(name -> {
                    Optional<SubCounty> optionalSubCounty = subCountyRepository.findByNameIgnoreCaseAndCountyAndDeletedIsFalse(name, savedCounty);
                    if (!optionalSubCounty.isPresent()) {
                        SubCounty subCounty = new SubCounty();
                        subCounty.setName(name);
                        subCounty.setCounty(savedCounty);
                        subCountyRepository.save(subCounty);
                    }
                });
            });
        }
    }
}
