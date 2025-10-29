package com.example.glshaderlab.samples.bufferobject;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Buffer Object 示例活动
 * 展示 OpenGL ES 中各种 Buffer Object 的使用
 *
 * 本示例将学习：
 * 1. VAO (Vertex Array Object) - 顶点数组对象
 * 2. VBO (Vertex Buffer Object) - 顶点缓冲对象
 * 3. EBO/IBO (Element Buffer Object) - 索引缓冲对象
 * 4. FBO (Framebuffer Object) - 帧缓冲对象（离屏渲染）
 * 5. UBO (Uniform Buffer Object) - Uniform 缓冲对象
 *
 * 场景设计：
 * - 使用 VAO+VBO+EBO 绘制旋转的三角形
 * - 使用 FBO 进行离屏渲染
 * - 使用 UBO 存储变换矩阵
 * - 应用后处理效果（灰度、模糊等）
 */
public class BufferObjectActivity extends AppCompatActivity {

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

        // 设置 Buffer Object 渲染器
        glSurfaceView.setRenderer(new BufferObjectRenderer(this));

        // 持续渲染（因为有动画）
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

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
