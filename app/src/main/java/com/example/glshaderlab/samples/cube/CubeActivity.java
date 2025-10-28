package com.example.glshaderlab.samples.cube;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 3D 立方体绘制活动
 * 展示如何使用 MVP (Model-View-Projection) 矩阵进行 3D 渲染
 *
 * MVP 矩阵解释：
 * - Model 矩阵：物体的本地变换（旋转、平移、缩放）
 * - View 矩阵：相机的位置和朝向
 * - Projection 矩阵：投影方式（透视或正交）
 */
public class CubeActivity extends AppCompatActivity {

    // GLSurfaceView 是 Android 提供的用于 OpenGL 渲染的视图
    private GLSurfaceView glSurfaceView;

    // 标记 GLSurfaceView 是否已设置
    private boolean rendererSet = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1. 检查设备是否支持 OpenGL ES 3.2
        if (!supportsOpenGLES32()) {
            Toast.makeText(this, "此设备不支持 OpenGL ES 3.2", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        // 2. 创建 GLSurfaceView
        glSurfaceView = new GLSurfaceView(this);

        // 3. 设置 OpenGL ES 版本为 3.2
        glSurfaceView.setEGLContextClientVersion(3);

        // 4. 设置渲染器
        // CubeRenderer 负责实际的 3D 立方体绘制工作
        glSurfaceView.setRenderer(new CubeRenderer(this));

        // 5. 设置渲染模式为持续渲染
        // 因为立方体会持续旋转，所以需要每帧都渲染
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        rendererSet = true;

        // 6. 将 GLSurfaceView 设置为内容视图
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
