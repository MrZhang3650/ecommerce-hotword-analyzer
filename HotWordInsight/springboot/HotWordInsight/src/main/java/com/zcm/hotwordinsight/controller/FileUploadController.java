package com.zcm.hotwordinsight.controller;

import com.zcm.hotwordinsight.dto.UploadResultDTO;
import com.zcm.hotwordinsight.response.R;
import com.zcm.hotwordinsight.service.FileUploadService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@Tag(name = "文件上传管理")
@RestController
@RequestMapping("/api/upload")
public class FileUploadController extends BaseController {

    @Resource
    private FileUploadService fileUploadService;

    @Operation(summary = "上传并解析热词文件（CSV/Excel）")
    @PostMapping("/csv")
    public R<UploadResultDTO> uploadCsv(@RequestParam("file") MultipartFile file) {
        UploadResultDTO result = fileUploadService.uploadAndParse(file);
        return R.data(result);
    }
}