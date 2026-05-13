package com.zcm.hotwordinsight.service.impl;

import cn.hutool.core.text.csv.CsvData;
import cn.hutool.core.text.csv.CsvReader;
import cn.hutool.core.text.csv.CsvRow;
import cn.hutool.core.text.csv.CsvUtil;
import com.alibaba.excel.EasyExcel;
import com.zcm.hotwordinsight.dto.HotWordDTO;
import com.zcm.hotwordinsight.dto.UploadResultDTO;
import com.zcm.hotwordinsight.entity.ClusterTask;
import com.zcm.hotwordinsight.entity.HotwordData;
import com.zcm.hotwordinsight.service.ClusterTaskService;
import com.zcm.hotwordinsight.service.FileUploadService;
import com.zcm.hotwordinsight.service.HotwordDataService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Service
public class FileUploadServiceImpl implements FileUploadService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of("csv", "xls", "xlsx");

    private static final Set<String> ALLOWED_MIME_TYPES = Set.of(
            "text/csv",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    );

    @Resource
    private ClusterTaskService clusterTaskService;

    @Resource
    private HotwordDataService hotwordDataService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UploadResultDTO uploadAndParse(MultipartFile file) {
        validateFile(file);

        String originalFilename = file.getOriginalFilename();
        String extension = getExtension(originalFilename);

        List<HotWordDTO> parsedList = parseFile(file, extension);

        ClusterTask task = new ClusterTask();
        task.setTaskName(originalFilename);
        task.setKValue(4);
        task.setStatus(0);
        task.setCreateTime(new Date());
        clusterTaskService.save(task);

        Long taskId = task.getId();

        for (HotWordDTO dto : parsedList) {
            HotwordData data = new HotwordData();
            data.setTaskId(taskId);
            data.setKeyword(dto.getKeyword());
            data.setHeat(dto.getHeat());
            data.setProductCount(dto.getProductCount());
            data.setProducts(dto.getProducts());
            data.setCreateTime(new Date());
            hotwordDataService.save(data);
        }

        List<HotWordDTO> preview = parsedList.size() > 10
                ? parsedList.subList(0, 10)
                : parsedList;

        return UploadResultDTO.builder()
                .taskId(taskId)
                .preview(preview)
                .build();
    }

    private void validateFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("文件不能为空");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new RuntimeException("文件大小不能超过10MB");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename == null || !originalFilename.contains(".")) {
            throw new RuntimeException("仅支持 .csv/.xls/.xlsx 文件");
        }

        String extension = getExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new RuntimeException("仅支持 .csv/.xls/.xlsx 文件");
        }

        String contentType = file.getContentType();
        if (contentType != null && !ALLOWED_MIME_TYPES.contains(contentType)) {
            throw new RuntimeException("仅支持 .csv/.xls/.xlsx 文件");
        }
    }

    private String getExtension(String filename) {
        return filename.substring(filename.lastIndexOf('.') + 1).toLowerCase();
    }

    private List<HotWordDTO> parseFile(MultipartFile file, String extension) {
        try {
            if ("csv".equals(extension)) {
                return parseCsv(file);
            } else {
                return parseExcel(file);
            }
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("文件解析失败: " + e.getMessage(), e);
        }
    }

    private List<HotWordDTO> parseCsv(MultipartFile file) throws Exception {
        List<HotWordDTO> result = new ArrayList<>();

        CsvReader reader = CsvUtil.getReader();
        CsvData csvData = reader.read(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8));
        List<CsvRow> rows = csvData.getRows();

        if (rows.isEmpty()) {
            throw new RuntimeException("文件内容为空");
        }

        for (int i = 1; i < rows.size(); i++) {
            CsvRow row = rows.get(i);
            List<String> rawList = row.getRawList();

            if (rawList.size() < 3) {
                throw new RuntimeException("至少需要3列：热词,热度值,关联商品数");
            }

            HotWordDTO dto = new HotWordDTO();
            dto.setKeyword(rawList.get(0));

            try {
                dto.setHeat(Integer.parseInt(rawList.get(1).trim()));
                dto.setProductCount(Integer.parseInt(rawList.get(2).trim()));
            } catch (NumberFormatException e) {
                throw new RuntimeException("第" + (i + 1) + "行数据格式错误");
            }

            dto.setProducts(rawList.size() >= 4 ? rawList.get(3) : "");
            result.add(dto);
        }

        return result;
    }

    private List<HotWordDTO> parseExcel(MultipartFile file) throws Exception {
        List<HotWordDTO> result = new ArrayList<>();

        List<Map<Integer, String>> rows = EasyExcel.read(file.getInputStream())
                .sheet()
                .headRowNumber(0)
                .doReadSync();

        if (rows.isEmpty()) {
            throw new RuntimeException("文件内容为空");
        }

        for (int i = 1; i < rows.size(); i++) {
            Map<Integer, String> row = rows.get(i);
            int colCount = row.size();

            if (colCount < 3) {
                throw new RuntimeException("至少需要3列：热词,热度值,关联商品数");
            }

            HotWordDTO dto = new HotWordDTO();
            dto.setKeyword(row.get(0));

            try {
                dto.setHeat(Integer.parseInt(row.get(1).trim()));
                dto.setProductCount(Integer.parseInt(row.get(2).trim()));
            } catch (NumberFormatException e) {
                throw new RuntimeException("第" + (i + 1) + "行数据格式错误");
            }

            dto.setProducts(colCount >= 4 && row.get(3) != null ? row.get(3) : "");
            result.add(dto);
        }

        return result;
    }
}