package auth.dto.request;

import auth.dto.datatypes.TypeOfUser;
import jakarta.validation.constraints.*;

import java.util.UUID;

public record CreateCountyUserDTO(@NotBlank
                                  @Size(max = 250)
                                  String firstName,

                                  @NotBlank
                                  @Size(max = 250)
                                  String lastName,

                                  @Size(max = 250)
                                  String otherName,

                                  @Email
                                  @NotBlank
                                  @Size(max = 250)
                                  String contactEmail,

                                  @Size(max = 20)
                                  String contactPhoneNumber,

                                  @NotBlank
                                  String userNationalId,

                                  @NotNull
                                  UUID countyPublicId,

                                  UUID subCountyPublicId,

                                  @NotNull
                                  TypeOfUser typeOfUser
) {
}
