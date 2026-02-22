package app.util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

/**
 * A class to handle the email sending process.
 * This class handles:
 * - sending email to specific email address
 */
public class EmailSender {

    /**
     * Create a MimeMessage using the parameters provided.
     *
     * @param toEmailAddress email address of the receiver
     * @param subject        subject of the email
     * @param bodyText       body text of the email
     * @throws MessagingException - if a wrongly formatted address is encountered.
     */
    public static void sendEmail(String toEmailAddress, String subject, String bodyText) throws MessagingException {

        // Initialize email properties
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        // Session setup to login email
        System.setProperty("java.util.logging.ConsoleHandler.level", "OFF");
        System.setProperty("java.util.logging.ConsoleHandler.formatter", "java.util.logging.SimpleFormatter");
        java.util.logging.Logger.getLogger("javax.mail").setLevel(java.util.logging.Level.SEVERE);
        Session session = Session.getInstance(props, new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(
                        "onghuayu5b@gmail.com",
                        "bsypnzkkjzjxeahf"
                );
            }
        });

        // Email preparation
        MimeMessage email = new MimeMessage(session);
        email.setFrom(new InternetAddress("onghuayu5b@gmail.com"));
        email.addRecipient(javax.mail.Message.RecipientType.TO, new InternetAddress(toEmailAddress));
        email.setSubject(subject);
        email.setText(bodyText);

        // Sending email
        Transport.send(email);
    }
}