package com.ecommerce.vo;

import lombok.Data;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 物流信息VO
 */
@Data
public class LogisticsVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;

    private String company;

    private String trackingNo;

    private Integer status;

    private List<LogisticsTrace> traces;

    @Data
    public static class LogisticsTrace implements Serializable {
        private static final long serialVersionUID = 1L;

        private String context;

        private LocalDateTime time;

        private String location;
    }
}
