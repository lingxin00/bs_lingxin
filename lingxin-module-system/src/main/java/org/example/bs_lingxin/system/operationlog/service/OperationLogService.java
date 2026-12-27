package org.example.bs_lingxin.system.operationlog.service;

import org.example.bs_lingxin.common.PageResult;
import org.example.bs_lingxin.system.operationlog.dto.OperationLogPageQueryDTO;
import org.example.bs_lingxin.system.operationlog.entity.OperationLog;


public interface OperationLogService {

    void saveAsync(OperationLog operationLog);

    PageResult<OperationLog> pageQuery(OperationLogPageQueryDTO dto);
}

