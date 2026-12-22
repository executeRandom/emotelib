package com.lorem.picker;

import android.content.Context;
import android.content.pm.PackageInfo;

/** 可以将表情当作表情消息发出去的聊天应用。 */
public enum SendTarget {
    QQ("QQ", "com.tencent.mobileqq", "com.tencent.mobileqq.activity.JumpActivity"),
    TIM("TIM", "com.tencent.tim", "com.tencent.mobileqq.activity.JumpActivity"),
    WECHAT("微信", "com.tencent.mm", "com.tencent.mm.ui.tools.ShareImgUI");

    public final String label;
    public final String packageName;
    /** 接收 ACTION_SEND 后打开选择联系人的页面。 */
    public final String shareActivity;

    SendTarget(String label, String packageName, String shareActivity) {
        this.label = label;
        this.packageName = packageName;
        this.shareActivity = shareActivity;
    }

    /** 是否已安装对应的聊天应用。 */
    public boolean isInstalled(Context ctx) {
        try {
            PackageInfo info = ctx.getPackageManager().getPackageInfo(packageName, 0);
            return info != null;
        } catch (Exception e) {
            return false;
        }
    }

    /** 手动选择框的固定顺序：沿用原来的 QQ、微信，TIM 排在最后。 */
    public static SendTarget[] manualChoices() {
        return new SendTarget[]{QQ, WECHAT, TIM};
    }

    /**
     * 按前台包名找唯一确定的发送目标。
     * QQ 与 TIM 的分享 Activity 同名但属于不同包，必须交给各自的包，不能把 TIM 当成 QQ 拉起。
     * 其他 QQ 系（如 qqlite）没有确认过入口，返回 null 让调用方回退到手动选择。
     */
    public static SendTarget fromForegroundPackage(String pkg) {
        if (pkg == null) {
            return null;
        }
        if (pkg.equals(QQ.packageName)) {
            return QQ;
        }
        if (pkg.equals(TIM.packageName)) {
            return TIM;
        }
        if (pkg.equals(WECHAT.packageName)) {
            return WECHAT;
        }
        return null;
    }
}
