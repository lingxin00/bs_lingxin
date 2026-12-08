package org.example.bs_lingxin.system.file.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class FileDeleteDTO {
    @NotEmpty(message = "文件ID列表不能为空")
    private List<Long> ids;
}