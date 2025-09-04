package com.example.biomap.listener;

import com.example.biomap.dto.message.SqsImageUploadMessage;
import com.example.biomap.repository.SightingRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.awspring.cloud.sqs.annotation.SqsListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@Component
public class SqsImageWorker {

    private static final Logger logger = LoggerFactory.getLogger(SqsImageWorker.class);
    private static final long MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024; // 5MB
    private static final List<String> ALLOWED_CONTENT_TYPES = Arrays.asList("image/jpeg", "image/png");

    @Autowired
    private S3Client s3Client;

    @Autowired
    private SightingRepository sightingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${aws.s3.bucket-name}")
    private String bucketName;

    @SqsListener("${aws.sqs.queue-url}")
    public void handleImageUploadMessage(String messageJson) {
        logger.info("從 SQS 收到新訊息");
        Path tempFilePath = null;
        try {
            //解析訊息
            SqsImageUploadMessage message = objectMapper.readValue(messageJson, SqsImageUploadMessage.class);
            tempFilePath = Paths.get(message.getTempFilePath());
            File imageFile = tempFilePath.toFile();

            //驗證檔案是否存在
            if (!imageFile.exists()) {
                logger.error("找不到暫存檔案: {}", message.getTempFilePath());
                return;
            }

            //驗證檔案大小和格式
            if (imageFile.length() > MAX_FILE_SIZE_BYTES) {
                logger.error("檔案大小超過 10MB 上限: {}", imageFile.getName());
                cleanup(tempFilePath);
                return;
            }
            if (!ALLOWED_CONTENT_TYPES.contains(message.getContentType())) {
                logger.error("不支援的檔案格式: {}", message.getContentType());
                cleanup(tempFilePath);
                return;
            }

            //上傳到 S3
            String s3Key = "sightings/" + UUID.randomUUID() + "-" + message.getOriginalFilename();
            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(s3Key)
                    .contentType(message.getContentType())
                    .build();

            s3Client.putObject(putObjectRequest, RequestBody.fromFile(imageFile));
            String s3Url = s3Client.utilities().getUrl(builder -> builder.bucket(bucketName).key(s3Key)).toExternalForm();
            logger.info("成功上傳圖片到 S3: {}", s3Url);

            //更新資料庫中的 Sighting 紀錄
            sightingRepository.findById(message.getSightingId()).ifPresent(sighting -> {
                sighting.setPhotoUrl(s3Url);
                sightingRepository.save(sighting);
                logger.info("成功更新 Sighting ID {} 的 photoUrl", message.getSightingId());
            });

        } catch (IOException e) {
            logger.error("處理 SQS 訊息時發生 I/O 錯誤", e);
        } catch (Exception e) {
            logger.error("處理 SQS 訊息時發生未知錯誤", e);
        } finally {
            //清理暫存檔案
            cleanup(tempFilePath);
        }
    }

    private void cleanup(Path path) {
        if (path != null) {
            try {
                Files.deleteIfExists(path);
                logger.info("成功刪除暫存檔案: {}", path);
            } catch (IOException e) {
                logger.error("刪除暫存檔案失敗: {}", path, e);
            }
        }
    }
}
