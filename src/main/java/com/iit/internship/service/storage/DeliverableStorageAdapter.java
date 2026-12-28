package com.iit.internship.service.storage;

/** Application-facing storage contract for deliverable resources. */
public interface DeliverableStorageAdapter {

    String store(String resourceReference);

    void delete(String storedReference);
}
