package be.kdg.sa.restaurantservice.infrastructure.scheduler;

import be.kdg.sa.restaurantservice.application.publicationschedule.ScheduleExecutorService;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationSchedule;
import be.kdg.sa.restaurantservice.domain.publicationschedule.PublicationScheduleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class PublicationScheduler {

    private final PublicationScheduleRepository publicationSchedules;
    private final ScheduleExecutorService executorService;
    private final Logger logger = LoggerFactory.getLogger(PublicationScheduler.class);

    public PublicationScheduler(
            PublicationScheduleRepository publicationSchedules,
            ScheduleExecutorService executorService
    ) {
        this.publicationSchedules = publicationSchedules;
        this.executorService = executorService;
    }

    @Scheduled(fixedRate = 30_000) // every 30 seconds
    public void checkSchedules() {
        LocalDateTime now = LocalDateTime.now();
        logger.info("Checking schedules at {}", now);
        List<PublicationSchedule> due = publicationSchedules.findDueSchedules(now);
        for (PublicationSchedule s : due) {
            logger.info("Executing schedule {}", s);
            executorService.executeSchedule(s);
        }
    }

}
