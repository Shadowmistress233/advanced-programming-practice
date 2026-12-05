package com.csu.campusloop.config;

/**
 * 流转单状态机（模块 03）：状态码、中文名与合法迁移表。
 *
 * <p>对齐《03-05 需求详细设计_V1.0》四（三）4 的双模式状态机，禁止业务代码散落 {@code if (status == 1)}：
 * <pre>
 *   0 待确认  -> 1 已确认 / 4 已取消
 *   1 已确认  -> 2 待面交 / 4 已取消
 *   2 待面交  -> 3 已完成 / 4 已取消 / 5 已违约
 *   3/4/5 为终态，不可再迁移
 * </pre>
 * 状态码与 {@code exchange_order.order_status} 的 tinyint 取值一一对应。
 */
public enum ExchangeOrderStatusEnum {

    /** 0 待确认：发起方已锁单，等待物品所有者接单。 */
    PENDING(0, "待确认"),
    /** 1 已确认：物品所有者已接单，等待双方预约面交。 */
    CONFIRMED(1, "已确认"),
    /** 2 待面交：已预约时间与自提点，等待发起方扫码核销。 */
    APPOINTED(2, "待面交"),
    /** 3 已完成：发起方核销完成（终态）。 */
    FINISHED(3, "已完成"),
    /** 4 已取消：主动取消或未预约前超时关闭，物品已解锁（终态）。 */
    CANCELLED(4, "已取消"),
    /** 5 已违约：预约后超时未核销，物品已解锁（终态）。 */
    BREACHED(5, "已违约");

    private final int code;
    private final String label;

    ExchangeOrderStatusEnum(int code, String label) {
        this.code = code;
        this.label = label;
    }

    public int getCode() {
        return code;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 按状态码查枚举，非法码返回 {@code null}（由调用方转成 2102）。
     */
    public static ExchangeOrderStatusEnum of(Integer code) {
        if (code == null) {
            return null;
        }
        for (ExchangeOrderStatusEnum status : values()) {
            if (status.code == code) {
                return status;
            }
        }
        return null;
    }

    /**
     * 状态码对应的中文名，非法码返回“未知状态”，供列表与详情出参展示。
     */
    public static String labelOf(Integer code) {
        ExchangeOrderStatusEnum status = of(code);
        return status != null ? status.label : "未知状态";
    }

    /**
     * 是否终态（3 已完成 / 4 已取消 / 5 已违约），终态不允许任何写操作。
     */
    public static boolean isTerminal(Integer code) {
        return code != null && (code == 3 || code == 4 || code == 5);
    }

    /**
     * 合法迁移判定：越级流转一律返回 {@code false}，由 Service 转 2102。
     */
    public static boolean canTransit(Integer from, Integer to) {
        if (from == null || to == null) {
            return false;
        }
        switch (from) {
            case 0:
                return to == 1 || to == 4;
            case 1:
                return to == 2 || to == 4;
            case 2:
                return to == 3 || to == 4 || to == 5;
            default:
                return false;
        }
    }
}