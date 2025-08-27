library(stringr)

images <- read.csv("images.csv", header = TRUE, stringsAsFactors = FALSE)

arrows_paths <- images[grepl("arrow", images[["path"]]), "path"]
images <- images[!grepl("arrow", images[["path"]]),] # Remove all rows that contain reference images
images$original_path <- rep(NA, nrow(images)) # Create a new column that will contain the path to the original image


for (path in arrows_paths) {
  # rownames(images[grepl(path, images[["patient_id"]]), "path"])
  patient_id <- str_extract(path, "s[0-9]+")
  organ <- str_extract(path, "heart|stomach|lung|liver|kidney|brain")

  images$original_path[images[["patient_id"]] == patient_id & images[["organ"]] == organ] <- path
}

images$unique_id <- seq(1, nrow(images))
images$patient_id <- gsub("s", "", images$patient_id)

images <- images[c("unique_id", "patient_id", "original_path", "path", "organ", "mask_type", "visual_type", "correct")]

write.table(images, "images_reorganized.csv", row.names = FALSE, sep = ",", 
            fileEncoding = "UTF-8", quote = FALSE, col.names = FALSE)

# file.exists("/Users/edoardofilippi/Development/WiMa/wima2025_exhibit/images/s1384_lung_arrow.png")
