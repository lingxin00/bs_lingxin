package org.example.bs_lingxin.common;

import lombok.Data;

import java.util.List;
import java.util.function.Function;

/**
 * 统一分页返回结构：包含当前页记录与总数，空结果返回空列表而不是抛业务异常。
 */
@Data
public class PageResult<T> {

    /** 当前页数据，永不为 null */
    private List<T> records;
    /** 总记录数 */
    private long total;
    /** 当前页码 */
    private long current;
    /** 每页条数 */
    private long size;
    /** 总页数 */
    private long pages;

    public PageResult() {
        this.records = List.of();
    }

    public PageResult(List<T> records, long total, long current, long size) {
        this.records = records == null ? List.of() : records;
        this.total = total;
        this.current = current;
        this.size = size;
        this.pages = size <= 0 ? 0 : (total + size - 1) / size;
    }

    public static <T> PageResult<T> of(List<T> records, long total, long current, long size) {
        return new PageResult<>(records, total, current, size);
    }

    public static <T> PageResult<T> empty(long current, long size) {
        return new PageResult<>(List.of(), 0, current, size);
    }

    /**
     * 把当前页记录转换为 VO/其它类型，分页信息保持不变。
     */
    public <R> PageResult<R> map(Function<T, R> mapper) {
        return new PageResult<>(records.stream().map(mapper).toList(), total, current, size);
    }
}
