package com.example.glshaderlab.samples.texture;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 纹理映射示例活动
 * 展示如何在 OpenGL ES 中使用纹理（Texture Mapping）
 *
 * 什么是纹理映射？
 * - 将 2D 图片"贴"在 3D 几何体表面的技术
 * - 就像给物体"贴皮肤"
 * - 让简单的几何体拥有丰富的视觉细节
 *
 * 本示例将学习：
 * 1. 如何加载图片作为纹理
 * 2. 纹理坐标的概念和使用
 * 3. 纹理过滤（Texture Filtering）
 * 4. 纹理包裹模式（Texture Wrapping）
 * 5. Mipmap 的作用和生成
 */
public class TextureActivity extends AppCompatActivity {

    private GLSurfaceView glSurfaceView;
    private boolean rendererSet = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 检查 OpenGL ES 3.2 支持
        if (!supportsOpenGLES32()) {
            Toast.makeText(this, "此设备不支持 OpenGL ES 3.2", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 创建并配置 GLSurfaceView
        glSurfaceView = new GLSurfaceView(this);
        glSurfaceView.setEGLContextClientVersion(3);

        // 设置纹理渲染器
        glSurfaceView.setRenderer(new TextureRenderer(this));

        // 使用 WHEN_DIRTY 模式，因为纹理是静态的，不需要持续渲染
        // 这样可以节省电量
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_WHEN_DIRTY);

        rendererSet = true;
        setContentView(glSurfaceView);
    }

    private boolean supportsOpenGLES32() {
        ActivityManager activityManager =
                (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo configurationInfo = activityManager.getDeviceConfigurationInfo();
        return configurationInfo.reqGlEsVersion >= 0x00030002;
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (rendererSet) {
            glSurfaceView.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (rendererSet) {
            glSurfaceView.onResume();
        }
    }
}
