package com.tweb.ideashop.services;

import com.tweb.ideashop.enums.EmailTemplate;
import com.tweb.ideashop.modules.EmailFactory;
import com.tweb.ideashop.persistance.entity.ConfirmationEmail;
import com.tweb.ideashop.persistance.entity.User;
import com.tweb.ideashop.persistance.repository.ConfirmationEmailRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.HashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

@Service
public class ConfirmationEmail_Service {
    private final ConfirmationEmailRepository confirmationEmailRepository;
    private final EmailFactory emailFactory;

    @Autowired
    public ConfirmationEmail_Service(ConfirmationEmailRepository confirmationEmailRepository, EmailFactory emailFactory) {
        this.confirmationEmailRepository = confirmationEmailRepository;
        this.emailFactory = emailFactory;
    }

    private String getBaseUrl() {
        HttpServletRequest request = ((ServletRequestAttributes) Objects.requireNonNull(RequestContextHolder.getRequestAttributes()))
                .getRequest();

        return request.getScheme() + "://" + request.getServerName()
                + (request.getServerPort() != 80 && request.getServerPort() != 443
                ? ":" + request.getServerPort() : "");
    }

    public void sendConfirmationEmail(User user) {
        try {
            ConfirmationEmail confirmationEmail = new ConfirmationEmail();
            confirmationEmail.setId(UUID.randomUUID());
            confirmationEmail.setUser(user);

            HashMap<String, Object> parametersMap = new HashMap<>();
            parametersMap.put("confirm", confirmationEmail.getId());
            parametersMap.put("name", user.getName());
            parametersMap.put("server", getBaseUrl());

            emailFactory.sendTemplateMail(user.getEmail(), EmailTemplate.ACTIVATEACCOUNT, parametersMap);
            confirmationEmailRepository.save(confirmationEmail);
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
            throw new RuntimeException("sendConfirmationEmail(): Error sending confirmation email");
        }
    }

    public User checkConfirmationEmail(UUID confirmationEmailId) {
        Optional<ConfirmationEmail> confirmationEmailQuery = confirmationEmailRepository.findById(confirmationEmailId);
        if (confirmationEmailQuery.isEmpty()) { throw new RuntimeException("checkConfirmationEmail(): Confirmation email not found"); }

        ConfirmationEmail confirmationEmail = confirmationEmailQuery.get();
        User user = confirmationEmail.getUser();

        return user;
    }

    public Optional<ConfirmationEmail> getConfirmationEmail(UUID confirmationEmailId) {
        return confirmationEmailRepository.findById(confirmationEmailId);
    }

    public Optional<ConfirmationEmail> getConfirmationEmail(User user) {
        return confirmationEmailRepository.findByUser(user);
    }

    public void deleteConfirmationEmail(UUID confirmationEmailId) {
        confirmationEmailRepository.deleteById(confirmationEmailId);
    }
}
