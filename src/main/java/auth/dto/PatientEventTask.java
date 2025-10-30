package auth.dto;

import lombok.*;

@Setter
@Getter
@ToString
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PatientEventTask {

    private PatientEventDto patientEventDto;
    private String actionedById;
    private String actionedByComment;
}
