package com.example.firedetect.result;



public class Result<T> {
    public int code;
    public String message;
    public T data;

    public static <T>Result success()
    {
        Result r=new Result(200,"suc",null);

        return r;
    }
    public static <T>Result success(T data)
    {
        Result r=new Result(200,"suc",data);
        return r;
    }

    public static <T>Result fail()
    {
        Result r=new Result(0,"fail",null);
        return r;
    }
    public static <T>Result fail(String message)
    {
        Result r=new Result(0,"fail",message);
        return r;
    }
    private Result(int code, String message, T data)
    {
        this.code=code;
        this.message=message;
        this.data=data;
    }

    public static Result error(int i, String internalServerError) {
        return new Result(i,internalServerError,null);
    }

    public static Result error(String s) {
        return new Result(0,s,null);
    }
}

