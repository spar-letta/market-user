package auth.dto;

import auth.dto.datatypes.EntityTypeDepartment;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class AuditEventDto {
    private EntityTypeDepartment entityType;
    private String message;
    private String subProcessName;
    private String actionedByName;
    private String actionedByPublicId;
}
