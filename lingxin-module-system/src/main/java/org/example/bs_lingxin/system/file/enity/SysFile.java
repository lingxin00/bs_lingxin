package org.example.bs_lingxin.system.file.enity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 上传文件元数据实体，对应数据库表 sys_file。
 */
@Data
@TableName("sys_file")
public class SysFile {
    /** 主键 ID，数据库自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 业务类型，标识文件所属的业务场景（由上传接口传入） */
    private String bizType;

    /** 业务 ID，关联上述业务类型下的具体业务记录（由上传接口传入） */
    private Long bizId;

    /** 上传者类型，取值为 Sa-Token 登录设备类型（StpUtil.getLoginDeviceType()） */
    private String ownerType;

    /** 上传者 ID，取值为当前登录用户 ID（StpUtil.getLoginIdAsLong()） */
    private Long ownerId;

    /** 原始文件名，即客户端上传时的文件名（file.getOriginalFilename()） */
    private String fileName;

    /** 对象存储键，格式为 yyyy/MM/dd/<32位UUID>.<扩展名>，相对于配置的文件根目录 */
    private String objectKey;

    /** 文件访问 URL，由 urlPrefix 与 objectKey 拼接而成 */
    private String url;

    /** 文件大小，单位字节 */
    private Long size;

    /** 文件 MIME 类型，取自上传文件的 Content-Type */
    private String mime;

    /** 文件状态码，上传时置为 1（正常） */
    private Integer status;

    /** 创建时间，插入记录时由 MyBatis-Plus 自动填充 */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}