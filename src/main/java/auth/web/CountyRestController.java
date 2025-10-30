package auth.web;

import auth.application.doc.Examples;
import auth.entity.County;
import auth.entity.SubCounty;
import auth.service.CountyService;
import auth.utils.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RequestMapping("/counties")
@RestController
@RequiredArgsConstructor
@SecurityScheme(
        name = "Jwt",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        in = SecuritySchemeIn.HEADER,
        bearerFormat = "JWT"
)
public class CountyRestController {
    private final CountyService countyService;

    @PreAuthorize("hasAuthority('READ_COUNTIES')")
    @GetMapping
    @Operation(responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(example = Examples.COUNTY_OK_RESPONSE)))})
    @JsonView(BaseView.CountyView.class)
    public Page<County> getCounties(@RequestParam(name = "countyName", required = false) String countyName,
                                    @Parameter(hidden = true) @PageableDefault(size = 50, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return countyService.getCounties(countyName, pageable);
    }

    @PreAuthorize("hasAuthority('READ_COUNTIES')")
    @GetMapping("/{countyPublicId}/subCounties")
    @Operation(responses = {
            @ApiResponse(responseCode = "200", description = "OK", content = @Content(mediaType = "application/json", schema = @Schema(example = Examples.COUNTY_OK_RESPONSE)))})
    @JsonView(BaseView.CountyView.class)
    public Page<SubCounty> getSubCounties(@PathVariable(name = "countyPublicId") UUID countyPublicId,
                                          @RequestParam(name = "searchParam", required = false) String countyName,
                                          @Parameter(hidden = true) @PageableDefault(size = 50, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return countyService.getSubCounties(countyName, countyPublicId, pageable);
    }
}
