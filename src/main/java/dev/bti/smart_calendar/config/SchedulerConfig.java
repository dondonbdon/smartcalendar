package dev.bti.smart_calendar.config;

import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.util.ErrorHandler;

@Slf4j
@Configuration
@EnableScheduling
public class SchedulerConfig {

    @Bean
    public ThreadPoolTaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();

        scheduler.setPoolSize(6);
        scheduler.setThreadNamePrefix("CalendarTask-");

        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setAwaitTerminationSeconds(30);

        scheduler.setErrorHandler(new SchedulerErrorHandler());

        scheduler.initialize();
        return scheduler;
    }

    /**
     * Catches unhandled exceptions in any @Scheduled method
     * preventing silent thread death.
     */
    private static class SchedulerErrorHandler implements ErrorHandler {
        @Override
        public void handleError(@NonNull Throwable t) {
            // You can hook this into your monitoring system (like Sentry or Actuator/Micrometer)
            log.error("CRITICAL: Uncaught exception in scheduled task. Task failed but scheduler remains alive.", t);
        }
    }
}