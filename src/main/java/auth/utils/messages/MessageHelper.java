package auth.utils.messages;

import auth.dto.AuditEventDto;
import auth.dto.PasswordMessageDto;
import auth.dto.datatypes.EntityTypeDepartment;
import auth.utils.events.EventConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class MessageHelper {
    private static final Logger logger = LoggerFactory.getLogger(MessageHelper.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void convertAuditEventDto(EntityTypeDepartment entityTypeDepartment, String status, String name, String s, String fullName, String actionedById) {
        AuditEventDto auditEventDto = new AuditEventDto();
        auditEventDto.setEntityType(entityTypeDepartment);
        auditEventDto.setMessage(String.format("Status : %s ", status));
        auditEventDto.setActionedByName(fullName);
        auditEventDto.setActionedByPublicId(actionedById);

        logger.info("log audit message : {}", auditEventDto);
        rabbitTemplate.convertAndSend(EventConfig.DIRECT_EXCHANGE, EventConfig.ROUTING_KEY_AUDIT_EVENT_QUEUE, auditEventDto);
    }

    public void convertAndSendPasswordMessageDto(String username, String clearPassword, String contactEmail, String firstName){
        PasswordMessageDto passwordMessageDto = new PasswordMessageDto();
        passwordMessageDto.setUserName(username);
        passwordMessageDto.setPassword(clearPassword);
        passwordMessageDto.setRecipientEmail(contactEmail);
        passwordMessageDto.setRecipientFirstName(firstName);

        logger.info("log password message : {}", passwordMessageDto);
        rabbitTemplate.convertAndSend(EventConfig.DIRECT_EXCHANGE, EventConfig.ROUTING_KEY_PASSWORD_EVENT_QUEUE, passwordMessageDto);
    }
}
