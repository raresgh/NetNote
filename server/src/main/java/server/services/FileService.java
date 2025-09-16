package server.services;

import commons.FileAttachment;
import commons.Note;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import server.database.FileRepository;
import server.database.NoteRepository;

import java.io.IOException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class FileService {
    @Autowired
    private FileRepository fileRepository;
    @Autowired
    private NoteRepository noteRepository;

    /**
     * Retrieves all file attachments from the repository.
     *
     * @return a list of {@code FileAttachment} objects representing all files stored in the repository
     */
    public List<FileAttachment> getAllFiles() {
        return fileRepository.findAll();
    }

    /**
     * Uploads a file attachment by saving it to the repository.
     *
     * @param file the file attachment object to be uploaded
     * @return the saved file attachment object
     */
    public FileAttachment uploadFile(FileAttachment file) {
        return fileRepository.save(file);
    }

    /**
     * Updates a file attachment associated with a given note ID.
     * This method processes the provided file, encodes the file name,
     * and saves the updated file information to the repository.
     *
     * @param noteId the unique identifier of the note to which the file is associated
     * @param file the new file data provided as a MultipartFile
     * @param fileName the name of the file to be updated, which will be URL-encoded
     * @param fileType the type of the file to be updated
     * @return the updated {@code FileAttachment} object after saving it to the repository
     * @throws RuntimeException if an error occurs while processing the file data
     */
    public FileAttachment uploadFile(
            long noteId,
            MultipartFile file,
            String fileName,
            String fileType) {
        validateNoteExists(noteId);

        FileAttachment fileAttachment = new FileAttachment();
        fileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8);
        fileName = fileName.replace("+", "%20");
        fileAttachment.setFileName(fileName);
        fileAttachment.setFileType(fileType);
        try {
            fileAttachment.setFileContent(file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("Failed to process file data", e);
        }

        String fileUrl = "/api/notes/" + noteId + "/files/" + fileName;
        fileAttachment.setFileUrl(fileUrl);

        Note note = noteRepository.findById(noteId).orElseThrow();
        fileAttachment.setNote(note);
        note.getFiles().add(fileAttachment);
        noteRepository.save(note);

        return fileRepository.save(fileAttachment);
    }

    /**
     * Retrieves the content of a file attachment associated with a specific note.
     * The method validates the existence of the note, decodes the file name,
     * and fetches the corresponding file's content in byte array format.
     *
     * @param noteId the unique identifier of the note to which the file is associated
     * @param fileName the name of the file to retrieve, which is URL-decoded within the method
     * @return a byte array representing the*/
    public byte[] getFileContent(long noteId, String fileName) {
        validateNoteExists(noteId);

        Note note = noteRepository.findById(noteId).orElseThrow(
                () -> new RuntimeException("Note not found")
        );

        String decodedName = URLDecoder.decode(fileName, StandardCharsets.UTF_8);

        FileAttachment fileAttachment = note.getFiles()
                .stream()
                .filter(file -> URLDecoder.decode(file.getFileName(), StandardCharsets.UTF_8).equals(decodedName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found"));

        if (fileAttachment.getDecodedFileContent() == null) {
            throw new RuntimeException("File content is empty");
        }

        return fileAttachment.getDecodedFileContent();
    }

    /**
     * Downloads the content of a file attachment associated with a specific note by its ID.
     * This method delegates the process to the {@code getFileContent} method.
     *
     * @param noteId the unique identifier of the note to which the file is associated
     * @param fileName the name of the file to download
     * @return a byte array representing the file's content
     */
    public byte[] downloadFile(long noteId, String fileName) {
        return getFileContent(noteId, fileName);
    }

    /**
     * Renames an existing file associated with a specific note.
     *
     * This method locates the note and file, validates their existence,
     * updates the file name, and adjusts the file URL accordingly.
     * The changes are then saved to the corresponding repositories.
     *
     * @param noteId the unique identifier of the note containing the file to be renamed
     * @param fileName the current name of the file to be renamed
     * @param newName the new name to assign to the file
     * @throws RuntimeException if the note with the specified ID is not found
     *                          or if the file with the given name is not associated with the note
     */
    public void renameFile(long noteId, String fileName, String newName) {
        validateNoteExists(noteId);

        Note note = noteRepository.findById(noteId).orElseThrow(
                () -> new RuntimeException("Note not found")
        );

        FileAttachment fileAttachment = note.getFiles()
                .stream()
                .filter(file -> file.getFileName().equals(fileName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found"));

        fileAttachment.setFileName(newName);
        String newFileUrl = "/api/notes/" + noteId + "/files/" + URLEncoder.encode(newName, StandardCharsets.UTF_8);
        fileAttachment.setFileUrl(newFileUrl);

        noteRepository.save(note);
        fileRepository.save(fileAttachment);
    }



    /**
     * Deletes a file attachment associated with a specific note.
     * Removes the file from the list of attachments for the provided note ID and
     * saves the updated note entity to the repository.
     *
     * @param noteId the unique identifier of the note from which the file is to be deleted
     * @param fileName the name of the file to be deleted
     * @throws RuntimeException if the note with the specified ID is not found or
     *                          if the file with the given name is not associated with the note
     */
    public void deleteFile(long noteId, String fileName) {
        validateNoteExists(noteId);

        Note note = noteRepository.findById(noteId)
                .orElseThrow(() -> new RuntimeException("Note not found"));

        FileAttachment fileAttachment = note.getFiles()
                .stream()
                .filter(file -> file.getFileName().equals(fileName))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("File not found"));

        note.getFiles().remove(fileAttachment);
        noteRepository.save(note);
        fileRepository.delete(fileAttachment);
    }


    /**
     * Retrieves a file attachment by its unique identifier.
     *
     * @param id the unique identifier of the file to retrieve
     * @return the file attachment corresponding to the specified ID
     * @throws RuntimeException if the file with the specified ID is not found
     */
    public FileAttachment getFileById(long id) {
        return fileRepository.findById(id).orElseThrow(
                () -> new RuntimeException("File not found")
        );
    }

    /**
     * Deletes a file record by its ID.
     *
     * @param id the unique identifier of the file to be deleted
     * @throws RuntimeException if the file with the specified ID is not found
     */
    public void deleteFile(long id) {
        FileAttachment file = fileRepository.findById(id).orElseThrow(
                () -> new RuntimeException("File not found")
        );
        fileRepository.delete(file);
    }

    private void validateNoteExists(long noteId) {
        if (!noteRepository.existsById(noteId)) {
            throw new IllegalArgumentException("Note not found");
        }
    }
}
