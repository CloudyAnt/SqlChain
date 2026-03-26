package cn.itscloudy.sqlchain.domain;

import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class ListAndCount<T> {

    private List<T> list;

    private long total;
}
