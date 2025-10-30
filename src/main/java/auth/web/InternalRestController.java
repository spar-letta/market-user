package auth.web;

import auth.entity.User;
import auth.service.UserService;
import auth.utils.views.BaseView;
import com.fasterxml.jackson.annotation.JsonView;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/internal")
@RequiredArgsConstructor
public class InternalRestController {

    private static final Logger log = LoggerFactory.getLogger(InternalRestController.class);
    private final UserService userService;

    @GetMapping("/user")
    @JsonView(BaseView.internalView.class)
    public User user(@RequestParam String username) {
        User oneUser = userService.getOneUser(username);
        return oneUser;
    }

    @GetMapping("/user/{publicIc}")
    @JsonView(BaseView.internalView.class)
    public User userByPublicId(@PathVariable String publicIc) {
        User oneUser = userService.getOneUserByPublicId(UUID.fromString(publicIc));
        return oneUser;
    }

    @GetMapping(value = "/validateUserHasRole")
    public Map<String, Boolean> validateUserHasRole(@RequestParam String roleName,
                                                    @RequestParam UUID userPublicId) {
        return userService.validateUserRole(roleName, userPublicId);
    }
}
