package com.e3mall.common.pojo;

import java.io.Serializable;

public class E3Result implements Serializable {
	// 响应业务状态
	private Integer status;

	// 响应消息
	private String msg;

	// 响应中的数据
	private Object data;

	public static E3Result ok() {
		return new E3Result(200, "OK", null);
	}

	public static E3Result ok(Object data) {
		return new E3Result(200, "OK", data);
	}

	public static E3Result error(int status, String msg) {
		return new E3Result(status, msg, null);
	}

	public static E3Result build(int status, String msg, Object data) {
		return new E3Result(status, msg, data);
	}

	private E3Result(Integer status, String msg, Object data) {
		this.status = status;
		this.msg = msg;
		this.data = data;
	}

	public Integer getStatus() {
		return status;
	}

	public void setStatus(Integer status) {
		this.status = status;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public Object getData() {
		return data;
	}

	public void setData(Object data) {
		this.data = data;
	}
}