package auth.utils.exceptions;

import auth.utils.web.RestApiException;
import auth.utils.web.RestApiHttpStatus;

/**
 * Created by daniel.olanga on 11/22/2015.
 */
public class ResourceNotFoundRestApiException extends RestApiException {
    private static final long serialVersionUID = 1L;

    public ResourceNotFoundRestApiException() {
        super(RestApiHttpStatus.NOT_FOUND);
    }
}