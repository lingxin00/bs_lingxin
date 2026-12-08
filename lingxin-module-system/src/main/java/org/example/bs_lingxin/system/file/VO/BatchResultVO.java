package org.example.bs_lingxin.system.file.VO;

import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class BatchResultVO<T> {
    private List<T> success = new ArrayList<>();
    private List<Failed> failed = new ArrayList<>();

    @Data public static class Failed {
        private int index;
        private String fileName;
        private String reason;
    }
}