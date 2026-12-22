package com.lorem.picker;

import android.app.AlertDialog;
import android.content.Context;
import android.view.WindowManager;

/**
 * 表情可以选择发到 QQ 或微信。
 *
 * 主界面直接用 Activity 弹框；悬浮面板跑在 Service 里，需要把弹窗窗口设成
 * TYPE_APPLICATION_OVERLAY，并且给 Service 的 Context 指定弹窗主题。
 */
public final class SendTargetDialog {

    public interface OnPick {
        void onPick(SendTarget target);
    }

    private SendTargetDialog() {
    }

    public static void show(Context ctx, boolean fromOverlay, OnPick onPick) {
        final SendTarget[] targets = SendTarget.manualChoices();
        CharSequence[] labels = new CharSequence[targets.length];
        for (int i = 0; i < targets.length; i++) {
            labels[i] = targets[i].label;
        }
        AlertDialog.Builder b = fromOverlay
                ? new AlertDialog.Builder(ctx, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                : new AlertDialog.Builder(ctx);
        final AlertDialog dialog = b
                .setTitle("发送到")
                .setItems(labels, (d, which) -> onPick.onPick(targets[which]))
                .setNegativeButton("取消", null)
                .create();
        if (fromOverlay && dialog.getWindow() != null) {
            dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY);
        }
        dialog.show();
    }
}
