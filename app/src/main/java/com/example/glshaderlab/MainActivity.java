package com.example.glshaderlab;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.glshaderlab.adapters.SampleAdapter;
import com.example.glshaderlab.models.SampleItem;
import com.example.glshaderlab.samples.bufferobject.BufferObjectActivity;
import com.example.glshaderlab.samples.computeshader.ComputeShaderActivity;
import com.example.glshaderlab.samples.cube.CubeActivity;
import com.example.glshaderlab.samples.cube_practice.CubePracticeActivity;
import com.example.glshaderlab.samples.texture.TextureActivity;
import com.example.glshaderlab.samples.triangle.TriangleActivity;

import java.util.ArrayList;
import java.util.List;

/**
 * 主活动
 * 显示所有 OpenGL 学习示例的列表
 */
public class MainActivity extends AppCompatActivity {

    // RecyclerView 用于显示列表
    private RecyclerView recyclerView;

    // 示例列表
    private List<SampleItem> samples;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // 初始化 RecyclerView
        recyclerView = findViewById(R.id.recycler_view);

        // 设置布局管理器为线性布局（垂直列表）
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 初始化示例列表
        initSamples();

        // 创建适配器并设置给 RecyclerView
        SampleAdapter adapter = new SampleAdapter(this, samples);
        recyclerView.setAdapter(adapter);
    }

    /**
     * 初始化示例列表
     * 在这里添加新的 OpenGL 学习示例
     */
    private void initSamples() {
        samples = new ArrayList<>();

        // 添加三角形示例
        samples.add(new SampleItem(
                "彩色三角形",
                "学习 OpenGL ES 的基础：绘制一个带有渐变色的三角形",
                TriangleActivity.class
        ));

        // 添加 3D 立方体示例
        samples.add(new SampleItem(
                "3D 旋转立方体",
                "学习 MVP (Model-View-Projection) 矩阵，理解 3D 渲染的核心概念",
                CubeActivity.class
        ));

        // 添加 3D 立方体练习版
        samples.add(new SampleItem(
                "3D 立方体（练习版）",
                "动手实践：自己实现 3D 立方体渲染，深入理解 OpenGL 核心概念",
                CubePracticeActivity.class
        ));

        // 添加纹理映射示例
        samples.add(new SampleItem(
                "纹理映射",
                "学习如何加载和使用纹理，理解纹理坐标、过滤和采样的概念",
                TextureActivity.class
        ));

        // 添加 Buffer Object 示例
        samples.add(new SampleItem(
                "Buffer Object (VAO/VBO/FBO/UBO)",
                "学习 VAO、VBO、EBO、FBO、UBO 等现代 OpenGL 核心概念",
                BufferObjectActivity.class
        ));

        // 添加 Compute Shader 示例
        samples.add(new SampleItem(
                "Compute Shader 动画",
                "使用 Compute Shader 生成动态渐变图案（需要 OpenGL ES 3.1+）",
                ComputeShaderActivity.class
        ));

        // 后续可以在这里添加更多示例
        // samples.add(new SampleItem(
        //     "正方形",
        //     "学习绘制四边形和使用索引缓冲",
        //     SquareActivity.class
        // ));
    }
}
