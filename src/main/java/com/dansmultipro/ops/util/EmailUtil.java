package com.dansmultipro.ops.util;

import com.dansmultipro.ops.model.User;
import com.dansmultipro.ops.pojo.MailPojo;
import freemarker.template.Configuration;
import freemarker.template.Template;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;
import org.springframework.ui.freemarker.FreeMarkerTemplateUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

@Component
public class EmailUtil {
    private final JavaMailSender emailSender;
    private final Configuration configuration;


    public EmailUtil(JavaMailSender emailSender, Configuration configuration) {
        this.emailSender = emailSender;
        this.configuration = configuration;
    }

    public void sendActivationEmail(User user, String activationLink) {
        String htmlContent = buildActivationEmail(user, activationLink);

        try{
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            helper.setTo(user.getEmail());
            helper.setSubject("Register Success");
            helper.setText(htmlContent, true);

            emailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendCreateTransactionEmail(MailPojo pojo) {

        String htmlContent = buildPaymentCreateEmail(pojo);

        try{
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            helper.setTo(pojo.getEmail());
            helper.setSubject("Create Payment Success");
            helper.setText(htmlContent, true);

            emailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public void sendUpdateTransactionEmail(MailPojo pojo) {

        String htmlContent = buildPaymentUpdateEmail(pojo);

        try{
            MimeMessage message = emailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");

            helper.setTo(pojo.getEmail());
            helper.setSubject("Update Payment Success");
            helper.setText(htmlContent, true);

            emailSender.send(message);

        } catch (MessagingException e) {
            throw new RuntimeException(e);
        }
    }

    public String buildActivationEmail(User user, String activationLink){
        Map<String, Object> model = new HashMap<>();
        model.put("name", user. getName());
        model.put("activationLink", activationLink);
        model.put("date", LocalDate.now().format(DateTimeFormatter.ofPattern("dd-MM-yyyy")));

        return getHtmlTemplate("activationLink.ftl", model);
    }

    public String buildPaymentCreateEmail(MailPojo pojo){
        Map<String, Object> model = new HashMap<>();
        model.put("transactionNumber", pojo.getTransactionNumber());
        model.put("amount", pojo.getAmount());
        model.put("accountNumber", pojo.getAccountNumber());
        model.put("paymentStatus", pojo.getStatus());
        model.put("customer", pojo.getCustomerName());
        model.put("product", pojo.getProductName());
        model.put("paymentGateway", pojo.getGatewayName());

        return getHtmlTemplate("createPaymentEmail.ftl", model);
    }

    public String buildPaymentUpdateEmail(MailPojo pojo){
        Map<String, Object> model = new HashMap<>();
        model.put("transactionNumber", pojo.getTransactionNumber());
        model.put("amount", pojo.getAmount());
        model.put("accountNumber", pojo.getAccountNumber());
        model.put("paymentStatus", pojo.getStatus());
        model.put("customer", pojo.getCustomerName());
        model.put("product", pojo.getProductName());
        model.put("paymentGateway", pojo.getGatewayName());

        return getHtmlTemplate("updatePaymentEmail.ftl", model);
    }

    public String getHtmlTemplate(String templateName, Map<String, Object> model){
        try {
            Template template = configuration.getTemplate(templateName);
            return FreeMarkerTemplateUtils.processTemplateIntoString(template, model);
        } catch (Exception e) {
            throw new RuntimeException("Failed to process email template", e);
        }
    }
}
