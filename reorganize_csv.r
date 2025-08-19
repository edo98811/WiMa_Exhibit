library(stringr)

images <- read.csv("images.csv", header = TRUE, stringsAsFactors = FALSE)

arrows_paths <- images[grepl("arrow", images[["path"]]), "path"]
images$original_path <- rep(NA, nrow(images))


for (path in arrows_paths) {
  rownames(images[grepl(path, images[["patient_id"]]), "path"])
  patient_id <- str_extract(path, "s[0-9]+")

  images$original_path[images[["patient_id"]] == patient_id] <- path
}

images$patient_id <- gsub("s", "", images$patient_id)

images <- images[c("patient_id", "original_path", "path", "organ", "mask_type", "visual_type", "correct")]

write.table(images, "images_reorganized.csv", row.names = FALSE, sep = ",", 
            fileEncoding = "UTF-8", quote = FALSE, col.names = FALSE)

# file.exists("/Users/edoardofilippi/Development/WiMa/wima2025_exhibit/images/s1384_lung_arrow.png")
