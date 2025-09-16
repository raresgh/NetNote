package server.api;

import commons.FileAttachment;
import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.data.jpa.domain.JpaSort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import server.database.CollectionRepository;
import server.database.FileRepository;
import server.database.NoteRepository;
import server.services.FileService;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@RestController
@RequestMapping("/api/notes")
public class FileController {

    @Autowired
    private FileService fileService;

    @Autowired
    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping(value = "/{noteId}/files", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<String> uploadFile(
            @PathVariable("noteId") long noteId,
            @RequestPart("file") MultipartFile file,
            @RequestParam("fileName") String fileName,
            @RequestParam("fileType") String fileType) {

        try {
            FileAttachment uploadedFile = fileService.uploadFile(
                    noteId, file, fileName, fileType
            );
            return ResponseEntity.ok("File uploaded successfully with ID: " + uploadedFile.getId());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


    @GetMapping("/{noteId}/files/{fileName}")
    public ResponseEntity<byte[]> getFileContent(@PathVariable("noteId") long noteId,
                                                 @PathVariable("fileName") String fileName) {
        try {
            byte[] content = fileService.getFileContent(noteId, fileName);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "inline; filename=\"" + fileName + "\"")
                    .body(content);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @GetMapping("/{noteId}/files/{fileName}/download")
    public ResponseEntity<byte[]> downloadFile(@PathVariable("noteId") long noteId,
                                               @PathVariable("fileName") String fileName) {
        try {
            byte[] content = fileService.downloadFile(noteId, fileName);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"" + fileName + "\"")
                    .body(content);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(null);
        }
    }

    @PatchMapping("/{noteId}/files/{fileName}")
    public ResponseEntity<String> renameFile(@PathVariable("noteId") long noteId,
                                             @PathVariable("fileName") String fileName,
                                             @RequestParam("newName") String newName) {
        try {
            fileService.renameFile(noteId, fileName, newName);
            return ResponseEntity.ok("File renamed successfully to " + newName);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    @DeleteMapping("/{noteId}/files/{fileName}")
    public ResponseEntity<String> deleteFile(@PathVariable("noteId") long noteId,
                                             @PathVariable("fileName") String fileName) {
        try {
            fileService.deleteFile(noteId, fileName);
            return ResponseEntity.ok("File deleted successfully.");
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}
