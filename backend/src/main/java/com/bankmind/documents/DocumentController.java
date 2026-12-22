package com.bankmind.documents;

import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.bankmind.audit.InMemoryAuditRepository;
import com.bankmind.audit.AuditCorrelationIds;
import com.bankmind.documents.DocumentDtos.DocumentResponse;
import com.bankmind.documents.DocumentDtos.VersionResponse;
import com.bankmind.identity.AuthDtos.UserResponse;
import com.bankmind.identity.MockAuthenticationService;
import com.bankmind.identity.Role;

@RestController
@RequestMapping("/api/v1/documents")
public class DocumentController {
    private final DocumentManagementService documents;
    private final MockAuthenticationService authentication;
    private final InMemoryAuditRepository audit;

    public DocumentController(
        DocumentManagementService documents,
        MockAuthenticationService authentication,
        InMemoryAuditRepository audit
    ) {
        this.documents = documents;
        this.authentication = authentication;
        this.audit = audit;
    }

    @GetMapping
    public List<DocumentResponse> list(
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId
    ) {
        UserResponse user = requireUser(sessionId);
        return documents.listFor(user.role()).stream().map(DocumentResponse::from).toList();
    }

    @GetMapping("/{documentId}")
    public DocumentResponse get(
        @PathVariable String documentId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireUser(sessionId);
        return DocumentResponse.from(documents.getFor(
            user.role(), documentId, user.id(), correlationId(correlationId, sessionId)
        ));
    }

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> create(
        @RequestPart("metadata") @Valid DocumentMetadataRequest metadata,
        @RequestPart("file") MultipartFile file,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        KnowledgeDocument document = documents.create(
            metadata, file, user.id(), correlationId(correlationId, sessionId)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(document));
    }

    @PutMapping("/{documentId}")
    public DocumentResponse update(
        @PathVariable String documentId,
        @RequestBody @Valid DocumentMetadataRequest metadata,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        return DocumentResponse.from(documents.update(
            documentId, metadata, user.id(), correlationId(correlationId, sessionId)
        ));
    }

    @GetMapping("/{documentId}/versions")
    public List<VersionResponse> versions(
        @PathVariable String documentId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireUser(sessionId);
        return documents.getFor(user.role(), documentId, user.id(), correlationId(correlationId, sessionId))
            .versions().stream().map(VersionResponse::from).toList();
    }

    @PostMapping(value = "/{documentId}/versions", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DocumentResponse> uploadVersion(
        @PathVariable String documentId,
        @RequestPart("metadata") @Valid VersionUploadRequest metadata,
        @RequestPart("file") MultipartFile file,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        KnowledgeDocument document = documents.uploadVersion(
            documentId, metadata, file, user.id(), correlationId(correlationId, sessionId)
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(DocumentResponse.from(document));
    }

    @PostMapping("/{documentId}/activate")
    public DocumentResponse activateLatestDraft(
        @PathVariable String documentId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        return DocumentResponse.from(documents.activateLatestDraft(
            documentId, user.id(), correlationId(correlationId, sessionId)
        ));
    }

    @PostMapping("/{documentId}/versions/{versionId}/activate")
    public DocumentResponse activateVersion(
        @PathVariable String documentId,
        @PathVariable String versionId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        return DocumentResponse.from(documents.activate(
            documentId, versionId, user.id(), correlationId(correlationId, sessionId)
        ));
    }

    @PostMapping("/{documentId}/deactivate")
    public DocumentResponse deactivate(
        @PathVariable String documentId,
        @RequestHeader(value = "X-Session-Id", required = false) String sessionId,
        @RequestHeader(value = "X-Correlation-Id", required = false) String correlationId
    ) {
        UserResponse user = requireAdmin(sessionId, correlationId);
        return DocumentResponse.from(documents.deactivate(
            documentId, user.id(), correlationId(correlationId, sessionId)
        ));
    }

    private UserResponse requireUser(String sessionId) {
        if (sessionId == null || sessionId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "A valid demo session is required.");
        }
        return authentication.getCurrentUser(sessionId)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.UNAUTHORIZED, "A valid demo session is required."
            ));
    }

    private UserResponse requireAdmin(String sessionId, String correlationId) {
        UserResponse user = requireUser(sessionId);
        if (user.role() != Role.ADMIN) {
            audit.accessDenied(user.id(), "ADMIN_DOCUMENTS", correlationId(correlationId, sessionId));
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Administrator role is required.");
        }
        return user;
    }

    private String correlationId(String correlationId, String sessionId) {
        return AuditCorrelationIds.fromRequest(correlationId, sessionId);
    }
}
