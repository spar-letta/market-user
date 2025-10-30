package auth.dto.events;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class UserCreatedEventDto {
    private String publicId;
    private String action;
    private String description;
    private String userEmail;
    private String userPhoneNumber;
    private String password;
    private String username;
}
