package client.services;

import commons.CollectionDetails;
import com.google.inject.Inject;
import commons.FileAttachment;
import commons.Note;
import jakarta.ws.rs.client.Client;
import jakarta.ws.rs.client.ClientBuilder;
import jakarta.ws.rs.client.Entity;
import jakarta.ws.rs.client.WebTarget;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.glassfish.jersey.client.ClientConfig;
import org.glassfish.jersey.media.multipart.FormDataMultiPart;
import org.glassfish.jersey.media.multipart.MultiPartFeature;
import org.glassfish.jersey.media.multipart.file.StreamDataBodyPart;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Base64;

public class FileService {

    private final String baseUrl;
    private Note currentNote;
    private FileAttachment currentFile;
    @Inject
    public FileService(ConfigService configService) {
        this.baseUrl = configService.getDefaultCollectionDetails().getServerURL();
    }
    public String getBaseUrl(){
        return baseUrl;
    }
    public boolean uploadFile(Note note, File selectedFile) {
        if (note == null || selectedFile == null) {
            System.out.println("No note selected or no file chosen.");
            return false;
        }
        String uploadUrl = baseUrl + "api/notes/" + note.getId() + "/files";

        try {
            byte[] fileBytes = Files.readAllBytes(selectedFile.toPath());

            currentFile = new FileAttachment();
            currentFile.setFileName(selectedFile.getName());
            currentFile.setFileType(Files.probeContentType(selectedFile.toPath()));
            currentFile.setFileContent(fileBytes);

            Client client = ClientBuilder.newClient(new ClientConfig()).register(MultiPartFeature.class);
            WebTarget target = client.target(uploadUrl);
            FormDataMultiPart multiPart = new FormDataMultiPart();
            StreamDataBodyPart filePart = new StreamDataBodyPart("file", new ByteArrayInputStream(fileBytes),
                        currentFile.getFileName(), MediaType.valueOf(currentFile.getFileType()));
            multiPart.bodyPart(filePart);
            multiPart.field("fileName", selectedFile.getName());
            multiPart.field("fileType", currentFile.getFileType());

            System.out.println("Upload URL: " + uploadUrl);
            String fileName = URLEncoder.encode(selectedFile.getName(), StandardCharsets.UTF_8);
            fileName = fileName.replace("+", "%20");
            String getUrl = uploadUrl + "/" + fileName;
            System.out.println("Get URL: " + getUrl);
            Response response = target
                    .request(MediaType.APPLICATION_JSON)
                    .post(Entity.entity(multiPart, multiPart.getMediaType()));

            System.out.println(response.getStatus());

            if (response.getStatus() == 404) {
                throw new RuntimeException("Note not found on the server!");
            }

            return response.getStatus() == 200;

        } catch (Exception e) {
            System.err.println(e.getMessage());
            return false;
        }
    }

    public FileAttachment getCurrentFile() {
        return currentFile;
    }
}
