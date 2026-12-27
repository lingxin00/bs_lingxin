package org.example.bs_lingxin.system.file.controller;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.example.bs_lingxin.common.Result;
import org.example.bs_lingxin.system.file.VO.BatchResultVO;
import org.example.bs_lingxin.system.file.VO.FileVO;
import org.example.bs_lingxin.system.file.dto.FileDeleteDTO;
import org.example.bs_lingxin.system.file.service.FileService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/** 文件接口：单个与批量上传、删除及预览 */
@RestController
@RequestMapping("/api/file")
public class FileController {
    private final FileService service;
    public FileController(FileService service) { this.service = service; }

    /** 上传单个文件 */
    @PostMapping("/upload")
    public Result<FileVO> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "bizType", defaultValue = "common") String bizType,
            @RequestParam(value = "bizId", required = false) Long bizId) {
        return Result.success(service.uploadOne(file, bizType, bizId));
    }

    /** 批量上传文件 */
    @PostMapping("/upload/batch")
    public Result<BatchResultVO<FileVO>> uploadBatch(
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(value = "bizType", defaultValue = "common") String bizType,
            @RequestParam(value = "bizId", required = false) Long bizId) {
        return Result.success(service.uploadBatch(files, bizType, bizId));
    }

    /** 删除单个文件 */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        service.deleteOne(id);
        return Result.success();
    }

    /** 批量删除文件 */
    @DeleteMapping("/batch")
    public Result<BatchResultVO<Long>> deleteBatch(@Valid @RequestBody FileDeleteDTO dto) {
        return Result.success(service.deleteBatch(dto.getIds()));
    }

    /** 预览文件内容 */
    @GetMapping("/preview/{id}")
    public void preview(@PathVariable Long id, HttpServletResponse response) {
        service.preview(id, response);
    }
}
