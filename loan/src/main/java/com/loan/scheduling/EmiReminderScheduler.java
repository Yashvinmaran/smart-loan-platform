package com.loan.scheduling;

import com.loan.entities.Emi;
import com.loan.repository.EmiRepository;
import com.loan.services.EmailService;
import com.loan.services.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class EmiReminderScheduler {
    private final EmiRepository emiRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;

    // Run daily at 9:00 AM
    @Scheduled(cron = "0 0 9 * * ?")
    public void dailyEmiReminder() {
        LocalDate today = LocalDate.now();

        // Send reminders exactly 1 day before EMI due date
        List<Emi> dueTomorrow = emiRepository.findAll().stream()
                .filter(e -> !e.getPaid() && e.getDueDate().equals(today.plusDays(1)))
                .toList();

        for (Emi e : dueTomorrow) {
            try {
                String userId = e.getLoan().getUser().getId();
                String userName = e.getLoan().getUser().getName();
                String userEmail = e.getLoan().getUser().getEmail();
                String message = "Your EMI of ₹" + e.getAmount() + " for loan #" + e.getLoan().getId() + " is due tomorrow (" + e.getDueDate() + "). Please prepare for payment.";

                // Send in-app notification
                notificationService.createNotification(userId, "EMI Due Tomorrow", message);

                // Send email notification
                String emailSubject = "EMI Due Tomorrow Reminder";
                String emailContent = buildEmiReminderEmail(userName, e.getAmount(), e.getLoan().getId(), e.getDueDate(), "tomorrow");
                emailService.sendEmail(userEmail, emailSubject, emailContent);

                log.info("EMI reminder sent to user {} for EMI {} due tomorrow", userId, e.getId());
            } catch (Exception ex) {
                log.error("Failed to create EMI reminder for emi {}: {}", e.getId(), ex.getMessage());
            }
        }

        // Send reminders for EMIs due today
        List<Emi> dueToday = emiRepository.findAll().stream()
                .filter(e -> !e.getPaid() && e.getDueDate().equals(today))
                .toList();

        for (Emi e : dueToday) {
            try {
                String userId = e.getLoan().getUser().getId();
                String userName = e.getLoan().getUser().getName();
                String userEmail = e.getLoan().getUser().getEmail();
                String message = "Your EMI of ₹" + e.getAmount() + " for loan #" + e.getLoan().getId() + " is due today. Please make the payment.";

                // Send in-app notification
                notificationService.createNotification(userId, "EMI Due Today", message);

                // Send email notification
                String emailSubject = "EMI Due Today Reminder";
                String emailContent = buildEmiReminderEmail(userName, e.getAmount(), e.getLoan().getId(), e.getDueDate(), "today");
                emailService.sendEmail(userEmail, emailSubject, emailContent);

                log.info("EMI reminder sent to user {} for EMI {} due today", userId, e.getId());
            } catch (Exception ex) {
                log.error("Failed to create EMI reminder for emi {}: {}", e.getId(), ex.getMessage());
            }
        }

        // Send reminders for overdue EMIs (after due date)
        List<Emi> overdue = emiRepository.findAll().stream()
                .filter(e -> !e.getPaid() && e.getDueDate().isBefore(today))
                .toList();

        for (Emi e : overdue) {
            try {
                String userId = e.getLoan().getUser().getId();
                String userName = e.getLoan().getUser().getName();
                String userEmail = e.getLoan().getUser().getEmail();
                String message = "Your EMI of ₹" + e.getAmount() + " for loan #" + e.getLoan().getId() + " was due on " + e.getDueDate() + ". Please pay immediately to avoid penalties.";

                // Send in-app notification
                notificationService.createNotification(userId, "Overdue EMI Reminder", message);

                // Send email notification
                String emailSubject = "Overdue EMI Reminder";
                String emailContent = buildOverdueEmiEmail(userName, e.getAmount(), e.getLoan().getId(), e.getDueDate());
                emailService.sendEmail(userEmail, emailSubject, emailContent);

                log.info("Overdue EMI reminder sent to user {} for EMI {}", userId, e.getId());
            } catch (Exception ex) {
                log.error("Failed to create overdue EMI reminder for emi {}: {}", e.getId(), ex.getMessage());
            }
        }
    }

    private String buildEmiReminderEmail(String userName, double amount, Long loanId, LocalDate dueDate, String timing) {
        String timingText = timing.equals("tomorrow") ? "tomorrow" : "today";
        String timingColor = timing.equals("tomorrow") ? "#28a745" : "#ffc107";
        String headerText = timing.equals("tomorrow") ? "EMI Due Tomorrow" : "EMI Due Today";

        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: " + timingColor + "; padding: 20px; text-align: center; color: white; }" +
                "        .content { padding: 20px; }" +
                "        .amount { font-weight: bold; color: #007bff; }" +
                "        .footer { background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h2>" + headerText + "</h2>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Dear " + userName + ",</p>" +
                "            <p>This is a reminder that your EMI payment is due " + timingText + ".</p>" +
                "            <p><strong>Loan ID:</strong> #" + loanId + "</p>" +
                "            <p><strong>Amount Due:</strong> <span class='amount'>₹" + amount + "</span></p>" +
                "            <p><strong>Due Date:</strong> " + dueDate + "</p>" +
                "            <p>Please ensure timely payment to avoid any penalties.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated message. Please do not reply to this email.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }

    private String buildOverdueEmiEmail(String userName, double amount, Long loanId, LocalDate dueDate) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: #ff6b6b; padding: 20px; text-align: center; color: white; }" +
                "        .content { padding: 20px; }" +
                "        .amount { font-weight: bold; color: #dc3545; }" +
                "        .footer { background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h2>Overdue EMI Reminder</h2>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Dear " + userName + ",</p>" +
                "            <p><strong>IMPORTANT:</strong> Your EMI payment is overdue.</p>" +
                "            <p><strong>Loan ID:</strong> #" + loanId + "</p>" +
                "            <p><strong>Amount Due:</strong> <span class='amount'>₹" + amount + "</span></p>" +
                "            <p><strong>Due Date:</strong> " + dueDate + "</p>" +
                "            <p>Please make the payment immediately to avoid additional penalties and interest charges.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated message. Please do not reply to this email.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }
}
