package com.example.biomap.service;

import com.example.biomap.dto.message.SqsImageUploadMessage;
import com.example.biomap.entity.Sighting;
import com.example.biomap.exception.AppException;
import com.example.biomap.exception.ResourceNotFoundException;
import com.example.biomap.repository.SightingRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class ImageUploadService {

    private static final Logger logger = LoggerFactory.getLogger(ImageUploadService.class);

    @Autowired
    private SightingRepository sightingRepository;

    @Autowired
    private SqsClient sqsClient;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${aws.sqs.queue-url}")
    private String sqsQueueUrl;

    private final Path tempDir = Paths.get(System.getProperty("java.io.tmpdir"), "biomap-uploads");

    public ImageUploadService() {
        try {
            // 應用程式啟動時建立暫存目錄
            Files.createDirectories(tempDir);
        } catch (IOException e) {
            throw new AppException("無法建立圖片上傳的暫存目錄", e);
        }
    }

    //處理圖片上傳
    public void processImageUpload(Long sightingId, MultipartFile file, String currentUsername) {
        //驗證目擊紀錄是否存在且屬於當前使用者
        Sighting sighting = sightingRepository.findById(sightingId)
                .orElseThrow(() -> new ResourceNotFoundException("Sighting", "id", sightingId));

        if (!sighting.getUser().getUsername().equals(currentUsername)) {
            throw new AccessDeniedException("你沒有權限為此紀錄上傳圖片");
        }

        //將檔案儲存到本地暫存目錄
        String filename = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path tempFilePath = this.tempDir.resolve(filename);

        try {
            file.transferTo(tempFilePath.toFile());
        } catch (IOException e) {
            throw new AppException("儲存暫存圖片失敗", e);
        }

        //建立 SQS 訊息
        SqsImageUploadMessage message = new SqsImageUploadMessage(
                sightingId,
                file.getOriginalFilename(),
                file.getContentType(),
                tempFilePath.toString()
        );

        //發送訊息到 SQS
        try {
            String messageBody = objectMapper.writeValueAsString(message);
            SendMessageRequest sendMessageRequest = SendMessageRequest.builder()
                    .queueUrl(sqsQueueUrl)
                    .messageBody(messageBody)
                    .build();
            sqsClient.sendMessage(sendMessageRequest);
            logger.info("成功發送圖片處理任務到 SQS，Sighting ID: {}", sightingId);
        } catch (JsonProcessingException e) {
            // 如果序列化失敗，刪除暫存檔案以避免遺留檔案
            try {
                Files.deleteIfExists(tempFilePath);
            } catch (IOException ioException) {
                logger.error("刪除失敗的暫存檔案時發生錯誤: {}", tempFilePath, ioException);
            }
            throw new AppException("建立 SQS 訊息失敗", e);
        }
    }
}