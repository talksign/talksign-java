package co.talksign.models;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** A file sent as a multipart part (audio, avatar photo / video). */
public final class FilePart {
    private final byte[] bytes;
    private final String filename;
    private final String contentType;

    private FilePart(byte[] bytes, String filename, String contentType) {
        this.bytes = bytes;
        this.filename = filename;
        this.contentType = contentType == null ? "application/octet-stream" : contentType;
    }

    public static FilePart of(byte[] bytes, String filename, String contentType) {
        return new FilePart(bytes, filename, contentType);
    }

    public static FilePart of(Path path, String contentType) throws IOException {
        return new FilePart(Files.readAllBytes(path), path.getFileName().toString(), contentType);
    }

    public byte[] bytes() { return bytes; }
    public String filename() { return filename; }
    public String contentType() { return contentType; }
}
