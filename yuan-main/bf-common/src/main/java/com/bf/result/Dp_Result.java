package com.bf.result;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Dp_Result {
    private Boolean success;
    private String errorMsg;
    private Object data;
    private Long total;

    public static Dp_Result ok(){
        return new Dp_Result(true, null, null, null);
    }
    public static Dp_Result ok(Object data){
        return new Dp_Result(true, null, data, null);
    }
    public static Dp_Result ok(List<?> data, Long total){
        return new Dp_Result(true, null, data, total);
    }
    public static Dp_Result fail(String errorMsg){
        return new Dp_Result(false, errorMsg, null, null);
    }
}
