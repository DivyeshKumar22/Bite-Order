package foodapp.foodapp;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import jakarta.mail.internet.InternetAddress;

@Service
public class EmailSenderService {

    @Autowired
    private JavaMailSender mailSender;

    // Send email method
    public void sendEmail(String to, String subject, String body) {
        MimeMessage message = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(message, true); // true enables HTML content

            // Convert the String email to an InternetAddress
            InternetAddress toAddress = new InternetAddress(to);
            
            helper.setTo(toAddress); // Set the recipient as InternetAddress
            helper.setSubject(subject);
            helper.setText(body, true); // true indicates HTML content
            helper.setFrom("pdivyeshkumar22@gmail.com"); // Replace with your actual sender email

            // Send the email
            mailSender.send(message);
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }
}
