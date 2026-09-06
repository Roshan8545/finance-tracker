package com.fintrack.scheduler;

import com.fintrack.service.RecurringTransactionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class RecurringTransactionScheduler {

    private static final Logger log = LoggerFactory.getLogger(RecurringTransactionScheduler.class);

    private final RecurringTransactionService recurringTransactionService;

    public RecurringTransactionScheduler(RecurringTransactionService recurringTransactionService) {
        this.recurringTransactionService = recurringTransactionService;
    }

    /**
     * Nightly job to process all due recurring transactions.
     * Runs at 02:00 UTC every day by default.
     */
    @Scheduled(cron = "${fintrack.recurring.cron:0 0 2 * * ?}")
    public void executeRecurringTransactions() {
        log.info("Starting scheduled recurring transactions processing job...");
        try {
            int count = recurringTransactionService.processDueRecurringTransactions();
            log.info("Scheduled recurring transactions processing job completed. Processed {} transactions.", count);
        } catch (Exception e) {
            log.error("Error occurred while executing scheduled recurring transactions: {}", e.getMessage(), e);
        }
    }
}
