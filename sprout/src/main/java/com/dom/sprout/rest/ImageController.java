package com.dom.sprout.rest;

import static java.nio.file.Paths.get;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** REST controller exposing endpoints for managing application images. */
@RestController
@RequestMapping("/api/images")
@Tag(name = "Images")
public class ImageController {

  /**
   * Retrieves an image with the specified filename from the application's static resources.
   *
   * @param fileName the name of the image file to retrieve
   * @return an HTTP response containing the image as a byte array
   * @throws Exception if an error occurs while reading the image file
   */
  @Operation(summary = "Get image", description = "Returns and image according to given filename.")
  @GetMapping("/download/{fileName}")
  public ResponseEntity<?> getImage(@PathVariable String fileName) throws Exception {
    String pathToImg = "sprout\\src\\main\\resources\\static\\" + fileName;
    byte[] image = Files.readAllBytes(new File(pathToImg).toPath());
    return ResponseEntity.status(HttpStatus.OK)
        .contentType(MediaType.valueOf("image/jpeg"))
        .body(image);
  }

  /**
   * Uploads an image using the specified filename and preserves its original file extension.
   * Replaces an existing image if a file with the same name exists.
   *
   * @param file the multipart image file to upload
   * @param fileName the name under which the image will be stored
   * @return a success message upon successful upload
   * @throws Exception if an error occurs while processing or saving the image
   */
  @Operation(summary = "Upload image", description = "Uploads a new image.")
  @PostMapping("/upload/{fileName}")
  public String uploadImage(@RequestParam("file") MultipartFile file, @PathVariable String fileName)
      throws Exception {
    String originalFilename = file.getOriginalFilename();
    if (originalFilename != null) {
      String[] fileData = originalFilename.split("\\.");
      String pathToImg =
          "sprout\\src\\main\\resources\\static\\" + fileName + "." + fileData[fileData.length - 1];
      Files.copy(file.getInputStream(), get(pathToImg), StandardCopyOption.REPLACE_EXISTING);
      return "success";
    } else {
      return "failure";
    }
  }
}
