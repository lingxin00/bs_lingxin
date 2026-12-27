package org.example.bs_lingxin.system.file.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.example.bs_lingxin.common.constant.LoginDevice;
import org.example.bs_lingxin.common.enums.ResultCode;
import org.example.bs_lingxin.common.exception.BusinessException;
import org.example.bs_lingxin.system.file.VO.BatchResultVO;
import org.example.bs_lingxin.system.file.VO.FileVO;
import org.example.bs_lingxin.system.file.config.FileProperties;
import org.example.bs_lingxin.system.file.enity.SysFile;
import org.example.bs_lingxin.system.file.mapper.SysFileMapper;
import org.example.bs_lingxin.system.file.service.FileCleaner;
import org.example.bs_lingxin.system.file.service.FileService;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** 文件业务实现：上传、删除与预览 */
@Service
public class FileServiceImpl implements FileService {
    private final SysFileMapper mapper;
    private final FileProperties props;
    private final FileCleaner cleaner;

    public FileServiceImpl(SysFileMapper mapper, FileProperties props,  FileCleaner cleaner) {
        this.mapper = mapper;
        this.props = props;
        this.cleaner = cleaner;
    }

    /**
     * 单个文件上传
     * */
    @Override
    public FileVO uploadOne(MultipartFile file, String bizType, Long bizId) {
        if (file == null || file.isEmpty()){
            throw new BusinessException(ResultCode.FILE_EMPTY);
        }
        String ext = extension(file.getOriginalFilename());
        if (!Set.of("jpg", "jpeg", "png", "webp", "pdf").contains(ext)){
            throw new BusinessException(ResultCode.FILE_TYPE_UNSUPPORTED);
        }
        if (file.getSize() > 1024 * 1024 * 5L){
            throw new BusinessException(ResultCode.FILE_TOO_LARGE);
        }
        //根据时间和UUID设置为文件名称
        String key = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) //获取当前时间并格式化
                + "/" + UUID.randomUUID().toString().replace("-","")+ "." + ext; // 32 位十六进制字符串作为文件名
        Path p = safePath(key);
        try {
            Files.createDirectories(p.getParent());
            Files.copy(file.getInputStream(),p);
            SysFile file1 = new SysFile();
            file1.setBizId(bizId);
            file1.setBizType(bizType);
            file1.setOwnerType(StpUtil.getLoginDeviceType());
            file1.setOwnerId(StpUtil.getLoginIdAsLong());
            file1.setFileName(file.getOriginalFilename());
            file1.setObjectKey(key);
            file1.setUrl(props.getUrlPrefix() + "/" +key);
            file1.setSize(file.getSize());
            file1.setMime(file.getContentType());
            file1.setStatus(1);
            mapper.insert(file1);
            return new FileVO(file1);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(p);
            } catch (IOException ignored) {}
            throw new BusinessException(ResultCode.FILE_UPLOAD_FAILED);
        }
    }

    /**
     * 批量文件上传
     * */
    @Override
    public BatchResultVO<FileVO> uploadBatch(List<MultipartFile> files, String bizType, Long bizId) {
        BatchResultVO<FileVO> batchResultVO = new BatchResultVO<>();
        for (int i = 0 ; i < files.size() ; i++){
            try {
                batchResultVO.getSuccess().add(uploadOne(files.get(i),bizType,bizId));
            } catch (Exception e) {
                BatchResultVO.Failed f = new BatchResultVO.Failed();
                // 失败文件在批次中的下标
                f.setIndex(i);
                f.setFileName(files.get(i).getOriginalFilename());
                f.setReason(e.getMessage());
                batchResultVO.getFailed().add(f);
            }
        }
        return batchResultVO;
    }

    /**
     * 删除单个文件
     * */
    @Override
    public void deleteOne(Long id) {
        SysFile file = mapper.selectById(id);
        if (file == null || file.getStatus() != 1 ){
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        checkOwner(file);
        file.setStatus(0);
        mapper.updateById(file);
        cleaner.deleteQuietly(file.getObjectKey());
    }

    /**
     * 批量删除文件
     * */
    @Override
    public BatchResultVO<Long> deleteBatch(List<Long> ids) {
        BatchResultVO<Long> r = new BatchResultVO<>();
        for (int i = 0; i < ids.size(); i++) {
            try { deleteOne(ids.get(i)); r.getSuccess().add(ids.get(i)); }
            catch (BusinessException e) {
                BatchResultVO.Failed f = new BatchResultVO.Failed();
                f.setIndex(i); f.setFileName(String.valueOf(ids.get(i)));
                f.setReason(e.getMessage());
                r.getFailed().add(f);
            }
        }
        return r;
    }

    /**
     * 文件预览
     * */
    @Override
    public void preview(Long id, HttpServletResponse response) {
        SysFile file = mapper.selectById(id);
        if (file == null || file.getStatus() != 1){
            throw new BusinessException(ResultCode.FILE_NOT_FOUND);
        }
        checkOwner(file);
        Path p = safePath(file.getObjectKey());
        if (!Files.exists(p)){
            throw new BusinessException(ResultCode.FILE_LOST);
        }
        //设置响应头
        response.setContentType(file.getMime() == null ? "application/octet-stream" : file.getMime());
        //文件名用 UTF-8 编码，避免中文乱码
        String name = URLEncoder.encode(file.getFileName() == null ? "file" : file.getFileName(), StandardCharsets.UTF_8);
        response.setHeader("Content-Disposition", "inline; filename=\"" + name + "\"");
        try {
            //以流式将文件写入响应输出流
            Files.copy(p,response.getOutputStream());
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_PREVIEW_FAILED);
        }
    }

    /**
     * 文件权限访问验证
     * */
    private void checkOwner(SysFile file){
        String d =StpUtil.getLoginDeviceType();
        if (LoginDevice.ADMIN.equals(d)){
            return;
        }
        if (! d.equals(file.getOwnerType()) || StpUtil.getLoginIdAsLong() != file.getOwnerId()){
            throw new BusinessException(ResultCode.FILE_ACCESS_DENIED);
        }
    }

    /**
     *  检查文件存储路径
     * */
    private Path safePath(String key){
        //读取存储目录，转为绝对路径并规范化
        Path root = Paths.get(props.getDir()).toAbsolutePath().normalize();
        //把用户传入的路径拼接到根目录下
        Path p = root.resolve(key).normalize();
        //p.startsWith(root) 是Path 段级比较，
        if (! p.startsWith(root)){
            throw new BusinessException(ResultCode.FILE_PATH_INVALID);
        }
        return p;
    }

    /**
     * 获取文件拓展名
     * */
    private String extension(String name){
        //获取文件拓展名
        int i = name == null ? -1 : name.lastIndexOf(".");
        //判断是否存在扩展名
        return i < 0 ? "" :name.substring(i+1).toLowerCase();
    }
}
