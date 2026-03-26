package cn.itscloudy.sqlchain;

import com.google.common.primitives.Primitives;

import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharsetEncoder;
import java.nio.charset.StandardCharsets;

/**
 * Field-to-Data Mapper
 */
class Field2DataMapper {
    private static final CharsetEncoder charsetEncoder = StandardCharsets.UTF_8.newEncoder();
    private Field2DataMapper() {
    }

    /**
     * 将对象转为在 sql 中使用的值
     *
     * @param o 对象
     * @return sql 中使用的值
     */
    public static String object2sqlValue(Object o) {
        if (o == null) {
            return "null";
        } else if (Primitives.isWrapperType(o.getClass()) && !Character.class.equals(o.getClass())) {
            return o.toString();
        }
        return escape(o);
    }

    private static String escape(Object o) {
        String x = o.toString();
        int stringLength = x.length();
        if (!isEscapeNeededForString(x, stringLength)) {
            return "'" + x + "'";
        }

        StringBuilder buf = new StringBuilder((int) (x.length() * 1.1D));
        buf.append('\'');
        for (int i = 0; i < stringLength; ++i) {
            char c = x.charAt(i);
            switch (c) {
                case '\u0000':
                    buf.append('\\');
                    buf.append('0');
                    break;
                case '\n':
                    buf.append('\\');
                    buf.append('n');
                    break;
                case '\r':
                    buf.append('\\');
                    buf.append('r');
                    break;
                case '\u001a':
                    buf.append('\\');
                    buf.append('Z');
                    break;
                case '\'':
                    buf.append('\'');
                    buf.append('\'');
                    break;
                case '\\':
                    buf.append('\\');
                    buf.append('\\');
                    break;
                case '¥':
                case '₩':
                    if (charsetEncoder != null) {
                        CharBuffer cbuf = CharBuffer.allocate(1);
                        ByteBuffer bbuf = ByteBuffer.allocate(1);
                        cbuf.put(c);
                        cbuf.position(0);
                        charsetEncoder.encode(cbuf, bbuf, true);
                        if (bbuf.get(0) == 92) {
                            buf.append('\\');
                        }
                    }

                    buf.append(c);
                    break;
                default:
                    buf.append(c);
            }
        }

        buf.append('\'');
        return buf.toString();
    }

    private static boolean isEscapeNeededForString(String x, int stringLength) {
        for (int i = 0; i < stringLength; ++i) {
            char c = x.charAt(i);
            switch (c) {
                case '\u0000':
                case '\n':
                case '\r':
                case '\u001a':
                case '\'':
                case '\\':
                    return true;
                default:
            }
        }
        return false;
    }
}
