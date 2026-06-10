package com.njnu.Pojo;

public class Result<T> {

    // 状态码，比如 200 表示成功
    private Integer code;

    // 返回的消息，比如"操作成功"或具体的错误信息
    private String message;

    // 返回的具体数据，使用泛型T，可以接收任意类型
    private T data;

    /**
     * 无参构造方法（私有化，防止外部直接创建）
     */
    private Result() {}

    /**
     * 全参构造方法（私有化）
     */
    private Result(Integer code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    // ========== Getter 和 Setter 方法 ==========

    public Integer getCode() {
        return code;
    }

    public void setCode(Integer code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public T getData() {
        return data;
    }

    public void setData(T data) {
        this.data = data;
    }

    // ========== 静态工厂方法 ==========

    /**
     * 操作成功，返回数据
     * @param data 要返回的数据
     * @param <T> 数据类型
     * @return 成功的Result对象
     */
    public static <T> Result<T> success(T data) {
        return new Result<>(200, "操作成功", data);
    }

    /**
     * 操作成功，不返回数据
     * @param <T> 数据类型
     * @return 成功的Result对象
     */
    public static <T> Result<T> success() {
        return success(null);
    }

    /**
     * 操作失败，返回错误信息
     * @param message 错误提示信息
     * @param <T> 数据类型
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }

    /**
     * 操作失败，可自定义状态码和错误信息
     * @param code 自定义状态码
     * @param message 错误信息
     * @param <T> 数据类型
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(Integer code, String message) {
        return new Result<>(code, message, null);
    }

    /**
     * 操作失败，可自定义状态码、错误信息和数据
     * @param code 自定义状态码
     * @param message 错误信息
     * @param data 额外的错误数据
     * @param <T> 数据类型
     * @return 失败的Result对象
     */
    public static <T> Result<T> error(Integer code, String message, T data) {
        return new Result<>(code, message, data);
    }

    // ========== 重写 toString 方法，便于日志输出 ==========

    @Override
    public String toString() {
        return "Result{" +
                "code=" + code +
                ", message='" + message + '\'' +
                ", data=" + data +
                '}';
    }
}
