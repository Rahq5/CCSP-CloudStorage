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

    // this should hold the file size, not determined yet
    // i need to know why do i need this for file sizes  
    final Long MAX_BYTES = 67L;



}
