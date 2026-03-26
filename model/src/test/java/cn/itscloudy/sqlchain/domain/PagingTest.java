package cn.itscloudy.sqlchain.domain;

import cn.itscloudy.sqlchain.TestUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class PagingTest {

    @ParameterizedTest
    @CsvSource({
            "1, 2, 0, 2",
            "1, 10, 0, 10",
            "2, 5, 5, 10",
            "2, 10, 10, 20"
    })
    void shouldGetFromAndTo(int page, int size, int from, int to) {
        PagingParams params = PagingParams.of(page, size);

        assertEquals(from, params.getFrom());
        assertEquals(to, params.getTo());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, true",
            "1, 10, true",
            "2, 5, false",
            "3, 10, false"
    })
    void shouldRecognizePage1As1stPage(int page, int size, boolean is1stPage) {
        PagingParams params = PagingParams.of(page, size);

        assertEquals(is1stPage, params.isFirstPage());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2, 10, 5",
            "1, 5, 10, 2",
            "2, 5, 20, 4",
            "5, 5, 40, 8"
    })
    void shouldGetPage(int pageNum, int size, long total, int totalPages) {
        PagingParams pagingParams = PagingParams.of(pageNum, size);

        Page<Object> page = Page.of(pagingParams, Collections.emptyList(), total);
        assertEquals(pageNum, page.getPage());
        assertEquals(size, page.getSize());
        assertEquals(total, page.getTotal());
        assertEquals(totalPages, page.getTotalPages());
    }

    @ParameterizedTest
    @CsvSource({
            "1, 2",
            "1, 5",
            "2, 6",
            "5, 10"
    })
    void shouldGetEmptyPage(int pageNum, int size) {
        PagingParams pagingParams = PagingParams.of(pageNum, size);

        Page<Object> page = Page.empty(pagingParams);
        assertEquals(pageNum, page.getPage());
        assertEquals(size, page.getSize());
        assertEquals(0, page.getTotal());
        assertEquals(0, page.getTotalPages());
    }

    @Test
    void shouldMutate() {
        Page<Integer> integerPage = Page.of(PagingParams.of(1, 2), Arrays.asList(1, 2, 5, 10), 10L);
        Page<String> stringPage = integerPage.mutate(Object::toString);

        TestUtil.assertList(stringPage.getContent(), "1", "2", "5", "10");
        assertEquals(1, stringPage.getPage());
        assertEquals(2, stringPage.getSize());
        assertEquals(10, stringPage.getTotal());
        assertEquals(5, stringPage.getTotalPages());
    }
}
