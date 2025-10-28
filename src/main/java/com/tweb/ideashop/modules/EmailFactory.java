package com.tweb.ideashop.modules;

import com.tweb.ideashop.enums.EmailTemplate;
import io.mailtrap.client.MailtrapClient;
import io.mailtrap.config.MailtrapConfig;
import io.mailtrap.factory.MailtrapClientFactory;
import io.mailtrap.model.request.emails.Address;
import io.mailtrap.model.request.emails.MailtrapMail;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Component
public class EmailFactory {
    private final String from;
    private final MailtrapClient client;

    @Autowired
    public EmailFactory(@Value("${mailtrap.api.token}") String token, @Value("${mailtrap.api.from}") String from) {
        final MailtrapConfig config = new MailtrapConfig.Builder()
                .token(token)
                .build();

        client = MailtrapClientFactory.createMailtrapClient(config);

        this.from = from;
    }

    public MailtrapClient getClient() {
        return client;
    }

    public void sendTemplateMail(String to, EmailTemplate emailTemplate, HashMap<String, Object> templateVariables) {
        final MailtrapMail mail = MailtrapMail.builder()
                .from(new Address(this.from))
                .to(List.of(new Address(to)))
                .templateUuid(emailTemplate.getValue())
                .templateVariables(templateVariables)
                .build();

        try {
            client.send(mail);
        }
        catch (Exception e) {
            throw new RuntimeException("SendTemplateMail(): " + e.getMessage());
        }
    }
}