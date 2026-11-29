package com.school.management.staff.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.dto.StaffDocumentResponse;
import com.school.management.staff.entity.StaffDocument;
import com.school.management.staff.repository.StaffDocumentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StaffDocumentService {

    private final StaffDocumentRepository documentRepository;
    private final EmployeeRepository employeeRepository;

    @Value("${app.storage.documents-dir:./uploads/staff-documents}")
    private String uploadDir;

    @Transactional(readOnly = true)
    public List<StaffDocumentResponse> getMyDocuments(String employeeId) {
        return documentRepository.findByEmployeeEmpIdOrderByUploadedAtDesc(employeeId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public StaffDocumentResponse uploadDocument(String employeeId, String documentType, MultipartFile file) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("Uploaded file cannot be empty");
        }

        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee record not found"));

        Path employeeFolder = Paths.get(uploadDir, "emp-" + employeeId).toAbsolutePath().normalize();
        Files.createDirectories(employeeFolder);

        String originalName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "document");
        String storedFileName = UUID.randomUUID() + "_" + originalName;
        Path targetPath = employeeFolder.resolve(storedFileName);

        Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

        StaffDocument doc = StaffDocument.builder()
                .employee(employee)
                .documentType(documentType.toUpperCase())
                .fileName(originalName)
                .storagePath(targetPath.toString())
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .verificationStatus("PENDING")
                .build();

        return toResponse(documentRepository.save(doc));
    }

    @Transactional(readOnly = true)
    public Resource loadDocumentFile(String employeeId, Long documentId) throws IOException {
        StaffDocument doc = documentRepository.findByIdAndEmployeeEmpId(documentId, employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found or access denied"));

        Path filePath = Paths.get(doc.getStoragePath()).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        if (!resource.exists() || !resource.isReadable()) {
            throw new IllegalStateException("File could not be read from storage");
        }
        return resource;
    }

    @Transactional(readOnly = true)
    public StaffDocument getDocumentMeta(String employeeId, Long documentId) {
        return documentRepository.findByIdAndEmployeeEmpId(documentId, employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found or access denied"));
    }

    private StaffDocumentResponse toResponse(StaffDocument doc) {
        return StaffDocumentResponse.builder()
                .id(doc.getId())
                .documentType(doc.getDocumentType())
                .fileName(doc.getFileName())
                .contentType(doc.getContentType())
                .fileSize(doc.getFileSize())
                .verificationStatus(doc.getVerificationStatus())
                .uploadedAt(doc.getUploadedAt())
                .build();
    }
}