package auth.utils.exceptions;


import auth.utils.web.RestApiException;
import auth.utils.web.RestApiHttpStatus;

/**
 * Created by Elphas Khajira on 10/25/16.
 */
public class ConstraintValidationException extends RestApiException {
    private static final long serialVersionUID = 1L;

    public ConstraintValidationException() {
        super(RestApiHttpStatus.INTERNAL_SERVER_ERROR);
    }
}