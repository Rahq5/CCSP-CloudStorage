package com.solidsudogear.ccsp.Helpers;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

@Component
public class SystemConstants {

    final List<String> ALLOWED_EXT = new ArrayList<>(List.of(
        ".pdf",".doc",".docx",".dot",".dotx",".odt",".ott",".rtf",".txt"
        ,".md",".markdown",".tex",".epub",".mobi",".azw",".azw3",".pages"
        ,".wpd",".wps",".djvu",".xps",".oxps",".xls",".xlsx",".xlt",".xltx"
        ,".ods",".ots",".csv",".tsv",".numbers",".ppt",".pptx",".pot",".potx"
        ,".pps",".ppsx",".odp",".otp",".key",".jpg",".jpeg",".jpe",".jfif",".png"
        ,".apng",".gif",".bmp",".webp",".tif",".tiff",".heic",".heif",".avif",".jp2"
        ,".jxl",".ico",".cr2",".cr3",".nef",".arw",".dng",".orf",".rw2",".raw",".psd"
        ,".xcf",".ai",".mp3",".wav",".flac",".aac",".ogg",".oga",".opus",".m4a",".wma"
        ,".aiff",".aif",".aifc",".mid",".midi",".amr",".ape",".wv",".mka",".caf",".mp4"
        ,".m4v",".mkv",".avi",".mov",".wmv",".flv",".webm",".mpg",".mpeg",".mpe",".3gp"
        ,".3g2",".ogv",".m2ts",".mts",".vob",".asf",".f4v",".rm",".rmvb",".json",".jsonl"
        ,".ndjson",".yaml",".yml",".toml",".ini",".log",".parquet",".avro",".orc",".sqlite"
        ,".sqlite3",".ics",".vcf",".bib",".ris",".srt",".vtt",".sub",".ass",".ssa",".lrc"
        ,".gpx",".kml",".kmz",".geojson",".shp",".ttf",".otf",".woff",".woff2",".eot",".stl"
        ,".obj",".fbx",".gltf",".glb",".3ds",".dae",".ply",".dxf",".dwg",".step",".stp",".iges"
        ,".igs",".blend",".skp"
    ));

    // per-file cap enforced in ServiceHelper.validateFile. This is the per-purpose policy limit;
    // the global gate that rejects before the method is entered is spring.servlet.multipart.max-file-size /
    // max-request-size in application properties. 52428800L = 50 MB (50 * 1024 * 1024)
    final Long MAX_BYTES = 52428800L;

    // MIME types Apache Tika may report for the extensions above. The detected type must be in this list
    // AND must match the client's declared Content-Type. "application/octet-stream" is deliberately absent:
    // Tika answers it when it cannot identify the bytes, so an unknown file is rejected (fail closed).
    // NOTE: Tika versions differ on some strings (fonts, RAW photos, 3D/CAD). A type missing here is rejected
    // on purpose; add the exact string Tika reports for a format before enabling it.
    final List<String> DETECTED_ALLOW_LIST = new ArrayList<>(List.of(
        // documents
        "application/pdf", "application/msword", "application/rtf", "text/plain", "text/x-tex"
        ,"text/markdown", "text/x-web-markdown", "application/epub+zip", "application/x-mobipocket-ebook"
        ,"application/vnd.amazon.ebook", "application/vnd.apple.pages", "application/vnd.wordperfect"
        ,"application/vnd.ms-xpsdocument", "application/oxps"
        ,"application/vnd.openxmlformats-officedocument.wordprocessingml.document"
        ,"application/vnd.openxmlformats-officedocument.wordprocessingml.template"
        ,"application/vnd.oasis.opendocument.text", "application/vnd.oasis.opendocument.text-template"
        // spreadsheets
        ,"application/vnd.ms-excel", "text/csv", "text/tab-separated-values", "application/vnd.apple.numbers"
        ,"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        ,"application/vnd.openxmlformats-officedocument.spreadsheetml.template"
        ,"application/vnd.oasis.opendocument.spreadsheet"
        ,"application/vnd.oasis.opendocument.spreadsheet-template"
        // presentations
        ,"application/vnd.ms-powerpoint", "application/vnd.apple.keynote"
        ,"application/vnd.openxmlformats-officedocument.presentationml.presentation"
        ,"application/vnd.openxmlformats-officedocument.presentationml.template"
        ,"application/vnd.openxmlformats-officedocument.presentationml.slideshow"
        ,"application/vnd.oasis.opendocument.presentation"
        ,"application/vnd.oasis.opendocument.presentation-template"
        // images
        ,"image/jpeg", "image/png", "image/apng", "image/gif", "image/bmp", "image/webp", "image/tiff"
        ,"image/heic", "image/heif", "image/avif", "image/jp2", "image/jxl"
        ,"image/vnd.microsoft.icon", "image/x-icon", "image/vnd.adobe.photoshop", "image/x-xcf"
        ,"image/x-canon-cr2", "image/x-canon-cr3", "image/x-nikon-nef", "image/x-sony-arw"
        ,"image/x-adobe-dng", "image/x-olympus-orf", "image/x-panasonic-rw2", "image/x-raw"
        // audio
        ,"audio/mpeg", "audio/x-wav", "audio/wav", "audio/vnd.wave", "audio/flac", "audio/x-flac"
        ,"audio/aac", "audio/ogg", "audio/opus", "audio/mp4", "audio/x-m4a", "audio/x-ms-wma"
        ,"audio/aiff", "audio/x-aiff", "audio/midi", "audio/x-midi", "audio/amr", "audio/x-ape"
        ,"audio/x-wavpack", "audio/x-matroska"
        // video
        ,"video/mp4", "video/x-m4v", "video/x-matroska", "video/x-msvideo", "video/quicktime"
        ,"video/x-ms-wmv", "video/x-flv", "video/webm", "video/mpeg", "video/3gpp", "video/3gpp2"
        ,"video/ogg", "video/mp2t", "video/x-ms-asf", "video/x-f4v", "video/vnd.rn-realvideo"
        // data / text
        ,"application/json", "application/x-ndjson", "application/yaml", "application/x-yaml"
        ,"text/x-yaml", "application/toml", "text/x-toml", "application/x-sqlite3"
        ,"application/vnd.sqlite3", "application/gpx+xml", "application/vnd.google-earth.kml+xml"
        ,"application/vnd.google-earth.kmz", "application/geo+json", "text/vcard", "text/calendar"
        // fonts
        ,"font/ttf", "application/x-font-ttf", "font/otf", "application/x-font-otf"
        ,"font/woff", "application/font-woff", "font/woff2", "application/font-woff2"
        ,"application/vnd.ms-fontobject"
        // 3D / CAD
        ,"model/stl", "application/sla", "model/gltf+json", "model/gltf-binary"
        ,"application/x-blender", "image/vnd.dwg", "image/vnd.dxf"
    ));



}
