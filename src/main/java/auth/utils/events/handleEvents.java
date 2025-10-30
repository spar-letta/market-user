package auth.utils.events;

import auth.dto.PatientEventTask;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@RequiredArgsConstructor
@Component
public class handleEvents {

//    @RabbitListener(queues = EventConfig.AUDIT_PROCESSED_QUEUE)
    public void handlePostReportEvent(PatientEventTask patientEventDto) {
        try {
            saveReportRecord2(patientEventDto);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    private void saveReportRecord2(PatientEventTask patientEventDto) {
        log.info("log data from the queue {}", patientEventDto);
    }
}
