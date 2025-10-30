package auth.dto;

import lombok.*;

import java.io.Serializable;
import java.util.UUID;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class PatientEventDto implements Serializable {
    private String action;

    private String description;

    private String comment;

    private UUID entityId;

    private UUID actionBy;

    private EntityType entityType;

    public enum EntityType {
        out_patient, in_patient, finance, member
    }
}
