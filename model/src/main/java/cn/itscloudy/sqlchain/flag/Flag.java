package cn.itscloudy.sqlchain.flag;

import java.util.ArrayList;
import java.util.List;

/**
 * 每个 Flag 对象表示为 bitmap 中的一位
 */
public interface Flag {

    int ordinal();

    default int flagValue() {
        return (int) Math.pow(2, ordinal());
    }

    default int addTo(int flags) {
        return flags | flagValue();
    }

    default int removeFrom(int flags) {
        return flags & ~flagValue();
    }

    default boolean match(int flags) {
        return (flagValue() & flags) == flagValue();
    }

    default boolean antiMatch(int flags) {
        return (flagValue() & flags) == 0;
    }

    static int collect(Flag... flags) {
        int flagsI = 0;
        for (Flag flag : flags) {
            flagsI = flag.addTo(flagsI);
        }
        return flagsI;
    }

    static boolean match(int flags, int otherFlags) {
        return (flags & otherFlags) == otherFlags;
    }

    static boolean match(int flags, Flag flag) {
        int flagValue = flag.flagValue();
        return (flags & flagValue) == flagValue;
    }

    static Operator operate(int flags) {
        return new Operator(flags);
    }

    class Operator {

        private int flags;

        private Operator(int flags) {
            this.flags = flags;
        }

        public Operator add(Flag another) {
            flags |= another.flagValue();
            return this;
        }
        public Operator add(int otherFlags) {
            flags |= otherFlags;
            return this;
        }

        public Operator remove(Flag flagToRm) {
            flags = flags & ~flagToRm.flagValue();
            return this;
        }

        public Operator remove(int flagsToRm) {
            flags = flags & ~flagsToRm;
            return this;
        }

        public List<Integer> toFlagValueList() {
            ArrayList<Integer> flagValueList = new ArrayList<>();
            int f = 1;
            while (f <= flags) {
                if (match(f)) {
                    flagValueList.add(f);
                }
                f = f << 1;
            }
            return flagValueList;
        }

        public boolean match(Flag another) {
            return Flag.match(flags, another.flagValue());
        }

        public boolean match(int otherFlags) {
            return Flag.match(flags, otherFlags);
        }

        public int toFlags() {
            return flags;
        }
    }
}
