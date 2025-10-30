package auth.utils.web;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Created by daniel.olanga on 11/22/2015.
 */
@Getter
@Setter
@NoArgsConstructor
public class RestApiValidationError {

    private String fieldName, message;
    public RestApiValidationError(String fieldName, String message) {
        this.fieldName = fieldName;
        this.message = message;
    }
}