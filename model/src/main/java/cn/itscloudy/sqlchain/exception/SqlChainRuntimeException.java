package cn.itscloudy.sqlchain.exception;

/**
 * 运行时错误
 */
public class SqlChainRuntimeException extends RuntimeException {

    public SqlChainRuntimeException(String message) {
        super(message);
    }

    public SqlChainRuntimeException(String message, Throwable e) {
        super(message, e);
    }
}
