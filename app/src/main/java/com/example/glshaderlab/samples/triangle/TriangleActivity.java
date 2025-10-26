package com.example.glshaderlab.samples.triangle;

import android.app.ActivityManager;
import android.content.Context;
import android.content.pm.ConfigurationInfo;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

/**
 * 三角形绘制活动
 * 展示如何使用 OpenGL ES 绘制一个简单的彩色三角形
 */
public class TriangleActivity extends AppCompatActivity {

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
        // 注意：即使要求 3.2，也只需设置主版本号为 3
        // OpenGL ES 3.x 都向后兼容 3.0
        glSurfaceView.setEGLContextClientVersion(3);

        // 4. 设置渲染器
        // TriangleRenderer 负责实际的绘制工作
        // 传递 Context 以便渲染器可以加载 assets 中的着色器文件
        glSurfaceView.setRenderer(new TriangleRenderer(this));

        // 5. 设置渲染模式
        // RENDERMODE_CONTINUOUSLY: 持续渲染（默认）
        // RENDERMODE_WHEN_DIRTY: 只在需要时渲染（需要手动调用 requestRender()）
        /**
         *   WHEN_DIRTY 模式下：
         *   - ✅ 初始化时会自动渲染一次（onCreate 时）
         *   - ✅ 窗口变化时会自动渲染
         *   - ✅ requestRender() 会触发渲染
         *   - ✅ queueEvent() 执行后会触发渲染
         *   - ❌ 不会持续每帧渲染
         */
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
        // 获取 ActivityManager 来查询系统信息
        ActivityManager activityManager =
                (ActivityManager) getSystemService(Context.ACTIVITY_SERVICE);

        // 获取设备配置信息
        ConfigurationInfo configurationInfo = activityManager.getDeviceConfigurationInfo();

        // 检查 OpenGL ES 版本
        // reqGlEsVersion 的高 16 位是主版本号，低 16 位是次版本号
        // 0x00030002 表示 OpenGL ES 3.2 (3 << 16 | 2)
        //
        // 版本对照：
        // 0x00020000 = OpenGL ES 2.0
        // 0x00030000 = OpenGL ES 3.0
        // 0x00030001 = OpenGL ES 3.1
        // 0x00030002 = OpenGL ES 3.2
        //
        // Android 支持情况：
        // - Android 4.3+ (API 18+): OpenGL ES 3.0
        // - Android 5.0+ (API 21+): OpenGL ES 3.1
        // - Android 7.0+ (API 24+): OpenGL ES 3.2
        return configurationInfo.reqGlEsVersion >= 0x00030002;
    }

    /**
     * Activity 暂停时调用
     * 需要通知 GLSurfaceView 暂停渲染
     */
    @Override
    protected void onPause() {
        super.onPause();
        if (rendererSet) {
            // 暂停 GLSurfaceView 的渲染线程
            // 这很重要，可以节省电池并避免在后台进行不必要的渲染
            glSurfaceView.onPause();
        }
    }

    /**
     * Activity 恢复时调用
     * 需要通知 GLSurfaceView 恢复渲染
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (rendererSet) {
            // 恢复 GLSurfaceView 的渲染线程
            glSurfaceView.onResume();
        }
    }
}