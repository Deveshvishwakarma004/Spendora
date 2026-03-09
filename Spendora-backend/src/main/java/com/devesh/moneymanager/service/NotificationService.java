package com.devesh.moneymanager.service;

import com.devesh.moneymanager.dto.ExpenseDto;
import com.devesh.moneymanager.entity.ProfileEntity;
import com.devesh.moneymanager.repository.ProfileRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final ProfileRepository profileRepository;
    private final EmailService emailService;
    private final ExpenseService expenseService;

    @Value("${money.manager.frontend.url}")
    private String url;

    // Runs every minute (for testing)
//    @Scheduled(cron = "0 * * * * *", zone = "IST")

    // Production version
    @Scheduled(cron = "0 0 22 * * *", zone = "IST")

    public void sendDailyReminder() {

        log.info("Sending Daily Reminder Emails");

        List<ProfileEntity> profiles = profileRepository.findAll();

        for (ProfileEntity profile : profiles) {

            String body = "Hi " + profile.getFullname() + ",<br><br>"
                    + "This is a friendly reminder to add your income and expenses for today in <b>Spendora</b>."
                    + "<br><br>"
                    + "<a href='" + url + "' "
                    + "style='display:inline-block;"
                    + "padding:12px 20px;"
                    + "background-color:#4CAF50;"
                    + "color:white;"
                    + "text-decoration:none;"
                    + "border-radius:6px;"
                    + "font-weight:bold;"
                    + "font-family:Arial,sans-serif;'>"
                    + "Go to Spendora</a>"
                    + "<br><br>"
                    + "Best Regards,<br>"
                    + "<b>Spendora Team</b>";

            emailService.sendEmail(
                    profile.getEmail(),
                    "Spendora Reminder: Track Today's Expenses",
                    body
            );
        }
        log.info("Job Completed : Daily Email");
    }
    @Scheduled(cron = "0 0 23 * * *", zone = "IST")
    public void sendDailyExpenseSummary(){
        log.info("Job started : sendDailyExpenseSummary()");
        List<ProfileEntity> profiles = profileRepository.findAll();
        for (ProfileEntity profile : profiles) {
          List<ExpenseDto>  todaysExpenses =  expenseService.getExpensesForUserOnDate(profile.getId(), LocalDate.now(ZoneId.of("Asia/Kolkata")));

            if(!todaysExpenses.isEmpty()){
                StringBuilder table;
                table = new StringBuilder();
                table.append("<table style='border-collapse:collapse;width:100%;font-family:Arial,sans-serif;'>");

// Table Header
            table.append("<tr style='background-color:#4CAF50;color:white;'>")
                    .append("<th style='padding:10px;border:1px solid #ddd;'>Name</th>")
                    .append("<th style='padding:10px;border:1px solid #ddd;'>Amount</th>")
                    .append("<th style='padding:10px;border:1px solid #ddd;'>Date</th>")
                    .append("<th style='padding:10px;border:1px solid #ddd;'>Category</th>")
                    .append("</tr>");
         // Table Rows
            for (ExpenseDto expense : todaysExpenses) {

                table.append("<tr>")

                        .append("<td style='padding:8px;border:1px solid #ddd;text-align:center;'>")
                        .append(expense.getName())
                        .append("</td>")

                        .append("<td style='padding:8px;border:1px solid #ddd;text-align:right;'>₹")
                        .append(expense.getAmount())
                        .append("</td>")

                        .append("<td style='padding:8px;border:1px solid #ddd;text-align:center;'>")
                        .append(expense.getDate())
                        .append("</td>")

                        .append("<td style='padding:8px;border:1px solid #ddd;text-align:center;'>")
                        .append(expense.getCategoryId() != null ? expense.getCategoryName() : "N/A")
                        .append("</td>")

                        .append("</tr>");
            }

            table.append("</table>");

                StringBuilder body;
                body = new StringBuilder();

                body.append("Hi ").append(profile.getFullname()).append(",<br><br>");

                body.append("Here is your <b>Spendora Daily Expense Summary</b> for today.<br><br>");

                body.append(table); // your expense table

                body.append("<br>");

                body.append("<a href='").append(url).append("' ")
                        .append("style='display:inline-block;")
                        .append("padding:12px 20px;")
                        .append("background-color:#4CAF50;")
                        .append("color:white;")
                        .append("text-decoration:none;")
                        .append("border-radius:6px;")
                        .append("font-weight:bold;")
                        .append("font-family:Arial,sans-serif;'>")
                        .append("Open Spendora Dashboard</a>");

                body.append("<br><br>");

                body.append("Keep tracking your finances and stay in control 💰");

                body.append("<br><br>");

                body.append("Best Regards,<br>");
                body.append("<b>Spendora Team</b>");
            emailService.sendEmail(profile.getEmail(),"Your daily Expense Summary",body.toString());
        }

        }
        log.info("Job Completed: Daily expense summary");
    }
}