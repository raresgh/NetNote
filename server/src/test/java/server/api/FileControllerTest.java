package server.api;

import commons.FileAttachment;
import commons.Note;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;
import server.database.CollectionRepository;
import server.database.FileRepository;
import server.database.NoteRepository;
import server.services.CollectionService;
import server.services.FileService;
import server.services.NoteService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class FileControllerTest {

    @InjectMocks
    private FileController fileController;
    @InjectMocks
    private NoteService noteService;
    @InjectMocks
    private FileService fileService;
    @InjectMocks
    private CollectionService collectionService;
    @Mock
    private NoteRepository noteRepository;
    @Mock
    private CollectionRepository collectionRepository;
    @Mock
    private FileRepository fileRepository;

    private Note mockNote;
    private FileAttachment mockFile;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        fileController = new FileController(fileService);

        mockNote = new Note(1L, "", "");
        mockNote.setTitle("Test Note");
        mockNote.setContent("This is a test note.");
        mockNote.setFiles(new ArrayList<>());

        mockFile = new FileAttachment();
        mockFile.setFileName("test.txt");
        mockFile.setFileType("text/plain");
        mockFile.setFileUrl("/api/notes/1/files/test.txt");
        mockFile.setFileContent("Sample file content".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void testUploadFile_Success() throws Exception {
        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Sample file content".getBytes(StandardCharsets.UTF_8)
        );

        // Mock behaviors
        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(mockNote));
        when(fileRepository.save(any(FileAttachment.class))).thenAnswer(invocation -> {
            FileAttachment fileAttachment = invocation.getArgument(0);
            fileAttachment.setId(1L); // Mock generated ID
            return fileAttachment;
        });

        ResponseEntity<String> response = fileController.uploadFile(
                1L,
                multipartFile,
                "test.txt",
                "text/plain"
        );

        // Assertions
        assertEquals(200, response.getStatusCode().value());
        assertEquals("File uploaded successfully with ID: 1", response.getBody());
        assertEquals(1, mockNote.getFiles().size());

        FileAttachment uploadedFile = mockNote.getFiles().get(0);
        assertEquals("test.txt", uploadedFile.getFileName());
        assertEquals("text/plain", uploadedFile.getFileType());
        assertEquals("/api/notes/1/files/test.txt", uploadedFile.getFileUrl());
    }


    @Test
    void testUploadFile_NoteNotFound() throws Exception {
        MockMultipartFile multipartFile = new MockMultipartFile(
                "file",
                "test.txt",
                "text/plain",
                "Sample file content".getBytes(StandardCharsets.UTF_8)
        );

        when(noteRepository.existsById(1L)).thenReturn(false);

        ResponseEntity<String> response = fileController.uploadFile(
                1L,
                multipartFile,
                "test.txt",
                "text/plain"
        );

        assertEquals(404, response.getStatusCode().value());
        assertEquals("Note not found", response.getBody());
    }

    @Test
    void testGetFileContent_Success() {
        mockNote.getFiles().add(mockFile);
        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(mockNote));

        var response = fileController.getFileContent(1L, "test.txt");
        assertEquals(200, response.getStatusCode().value());

    }

    @Test
    void testRenameFile() {
        String newName = "newTest.txt";
        mockNote.getFiles().add(mockFile);

        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(mockNote));

        var response = fileController.renameFile(1L, "test.txt", newName);

        System.out.println(response.getBody());

        assertEquals(200, response.getStatusCode().value());
        assertEquals("File renamed successfully to newTest.txt", response.getBody());
        assertEquals(newName, mockFile.getFileName()); // Verify the updated file name
        assertEquals("/api/notes/1/files/newTest.txt", mockFile.getFileUrl()); // Verify the updated URL
    }



    @Test
    void testDeleteFile() {
        mockNote.getFiles().add(mockFile);

        when(noteRepository.existsById(1L)).thenReturn(true);
        when(noteRepository.findById(1L)).thenReturn(Optional.of(mockNote));

        var response = fileController.deleteFile(1L, "test.txt");

        assertEquals(200, response.getStatusCode().value());
        assertEquals("File deleted successfully.", response.getBody());
        assertEquals(0, mockNote.getFiles().size()); // Ensure file was removed
    }


}



