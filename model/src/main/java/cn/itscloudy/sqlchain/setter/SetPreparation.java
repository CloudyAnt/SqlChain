package cn.itscloudy.sqlchain.setter;

import lombok.Getter;

import java.util.function.Consumer;

/**
 * 链式 设置准备
 *
 * @param <I> 信息提供对象 id 类型
 * @param <T> 信息提供对象类型
 */
public class SetPreparation<I, T> {

    @Getter
    private final I id;

    /**
     * 设置器。设置根据 id 找到的
     */
    private final Consumer<T> consumer;

    /**
     * 找不到时的处理方案
     */
    private final Consumer<I> onNotFound;

    /**
     * 下一个设置准备
     */
    private SetPreparation<I, T> next;

    /**
     * 第一个设置准备
     */
    private final SetPreparation<I, T> first;

    /**
     * @param id       信息提供对象 id
     * @param consumer 信息提供对象消费者
     */
    public SetPreparation(I id, Consumer<T> consumer) {
        this(id, consumer, i -> {
        });
    }

    /**
     * @param id       信息提供对象 id
     * @param consumer 信息提供对象消费者
     */
    public SetPreparation(I id, Consumer<T> consumer, Consumer<I> onNotFound) {
        this.id = id;
        this.consumer = consumer;
        this.onNotFound = onNotFound;
        this.first = this;
    }

    private SetPreparation(I id, Consumer<T> consumer, Consumer<I> onNotFound, SetPreparation<I, T> first) {
        this.id = id;
        this.consumer = consumer;
        this.onNotFound = onNotFound;
        this.first = first;
    }

    /**
     * 设置下一个设置准备
     */
    public SetPreparation<I, T> setNext(I id, Consumer<T> consumer) {
        this.next = new SetPreparation<>(id, consumer, i -> {
        }, first());
        return this.next;
    }

    public SetPreparation<I, T> setNext(I id, Consumer<T> consumer, Consumer<I> onNotFound) {
        this.next = new SetPreparation<>(id, consumer, onNotFound, first());
        return this.next;
    }

    public void accept(T t) {
        consumer.accept(t);
    }

    public void notFound() {
        onNotFound.accept(id);
    }

    public SetPreparation<I, T> next() {
        return next;
    }

    public SetPreparation<I, T> first() {
        return first;
    }
}
