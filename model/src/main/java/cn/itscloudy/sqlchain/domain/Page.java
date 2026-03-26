package cn.itscloudy.sqlchain.domain;

import cn.itscloudy.sqlchain.CollectionUtil;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * 页
 *
 * @param <T> 内容类型
 */
@Getter
@Setter
@ToString
public class Page<T> {

    /**
     * 总页数
     */
    @Schema(name = "总页数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer totalPages;

    /**
     * 总数量
     */
    @Schema(name = "总数量", requiredMode = Schema.RequiredMode.REQUIRED)
    private Long total;

    /**
     * 每页条数
     */
    @Schema(name = "每页条数", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer size;

    /**
     * 当前页码
     */
    @Schema(name = "页码", requiredMode = Schema.RequiredMode.REQUIRED)
    private Integer page;

    /**
     * 结果集合
     */
    @Schema(name = "结果集合", requiredMode = Schema.RequiredMode.REQUIRED)
    private List<T> content;

    private Page() {
    }

    public Page(PagingParams params, List<T> content, Long total) {
        this.content = content;

        if (total == null) {
            total = 0L;
        }

        // 计算总页数
        Integer size = params.getSize();
        int totalPages = 0;
        if (size != null && 0 != size) {
            totalPages = (int) (total / size);
            if (total % size != 0) {
                totalPages += 1;
            }
        }

        // 设置当期页数
        Integer page = params.getPage();
        if (page == null) {
            page = 1;
        }

        this.page = page;
        this.size = size;
        this.total = total;
        this.totalPages = totalPages;
    }

    public static <T> Page<T> of(PagingParams params, List<T> content, Long total) {
        return new Page<>(params, content, total);
    }

    public static <T> Page<T> empty(PagingParams page) {
        return new Page<>(page, Collections.emptyList(), 0L);
    }

    public void forEach(Consumer<T> consumer) {
        content.forEach(consumer);
    }

    public <U> Page<U> mutate(Function<T, U> mutator) {
        List<U> us = CollectionUtil.list(content, mutator);
        Page<U> uPage = new Page<>();
        uPage.setPage(this.page);
        uPage.setSize(this.size);
        uPage.setTotal(this.total);
        uPage.setTotalPages(this.totalPages);
        uPage.setContent(us);
        return uPage;
    }
}
