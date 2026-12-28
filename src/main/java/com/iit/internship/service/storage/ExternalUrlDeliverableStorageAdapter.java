package com.iit.internship.service.storage;

import com.iit.internship.exception.BusinessRuleException;
import org.springframework.stereotype.Component;

import java.net.URI;

/** Adapts external HTTP(S) links to the application's deliverable storage contract. */
@Component
public class ExternalUrlDeliverableStorageAdapter implements DeliverableStorageAdapter {

    @Override
    public String store(String resourceReference) {
        try {
            URI uri = URI.create(resourceReference.trim()).normalize();
            String scheme = uri.getScheme();
            if (uri.getHost() == null || scheme == null
                    || !(scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"))) {
                throw new BusinessRuleException("Le livrable doit etre une URL HTTP ou HTTPS valide.");
            }
            return uri.toASCIIString();
        } catch (IllegalArgumentException exception) {
            throw new BusinessRuleException("Le livrable doit etre une URL HTTP ou HTTPS valide.");
        }
    }

    @Override
    public void delete(String storedReference) {
        // External resources belong to their provider; deleting a deliverable removes only our reference.
    }
}
