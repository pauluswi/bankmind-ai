package com.bankmind.documents;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("demo")
public class DemoDocumentSeeder implements ApplicationRunner {
    private final DocumentManagementService documents;

    public DemoDocumentSeeder(DocumentManagementService documents) {
        this.documents = documents;
    }

    @Override
    public void run(ApplicationArguments args) {
        documents.seedDemoDocuments();
    }
}
