package dev.tahakara.ulak.model;

import lombok.Getter;
import lombok.Setter;

import java.util.List;
import java.util.Map;

@Getter
@Setter
public class Mail {
    private String from;
    private List<String> to;
    private List<String> cc;
    private List<String> bcc;
    private String subject;
    private String text;
    private String html;
    private List<Attachment> attachments;
    private Map<String, String> headers;
    private String replyTo;
    private String messageId;
    private String inReplyTo;
    private List<String> references;

    // Attachment inner class
    @Getter
    @Setter
    public static class Attachment {
        private String fileName;
        private byte[] content;
        private String contentType;
    }
}