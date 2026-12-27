package org.example.bs_lingxin.system.operationlog.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.example.bs_lingxin.system.operationlog.dto.OperationLogPageQueryDTO;
import org.example.bs_lingxin.system.operationlog.entity.OperationLog;


import java.util.List;

@Mapper
public interface OperationLogMapper {

    /** 新增操作日志 */
    int insert(OperationLog operationLog);

    /**
     * 分页查询操作日志（Offset 方式）
     * @param dto 查询条件
     * @param offset 偏移量，由 Service 根据 current/size 计算
     * @return 日志列表
     */
    List<OperationLog> selectOperationLogPageOffset(@Param("dto") OperationLogPageQueryDTO dto,
                                                    @Param("offset") Long offset);

    /** 查询筛选后的总条数，条件与分页查询一致 */
    Long selectOperationLogCount(@Param("dto") OperationLogPageQueryDTO dto);
}
