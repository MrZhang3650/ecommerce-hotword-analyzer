package com.zcm.hotwordinsight.service;

import com.zcm.hotwordinsight.dto.UploadResultDTO;
import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {

    UploadResultDTO uploadAndParse(MultipartFile file);
}