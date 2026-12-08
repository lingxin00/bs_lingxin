package org.example.bs_lingxin.system.file.VO;

import lombok.Data;
import org.example.bs_lingxin.system.file.enity.SysFile;

@Data
public class FileVO {

    private Long id;
    private String url;
    private String fileName;
    private Long size;

    public FileVO(SysFile f) {
        this.id = f.getId(); this.url = f.getUrl();
        this.fileName = f.getFileName(); this.size = f.getSize();
    }
}