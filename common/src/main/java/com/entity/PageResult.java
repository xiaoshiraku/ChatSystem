package com.entity;

import lombok.Data;

import java.util.List;

@Data
public class PageResult {
    private Integer pageNum;
    private Integer pageSize;
    private Integer totalPage;
    private Integer total;
}
