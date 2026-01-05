package com.loan.services;

import com.loan.enums.LoanStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.internet.MimeMessage;

// EmailService.java
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {
    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    public void sendLoanStatusUpdateEmail(String toEmail, String userName, Long loanId, LoanStatus status) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Loan Application Status Update");

            String emailContent = buildLoanStatusEmail(userName, loanId, status);
            helper.setText(emailContent, true);

            mailSender.send(message);
            log.info("Loan status email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send loan status email: {}", e.getMessage());
        }
    }

    private String buildLoanApplicationEmail(String userName, Long loanId) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: #f8f9fa; padding: 20px; text-align: center; }" +
                "        .content { padding: 20px; }" +
                "        .footer { background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h2>Loan Application Submitted</h2>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Dear " + userName + ",</p>" +
                "            <p>Your loan application has been successfully submitted. Your application ID is <strong>#" + loanId + "</strong>.</p>" +
                "            <p>We will review your application and get back to you shortly.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated message. Please do not reply to this email.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }

    public void sendLoanApplicationEmail(String toEmail, String userName, Long loanId) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Loan Application Submitted");

            String emailContent = buildLoanApplicationEmail(userName, loanId);
            helper.setText(emailContent, true);

            mailSender.send(message);
            log.info("Loan application email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send loan application email: {}", e.getMessage());
        }
    }

    public void sendEmail(String toEmail, String subject, String htmlContent) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email sent to: {}", toEmail);
        } catch (Exception e) {
            log.error("Failed to send email: {}", e.getMessage());
        }
    }

    private String buildLoanStatusEmail(String userName, Long loanId, LoanStatus status) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: #f8f9fa; padding: 20px; text-align: center; }" +
                "        .content { padding: 20px; }" +
                "        .status { font-weight: bold; color: #007bff; }" +
                "        .footer { background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h2>Loan Application Status Update</h2>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Dear " + userName + ",</p>" +
                "            <p>Your loan application <strong>#" + loanId + "</strong> status has been updated to: <span class='status'>" + status + "</span></p>" +
                "            <p>Please log in to your account to view more details.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated message. Please do not reply to this email.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }

    private String buildPasswordResetEmail(String userName, String resetLink) {
        return "<!DOCTYPE html>" +
                "<html>" +
                "<head>" +
                "    <style>" +
                "        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }" +
                "        .container { max-width: 600px; margin: 0 auto; padding: 20px; }" +
                "        .header { background-color: #f8f9fa; padding: 20px; text-align: center; }" +
                "        .content { padding: 20px; }" +
                "        .button { display: inline-block; padding: 10px 20px; background-color: #007bff; color: white; text-decoration: none; border-radius: 5px; }" +
                "        .footer { background-color: #f8f9fa; padding: 20px; text-align: center; font-size: 12px; }" +
                "    </style>" +
                "</head>" +
                "<body>" +
                "    <div class='container'>" +
                "        <div class='header'>" +
                "            <h2>Password Reset Request</h2>" +
                "        </div>" +
                "        <div class='content'>" +
                "            <p>Dear " + userName + ",</p>" +
                "            <p>We received a request to reset your password. Click the button below to proceed:</p>" +
                "            <p style='text-align: center;'>" +
                "                <a href='" + resetLink + "' class='button'>Reset Password</a>" +
                "            </p>" +
                "            <p>If you didn't request this reset, please ignore this email. The link will expire in 2 hours.</p>" +
                "        </div>" +
                "        <div class='footer'>" +
                "            <p>This is an automated message. Please do not reply to this email.</p>" +
                "        </div>" +
                "    </div>" +
                "</body>" +
                "</html>";
    }
}



