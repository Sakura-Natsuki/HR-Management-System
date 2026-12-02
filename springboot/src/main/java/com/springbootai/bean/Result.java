package com.springbootai.bean;

public enum Result {
    SUCCESS(200,"成功"),
    ERROR(5001,"系统异常");
    public int code;
    public String msg;
    private Result(int code,String msg){
        this.code = code;
        this.msg = msg;
    }

    public static<T> JsonResponse<T> success(){
        return new JsonResponse<>(Result.SUCCESS.code, Result.SUCCESS.msg, null);
    }
    public static<T> JsonResponse<T> success(T data){
        return new JsonResponse<>(Result.SUCCESS.code, Result.SUCCESS.msg, data);
    }

    public static<T> JsonResponse<T> error(T data){
        return new JsonResponse<>(Result.ERROR.code,  Result.ERROR.msg, data);
    }
}
