package cn.staitech.system.api.domain.biz;

import cn.staitech.sft.logaudit.req.LogAuditBaseReq;

public class ChangeStatusIn extends LogAuditBaseReq {

    private Long userId;

    private String status;

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
