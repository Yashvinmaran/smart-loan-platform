package com.loan.services;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import com.loan.entities.DocumentEntity;
import com.loan.entities.User;
import com.loan.repository.DocumentRepository;
import com.loan.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Map;


@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {
    private final Cloudinary cloudinary;
    private final DocumentRepository documentRepository;
    private final UserRepository userRepository;

    public DocumentEntity uploadDocument(MultipartFile file, String userId, String documentType)
            throws IOException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Upload to Cloudinary
        Map<String, Object> uploadResult = cloudinary.uploader().upload(file.getBytes(),
                ObjectUtils.asMap(
                        "resource_type", "auto",
                        "folder", "loan_documents/" + userId
                ));

        String documentUrl = (String) uploadResult.get("secure_url");
        String publicId = (String) uploadResult.get("public_id");

        DocumentEntity document = new DocumentEntity();
        document.setType(documentType);
        document.setFileName(file.getOriginalFilename());
        document.setUrl(documentUrl);
        document.setPublicId(publicId);
        document.setUser(user);

        return documentRepository.save(document);
    }

    public List<DocumentEntity> getUserDocuments(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return documentRepository.findByUser(user);
    }

    public void deleteDocument(Long documentId, String userId) {
        DocumentEntity document = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        if (!document.getUser().getId().equals(userId)) {
            throw new SecurityException("You don't have permission to delete this document");
        }

        try {
            // Delete from Cloudinary
            cloudinary.uploader().destroy(document.getPublicId(), ObjectUtils.emptyMap());
            documentRepository.delete(document);
        } catch (IOException e) {
            log.error("Error deleting document from Cloudinary: {}", e.getMessage());
            throw new RuntimeException("Error deleting document");
        }
    }
}




