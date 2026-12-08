package com.medicore.dto.response;
import java.time.LocalDateTime;
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private LocalDateTime timestamp = LocalDateTime.now();
    public ApiResponse(){}
    public static <T> ApiResponse<T> success(T data,String message){
        ApiResponse<T> r=new ApiResponse<>();r.success=true;r.message=message;r.data=data;return r;}
    public static <T> ApiResponse<T> success(T data){return success(data,"Success");}
    public static <T> ApiResponse<T> error(String message){
        ApiResponse<T> r=new ApiResponse<>();r.success=false;r.message=message;return r;}
    public boolean isSuccess(){return success;} public void setSuccess(boolean v){this.success=v;}
    public String getMessage(){return message;} public void setMessage(String v){this.message=v;}
    public T getData(){return data;} public void setData(T v){this.data=v;}
    public LocalDateTime getTimestamp(){return timestamp;}
}
