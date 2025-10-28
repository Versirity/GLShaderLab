package com.example.glshaderlab.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES32;
import android.opengl.GLUtils;
import android.util.Log;

import java.io.IOException;
import java.io.InputStream;

/**
 * 纹理帮助类
 * 用于加载和创建 OpenGL 纹理
 *
 * 纹理（Texture）是什么？
 * - 纹理是贴在 3D 物体表面的图片
 * - 就像给物体"贴皮肤"一样
 * - 可以让简单的几何体看起来有丰富的细节
 *
 * 纹理坐标（Texture Coordinates）：
 * - 用 (u, v) 或 (s, t) 表示
 * - 范围通常是 0.0 到 1.0
 * - (0, 0) 通常是左下角，(1, 1) 是右上角
 * - OpenGL 会根据纹理坐标从纹理中取色
 */
public class TextureHelper {
    private static final String TAG = "TextureHelper";

    /**
     * 从 assets 目录加载纹理
     *
     * 完整流程：
     * 1. 读取图片文件到 Bitmap
     * 2. 生成 OpenGL 纹理对象
     * 3. 绑定纹理
     * 4. 设置纹理参数（过滤、包裹模式）
     * 5. 将 Bitmap 数据上传到 GPU
     * 6. 生成 mipmap（可选）
     * 7. 释放 Bitmap 内存
     *
     * @param context 上下文，用于访问 assets
     * @param fileName 图片文件名（相对于 assets 目录）
     * @return 纹理 ID（句柄），如果失败返回 0
     */
    public static int loadTextureFromAssets(Context context, String fileName) {
        // ========== 步骤 1: 读取图片文件 ==========
        InputStream inputStream = null;
        Bitmap bitmap = null;

        try {
            // 从 assets 打开文件流
            inputStream = context.getAssets().open(fileName);

            // 使用 BitmapFactory 解码图片
            // BitmapFactory 可以解码 JPEG, PNG, GIF, WebP 等格式
            bitmap = BitmapFactory.decodeStream(inputStream);

            if (bitmap == null) {
                Log.e(TAG, "无法解码图片: " + fileName);
                return 0;
            }

            Log.d(TAG, "成功加载图片: " + fileName +
                    ", 尺寸: " + bitmap.getWidth() + "x" + bitmap.getHeight());

        } catch (IOException e) {
            Log.e(TAG, "读取图片文件失败: " + fileName, e);
            return 0;
        } finally {
            // 关闭输入流
            if (inputStream != null) {
                try {
                    inputStream.close();
                } catch (IOException e) {
                    Log.e(TAG, "关闭文件流失败", e);
                }
            }
        }

        // ========== 步骤 2: 生成纹理对象 ==========
        final int[] textureIds = new int[1];

        // glGenTextures: 生成纹理对象
        // 参数: 要生成的纹理数量、存储纹理 ID 的数组、偏移量
        GLES32.glGenTextures(1, textureIds, 0);

        if (textureIds[0] == 0) {
            Log.e(TAG, "生成纹理失败");
            bitmap.recycle();  // 释放 Bitmap 内存
            return 0;
        }

        // ========== 步骤 3: 绑定纹理 ==========
        // 纹理绑定后，后续的纹理操作都会作用在这个纹理上
        // GL_TEXTURE_2D 表示这是一个 2D 纹理（最常用的类型）
        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, textureIds[0]);

        // ========== 步骤 4: 设置纹理参数 ==========

        // 4.1 设置纹理过滤模式（Texture Filtering）
        // 当纹理被放大或缩小时，如何采样纹理像素

        // GL_TEXTURE_MIN_FILTER: 纹理缩小时的过滤模式
        // GL_LINEAR_MIPMAP_LINEAR: 三线性过滤（最高质量）
        // - 在两个 mipmap 层级之间进行线性插值
        // - 每个层级内也进行线性插值
        // - 效果最平滑，但计算量较大
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_MIN_FILTER,
                GLES32.GL_LINEAR_MIPMAP_LINEAR);

        // GL_TEXTURE_MAG_FILTER: 纹理放大时的过滤模式
        // GL_LINEAR: 线性过滤（双线性插值）
        // - 在相邻的纹理像素（texel）之间进行线性插值
        // - 比 GL_NEAREST（最近邻）更平滑
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_MAG_FILTER,
                GLES32.GL_LINEAR);

        // 4.2 设置纹理包裹模式（Texture Wrapping）
        // 当纹理坐标超出 [0, 1] 范围时，如何处理

        // GL_TEXTURE_WRAP_S: S 坐标（对应 U）的包裹模式
        // GL_CLAMP_TO_EDGE: 边缘夹取
        // - 超出范围的坐标会使用边缘的颜色
        // - 适合不需要重复的纹理
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_WRAP_S,
                GLES32.GL_CLAMP_TO_EDGE);

        // GL_TEXTURE_WRAP_T: T 坐标（对应 V）的包裹模式
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_WRAP_T,
                GLES32.GL_CLAMP_TO_EDGE);

        // 其他可用的包裹模式：
        // - GL_REPEAT: 重复纹理（平铺效果）
        // - GL_MIRRORED_REPEAT: 镜像重复
        // - GL_CLAMP_TO_EDGE: 边缘夹取（我们使用的）

        // ========== 步骤 5: 上传纹理数据到 GPU ==========
        // GLUtils.texImage2D 是 Android 提供的便捷方法
        // 它会自动处理 Bitmap 到 OpenGL 纹理格式的转换
        //
        // 参数说明：
        // - GL_TEXTURE_2D: 纹理目标
        // - 0: mipmap 层级（0 是基础层级）
        // - bitmap: 源图片
        // - 0: 边框（必须为 0）
        GLUtils.texImage2D(GLES32.GL_TEXTURE_2D, 0, bitmap, 0);

        // ========== 步骤 6: 生成 Mipmap ==========
        // Mipmap 是什么？
        // - 预先生成的一系列不同分辨率的纹理
        // - 每一级是上一级尺寸的一半
        // - 例如: 512x512 -> 256x256 -> 128x128 -> ... -> 1x1
        //
        // 为什么需要 Mipmap？
        // - 提高渲染性能（远处物体用低分辨率纹理）
        // - 减少摩尔纹（Moiré Pattern）和闪烁
        // - 提高纹理缓存命中率
        GLES32.glGenerateMipmap(GLES32.GL_TEXTURE_2D);

        // ========== 步骤 7: 释放资源 ==========
        // Bitmap 数据已经上传到 GPU，不再需要占用 CPU 内存
        bitmap.recycle();

        // 解绑纹理（可选，但是好习惯）
        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, 0);

        Log.d(TAG, "纹理创建成功，ID: " + textureIds[0]);

        return textureIds[0];
    }

    /**
     * 删除纹理
     * 释放 GPU 显存
     *
     * @param textureId 要删除的纹理 ID
     */
    public static void deleteTexture(int textureId) {
        if (textureId != 0) {
            final int[] textureIds = {textureId};
            GLES32.glDeleteTextures(1, textureIds, 0);
            Log.d(TAG, "纹理已删除，ID: " + textureId);
        }
    }

    /**
     * 创建空纹理
     * 用于渲染目标（Render Target）或 Compute Shader 输出
     *
     * @param width 纹理宽度
     * @param height 纹理高度
     * @param internalFormat 内部格式（如 GL_RGBA8）
     * @param format 数据格式（如 GL_RGBA）
     * @param type 数据类型（如 GL_UNSIGNED_BYTE）
     * @return 纹理 ID，如果失败返回 0
     */
    public static int createEmptyTexture(int width, int height,
                                        int internalFormat, int format, int type) {
        final int[] textureIds = new int[1];
        GLES32.glGenTextures(1, textureIds, 0);

        if (textureIds[0] == 0) {
            Log.e(TAG, "生成空纹理失败");
            return 0;
        }

        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, textureIds[0]);

        // 设置纹理参数
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_MIN_FILTER, GLES32.GL_LINEAR);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_MAG_FILTER, GLES32.GL_LINEAR);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_WRAP_S, GLES32.GL_CLAMP_TO_EDGE);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D,
                GLES32.GL_TEXTURE_WRAP_T, GLES32.GL_CLAMP_TO_EDGE);

        // 分配纹理存储空间（但不上传任何数据）
        GLES32.glTexImage2D(GLES32.GL_TEXTURE_2D, 0, internalFormat,
                width, height, 0, format, type, null);

        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, 0);

        Log.d(TAG, "空纹理创建成功，ID: " + textureIds[0] +
                ", 尺寸: " + width + "x" + height);

        return textureIds[0];
    }
}
