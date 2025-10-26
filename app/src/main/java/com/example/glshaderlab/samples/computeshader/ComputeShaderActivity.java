package com.example.glshaderlab.samples.computeshader;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Compute Shader 示例活动
 * 展示如何使用 Compute Shader 进行并行计算
 * Compute Shader 是 OpenGL ES 3.1+ 的特性
 */
public class ComputeShaderActivity extends AppCompatActivity {

    private GLSurfaceView glSurfaceView;
    private boolean rendererSet = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 检查设备是否支持 OpenGL ES 3.2
        // Compute Shader 需要 OpenGL ES 3.1 或更高版本
        if (!supportsOpenGLES32()) {
            Toast.makeText(this,
                    "此设备不支持 OpenGL ES 3.2\nCompute Shader 需要 OpenGL ES 3.1+",
                    Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 2. 创建 GLSurfaceView
        glSurfaceView = new GLSurfaceView(this);

        // 3. 设置 OpenGL ES 版本为 3.2
        // Compute Shader 是 OpenGL ES 3.1 引入的特性
        glSurfaceView.setEGLContextClientVersion(3);

        // 4. 设置渲染器
        glSurfaceView.setRenderer(new ComputeShaderRenderer(this));

        // 5. 设置渲染模式为持续渲染（用于动画效果）
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        rendererSet = true;

        // 6. 设置内容视图
        setContentView(glSurfaceView);
    }

    /**
     * 检查设备是否支持 OpenGL ES 3.2
     *
     * @return 如果支持返回 true，否则返回 false
     */
    private boolean supportsOpenGLES32() {
        ActivityManager activityManager =
                (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);
        ConfigurationInfo configurationInfo = activityManager.getDeviceConfigurationInfo();

        // 0x00030002 表示 OpenGL ES 3.2
        // Compute Shader 功能简介：
        // - OpenGL ES 3.1+: 支持 Compute Shader
        // - Android 7.0+ (API 24+): 系统支持 OpenGL ES 3.2
        //
        // Compute Shader 可用于：
        // - 图像处理（滤镜、模糊、边缘检测等）
        // - 粒子系统模拟
        // - 物理模拟
        // - 数据并行计算
        // - GPU 通用计算 (GPGPU)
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
