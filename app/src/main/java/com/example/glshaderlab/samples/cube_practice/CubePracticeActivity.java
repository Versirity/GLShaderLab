package com.example.glshaderlab.samples.cube_practice;

import android.app.Activity;
import android.opengl.GLSurfaceView;
import android.os.Bundle;

/**
 * 立方体练习 - Activity
 *
 * 学习目标：
 * 1. 设置 GLSurfaceView
 * 2. 配置 OpenGL ES 3.2 context
 * 3. 管理 Activity 生命周期
 */
public class CubePracticeActivity extends Activity {

    private GLSurfaceView glSurfaceView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // TODO 步骤1: 创建 GLSurfaceView 实例
        glSurfaceView = new GLSurfaceView(this);

        // TODO 步骤2: 设置 OpenGL ES 版本为 3.2
        // 提示: 使用 glSurfaceView.setEGLContextClientVersion(?)
        glSurfaceView.setEGLContextClientVersion(3);

        // TODO 步骤3: 创建并设置 Renderer
        // 提示: glSurfaceView.setRenderer(new CubePracticeRenderer(this));
        glSurfaceView.setRenderer(new CubePracticeRenderer(this));

        // TODO 步骤4: 设置渲染模式为连续渲染（用于动画）
        // 提示: glSurfaceView.setRenderMode(?)
        glSurfaceView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);

        setContentView(glSurfaceView);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // TODO 步骤5: 暂停渲染
        // 提示: glSurfaceView.onPause();
        if(glSurfaceView != null){
            glSurfaceView.onPause();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // TODO 步骤6: 恢复渲染
        // 提示: glSurfaceView.onResume();
        if(glSurfaceView != null){
            glSurfaceView.onResume();
        }
    }
}