package com.personaldatalake.domain.enums;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public enum FileCategory {
    IMAGES(
            // Common photo formats
            ext("png", "image/png"),
            ext("jpeg", "image/jpeg"),
            ext("jpg", "image/jpeg"),
            ext("bmp", "image/bmp"),
            ext("gif", "image/gif"),
            ext("tiff", "image/tiff"),
            ext("tif", "image/tiff"),
            ext("webp", "image/webp"),
            ext("svg", "image/svg+xml"),
            ext("ico", "image/x-icon"),
            // Modern formats
            ext("heic", "image/heic"),
            ext("heif", "image/heif"),
            ext("avif", "image/avif"),
            // Raw photo formats
            ext("raw", "image/x-raw"),
            ext("cr2", "image/x-canon-cr2"),
            ext("nef", "image/x-nikon-nef"),
            ext("arw", "image/x-sony-arw"),
            ext("dng", "image/x-adobe-dng"),
            // Professional graphics
            ext("psd", "image/vnd.adobe.photoshop"),
            ext("ai", "application/illustrator"),
            ext("eps", "application/postscript")
    ),

    VIDEOS(
            // Common video formats
            ext("mp4", "video/mp4"),
            ext("m4v", "video/x-m4v"),
            ext("mov", "video/quicktime"),
            ext("avi", "video/x-msvideo"),
            ext("mkv", "video/x-matroska"),
            ext("webm", "video/webm"),
            ext("flv", "video/x-flv"),
            ext("wmv", "video/x-ms-wmv"),
            // MPEG variants
            ext("mpeg", "video/mpeg"),
            ext("mpg", "video/mpeg"),
            ext("m2v", "video/mpeg"),
            ext("m2ts", "video/mp2t"),
            ext("mts", "video/mp2t"),
            ext("ts", "video/mp2t"),
            // Mobile and streaming
            ext("3gp", "video/3gpp"),
            ext("3g2", "video/3gpp2"),
            ext("ogv", "video/ogg"),
            ext("vob", "video/x-ms-vob"),
            ext("f4v", "video/x-f4v")
    ),

    DOCUMENTS(
            // PDF
            ext("pdf", "application/pdf"),
            // Microsoft Word
            ext("doc", "application/msword"),
            ext("docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document"),
            ext("docm", "application/vnd.ms-word.document.macroEnabled.12"),
            ext("dot", "application/msword"),
            ext("dotx", "application/vnd.openxmlformats-officedocument.wordprocessingml.template"),
            // Microsoft Excel
            ext("xls", "application/vnd.ms-excel"),
            ext("xlsx", "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"),
            ext("xlsm", "application/vnd.ms-excel.sheet.macroEnabled.12"),
            ext("xlsb", "application/vnd.ms-excel.sheet.binary.macroEnabled.12"),
            ext("xlt", "application/vnd.ms-excel"),
            ext("xltx", "application/vnd.openxmlformats-officedocument.spreadsheetml.template"),
            ext("csv", "text/csv"),
            // Microsoft PowerPoint
            ext("ppt", "application/vnd.ms-powerpoint"),
            ext("pptx", "application/vnd.openxmlformats-officedocument.presentationml.presentation"),
            ext("pptm", "application/vnd.ms-powerpoint.presentation.macroEnabled.12"),
            ext("pps", "application/vnd.ms-powerpoint"),
            ext("ppsx", "application/vnd.openxmlformats-officedocument.presentationml.slideshow"),
            ext("pot", "application/vnd.ms-powerpoint"),
            ext("potx", "application/vnd.openxmlformats-officedocument.presentationml.template"),
            // LibreOffice/OpenOffice
            ext("odt", "application/vnd.oasis.opendocument.text"),
            ext("ods", "application/vnd.oasis.opendocument.spreadsheet"),
            ext("odp", "application/vnd.oasis.opendocument.presentation"),
            ext("odg", "application/vnd.oasis.opendocument.graphics"),
            ext("odf", "application/vnd.oasis.opendocument.formula"),
            // Apple iWork
            ext("pages", "application/vnd.apple.pages"),
            ext("numbers", "application/vnd.apple.numbers"),
            ext("keynote", "application/vnd.apple.keynote"),
            // Text formats
            ext("txt", "text/plain"),
            ext("rtf", "application/rtf"),
            ext("md", "text/markdown"),
            ext("markdown", "text/markdown"),
            // E-books
            ext("epub", "application/epub+zip"),
            ext("mobi", "application/x-mobipocket-ebook"),
            ext("azw", "application/vnd.amazon.ebook"),
            ext("azw3", "application/vnd.amazon.ebook"),
            // Microsoft Access
            ext("mdb", "application/vnd.ms-access"),
            ext("accdb", "application/vnd.ms-access"),
            // Microsoft Visio
            ext("vsd", "application/vnd.visio"),
            ext("vsdx", "application/vnd.ms-visio.drawing"),
            // Email formats
            ext("msg", "application/vnd.ms-outlook"),
            ext("eml", "message/rfc822"),
            ext("emlx", "message/rfc822"),
            ext("mbox", "application/mbox")
    ),

    ARCHIVES(
            // Common archives
            ext("zip", "application/zip"),
            ext("rar", "application/vnd.rar"),
            ext("7z", "application/x-7z-compressed"),
            // Tar archives
            ext("tar", "application/x-tar"),
            ext("gz", "application/gzip"),
            ext("tgz", "application/gzip"),
            ext("bz2", "application/x-bzip2"),
            ext("tbz2", "application/x-bzip2"),
            ext("xz", "application/x-xz"),
            ext("txz", "application/x-xz"),
            // Other compression
            ext("z", "application/x-compress"),
            ext("lz", "application/x-lzip"),
            ext("lzma", "application/x-lzma"),
            ext("cab", "application/vnd.ms-cab-compressed"),
            // Disk images
            ext("iso", "application/x-iso9660-image"),
            ext("img", "application/x-raw-disk-image"),
            ext("dmg", "application/x-apple-diskimage")
    ),

    AUDIO(
            // Common formats
            ext("mp3", "audio/mpeg"),
            ext("m4a", "audio/mp4"),
            ext("aac", "audio/aac"),
            ext("wav", "audio/wav"),
            ext("wave", "audio/wav"),
            // Lossless
            ext("flac", "audio/flac"),
            ext("alac", "audio/x-alac"),
            ext("ape", "audio/ape"),
            ext("wv", "audio/wavpack"),
            // Other formats
            ext("ogg", "audio/ogg"),
            ext("oga", "audio/ogg"),
            ext("opus", "audio/opus"),
            ext("wma", "audio/x-ms-wma"),
            ext("aiff", "audio/aiff"),
            ext("aif", "audio/aiff"),
            ext("au", "audio/basic"),
            // MIDI
            ext("mid", "audio/midi"),
            ext("midi", "audio/midi")
    ),

    CODE(
            ext("java", "text/x-java-source"),
            ext("py", "text/x-python"),
            ext("js", "application/javascript"),
            ext("html", "text/html"),
            ext("css", "text/css"),
            ext("xml", "application/xml"),
            ext("json", "application/json")
    ),

    OTHER();

    public record ExtensionInfo(String extension, String mimeType) {
    }

    private final Map<String, String> extensionToMimeType;

    FileCategory(ExtensionInfo... extensionInfos) {
        this.extensionToMimeType = new HashMap<>();
        for (ExtensionInfo info : extensionInfos) {
            this.extensionToMimeType.put(info.extension().toLowerCase(), info.mimeType());
        }
    }

    private static ExtensionInfo ext(String extension, String mimeType) {
        return new ExtensionInfo(extension, mimeType);
    }

    public String[] getExtensions() {
        return extensionToMimeType.keySet().toArray(new String[0]);
    }

    public Optional<String> getMimeType(String extension) {
        return Optional.ofNullable(extensionToMimeType.get(extension.toLowerCase()));
    }

    public Map<String, String> getExtensionToMimeTypeMap() {
        return new HashMap<>(extensionToMimeType);
    }

    public static FileCategory fromExtension(String extension) {
        String lowerExt = extension.toLowerCase();
        for (FileCategory category : values()) {
            if (category.extensionToMimeType.containsKey(lowerExt)) {
                return category;
            }
        }
        return OTHER;
    }

    public static FileCategory fromMimeType(String mimeType){
        for (FileCategory category : values()) {
            if (category.extensionToMimeType.containsValue(mimeType)) {
                return category;
            }
        }
        return OTHER;
    }

    public static Optional<String> getMimeTypeForExtension(String extension) {
        FileCategory category = fromExtension(extension);
        return category.getMimeType(extension);
    }
}


