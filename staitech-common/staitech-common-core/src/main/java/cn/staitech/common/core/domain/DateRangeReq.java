package cn.staitech.common.core.domain;

import java.util.Date;

/**
 * @author mugw
 * @version 2.6.0
 * @description 时间范围查询参数
 * @since 2025/5/15 16:50:31
 *
 */
public class DateRangeReq {

    private Date beginTime;
    private Date endTime;

    public Date getBeginTime() {
        return beginTime;
    }

    public void setBeginTime(Date beginTime) {
        this.beginTime = beginTime;
    }

    public Date getEndTime() {
        return endTime;
    }

    public void setEndTime(Date endTime) {
        this.endTime = endTime;
    }
}
