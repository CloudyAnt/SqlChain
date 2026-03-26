package cn.itscloudy.sqlchain.flag;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Flags 操作器 <p>
 * 用来取代 FlagsHolder 接口的功能，以便操作实体中的多个 flags 字段
 */
public class FlagsOperator<F extends Flag> {

    private final Supplier<Integer> flagsGetter;
    private final Consumer<Integer> flagsAssigner;

    public FlagsOperator(Supplier<Integer> flagsGetter, Consumer<Integer> flagsAssigner) {
        this.flagsGetter = flagsGetter;
        this.flagsAssigner = flagsAssigner;
    }

    public void addFlag(F flag) {
        flagsAssigner.accept(flag.addTo(flagsGetter.get()));
    }

    public void removeFlag(F flag) {
        flagsAssigner.accept(flag.removeFrom(flagsGetter.get()));
    }

    public boolean hasFlag(F f) {
        return f.match(flagsGetter.get());
    }
}
