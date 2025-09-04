package com.example.biomap.dto.message;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

//用於 SQS 佇列的圖片處理訊息
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SqsImageUploadMessage {
    private Long sightingId;
    private String originalFilename;
    private String contentType;
    private String tempFilePath; // 圖片在伺服器上的暫存路徑
}