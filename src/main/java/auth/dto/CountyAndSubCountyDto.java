package auth.dto;

import lombok.Builder;

import java.util.List;

public record CountyAndSubCountyDto(List<CountySubCountyDto> countySubCounties) {

    public record CountySubCountyDto(CountyDto countyDto, List<SubCountyDto> subCounties){}

    @Builder
    public record CountyDto(String countyName, String countyCode){}

    @Builder
    public record SubCountyDto(String countyName){}
}
