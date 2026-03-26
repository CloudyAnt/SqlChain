package cn.itscloudy.sqlchain.exception;

/**
 * 初始化时错误
 */
public class SqlChainInitException extends RuntimeException {
    public SqlChainInitException(String message) {
        super(message);
    }

    public SqlChainInitException(String message, Throwable e) {
        super(message, e);
    }
}
