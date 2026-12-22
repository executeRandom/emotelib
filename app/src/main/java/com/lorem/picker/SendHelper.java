package com.lorem.picker;

import android.content.ClipData;
import android.content.ComponentName;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import java.io.InputStream;
import java.io.OutputStream;

public class SendHelper {

    private static final String TAG = "picker";
    private static final String ALBUM = "Pictures/表情发送";

    /** 先直接把库里的文件交给目标应用；系统不接受时再退回相册副本。 */
    public static boolean send(Context ctx, Sticker s, SendTarget target) {
        if (!target.isInstalled(ctx)) {
            Toast.makeText(ctx, "未安装" + target.label, Toast.LENGTH_SHORT).show();
            return false;
        }
        if (shareTo(ctx, s.uri, target)) {
            Log.i(TAG, "直接分享库内文件 ok → " + target.label);
            return true;
        }
        Log.w(TAG, "直接分享到 " + target.label + " 不成立，退回相册副本");
        return sendViaAlbum(ctx, s, target);
    }

    /** 旧路径：登记进系统媒体库（相册里的“表情发送”），再拿系统地址分享给目标应用。 */
    private static boolean sendViaAlbum(Context ctx, Sticker s, SendTarget target) {
        ContentResolver cr = ctx.getContentResolver();
        Uri out = null;
        try {
            ContentValues v = new ContentValues();
            v.put(MediaStore.Images.Media.DISPLAY_NAME, s.name);
            v.put(MediaStore.Images.Media.MIME_TYPE, "image/gif");
            v.put(MediaStore.Images.Media.RELATIVE_PATH, ALBUM);
            v.put(MediaStore.Images.Media.IS_PENDING, 1);
            out = cr.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, v);
            if (out == null) {
                throw new IllegalStateException("媒体库不给地址");
            }
            try (InputStream in = cr.openInputStream(s.uri);
                 OutputStream os = cr.openOutputStream(out)) {
                byte[] buf = new byte[64 * 1024];
                int n;
                while ((n = in.read(buf)) > 0) {
                    os.write(buf, 0, n);
                }
            }
            ContentValues done = new ContentValues();
            done.put(MediaStore.Images.Media.IS_PENDING, 0);
            cr.update(out, done, null, null);
            Log.i(TAG, "已存入相册 ok");
        } catch (Exception e) {
            Log.e(TAG, "存相册失败，退回自带 provider", e);
            if (out != null) {
                try {
                    cr.delete(out, null, null);
                } catch (Exception ignored) {
                }
            }
            return sendViaSelf(ctx, s, target);
        }
        return shareTo(ctx, out, target) || shareChooser(ctx, out);
    }

    private static boolean shareTo(Context a, Uri uri, SendTarget target) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("image/gif");
        i.putExtra(Intent.EXTRA_STREAM, uri);
        // ClipData 让读取授权随 URI 一起交给目标应用。
        i.setClipData(ClipData.newUri(a.getContentResolver(), "sticker", uri));
        // 不能带 NEW_TASK：目标已经在运行时，系统只会把它的任务调到前台，分享意图被丢掉。
        // CLEAR_TOP 则能让它把新的分享意图交给已经在跑的那个实例。
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        i.setComponent(new ComponentName(target.packageName, target.shareActivity));
        try {
            a.startActivity(i);
            return true;
        } catch (Exception e) {
            Log.w(TAG, "投 " + target.label + " 失败: " + e);
            return false;
        }
    }

    private static boolean shareChooser(Context a, Uri uri) {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("image/gif");
        i.putExtra(Intent.EXTRA_STREAM, uri);
        i.setClipData(ClipData.newUri(a.getContentResolver(), "sticker", uri));
        i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
        try {
            a.startActivity(Intent.createChooser(i, "发送到"));
            return true;
        } catch (Exception e) {
            Toast.makeText(a, "分享失败：" + e, Toast.LENGTH_LONG).show();
            return false;
        }
    }

    /** 兜底：走我们自己的 provider（有的应用可能不认，权当备用）。 */
    private static boolean sendViaSelf(Context a, Sticker s, SendTarget target) {
        ContentResolver cr = a.getContentResolver();
        java.io.File out;
        try {
            String safe = s.name.replaceAll("[^A-Za-z0-9._-]", "_");
            out = new java.io.File(ShareProvider.sendDir(a), safe);
            if (!out.exists()) {
                try (InputStream in = cr.openInputStream(s.uri);
                     OutputStream os = new java.io.FileOutputStream(out)) {
                    byte[] buf = new byte[64 * 1024];
                    int n;
                    while ((n = in.read(buf)) > 0) {
                        os.write(buf, 0, n);
                    }
                }
            }
        } catch (Exception e) {
            Toast.makeText(a, "读取失败：" + e, Toast.LENGTH_LONG).show();
            return false;
        }
        Uri uri = Uri.parse("content://" + ShareProvider.AUTHORITY + "/" + out.getName());
        return shareTo(a, uri, target) || shareChooser(a, uri);
    }

    /** 清掉一天前丢进相册的临时图。 */
    public static void cleanOld(Context a) {
        try {
            long cut = System.currentTimeMillis() / 1000 - 24 * 3600;
            int n = a.getContentResolver().delete(
                    MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                    MediaStore.Images.Media.RELATIVE_PATH + " LIKE ? AND "
                            + MediaStore.Images.Media.DATE_ADDED + " < ?",
                    new String[]{ALBUM + "%", String.valueOf(cut)});
            if (n > 0) {
                Log.i(TAG, "清掉了 " + n + " 张旧临时图");
            }
        } catch (Exception ignored) {
        }
    }
}
