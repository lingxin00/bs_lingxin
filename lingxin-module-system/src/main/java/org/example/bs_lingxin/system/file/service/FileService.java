package org.example.bs_lingxin.system.file.service;

import jakarta.servlet.http.HttpServletResponse;
import org.example.bs_lingxin.system.file.VO.BatchResultVO;
import org.example.bs_lingxin.system.file.VO.FileVO;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileService {
    FileVO uploadOne(MultipartFile file, String bizType, Long bizId);

    BatchResultVO<FileVO> uploadBatch(List<MultipartFile> files, String bizType, Long bizId);

    void deleteOne(Long id);

    BatchResultVO<Long> deleteBatch(List<Long> ids);

    void preview(Long id, HttpServletResponse response);
}
