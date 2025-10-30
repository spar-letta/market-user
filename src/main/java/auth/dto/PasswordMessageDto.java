package auth.dto;

import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class PasswordMessageDto {
    private String userName;
    private String password;
    private String recipientEmail;
    private String recipientFirstName;
}
