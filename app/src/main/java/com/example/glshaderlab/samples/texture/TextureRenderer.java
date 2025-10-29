package com.example.glshaderlab.samples.texture;

import android.content.Context;
import android.opengl.GLES32;
import android.opengl.GLSurfaceView;

import com.example.glshaderlab.utils.ShaderHelper;
import com.example.glshaderlab.utils.TextureHelper;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * 纹理渲染器 (OpenGL ES 3.2)
 * 展示如何在矩形上应用纹理
 *
 * 纹理映射的核心概念：
 *
 * 1. 纹理坐标（Texture Coordinates）
 *    - 用 (u, v) 或 (s, t) 表示
 *    - 范围: 0.0 到 1.0
 *    - (0, 0) = 左下角, (1, 1) = 右上角
 *    - 每个顶点都有对应的纹理坐标
 *
 * 2. 纹理采样（Texture Sampling）
 *    - 根据纹理坐标从纹理中读取颜色
 *    - 使用 GLSL 的 texture() 函数
 *    - GPU 会自动在顶点之间插值纹理坐标
 *
 * 3. 纹理过滤（Texture Filtering）
 *    - 当纹理被放大或缩小时如何采样
 *    - GL_NEAREST: 最近邻（像素风格）
 *    - GL_LINEAR: 线性插值（平滑）
 *
 * 4. Mipmap
 *    - 预生成的不同分辨率版本
 *    - 提高性能和视觉质量
 */
public class TextureRenderer implements GLSurfaceView.Renderer {

    private final Context context;

    // ========== 矩形顶点数据 ==========
    // 我们将绘制一个矩形（由两个三角形组成）来展示纹理
    // 矩形的 4 个顶点坐标
    private final float[] quadVertices = {
            // X      Y     Z
            -0.8f,  0.8f, 0.0f,  // 0: 左上
             0.8f,  0.8f, 0.0f,  // 1: 右上
            -0.8f, -0.8f, 0.0f,  // 2: 左下
             0.8f, -0.8f, 0.0f   // 3: 右下
    };

    // ========== 纹理坐标 ==========
    // 纹理坐标定义了如何将纹理映射到几何体上
    //
    // 纹理坐标系统：
    //   (0,1)----------(1,1)  ← 纹理顶部
    //     |              |
    //     |   纹理图片   |
    //     |              |
    //   (0,0)----------(1,0)  ← 纹理底部
    //
    // 注意：OpenGL 的纹理坐标原点在左下角
    //       但图片文件的原点通常在左上角
    //       Android 的 GLUtils.texImage2D 会自动处理这个转换
    private final float[] texCoords = {
            // U     V
            0.0f, 1.0f,  // 0: 左上 - 对应纹理的左上角
            1.0f, 1.0f,  // 1: 右上 - 对应纹理的右上角
            0.0f, 0.0f,  // 2: 左下 - 对应纹理的左下角
            1.0f, 0.0f   // 3: 右下 - 对应纹理的右下角
    };

    // ========== 索引数组 ==========
    // 定义两个三角形来组成矩形
    // 顶点顺序：逆时针（CCW）为正面
    private final short[] indices = {
            0, 2, 1,  // 第一个三角形：左上、左下、右上
            1, 2, 3   // 第二个三角形：右上、左下、右下
    };

    // OpenGL 缓冲区
    private FloatBuffer vertexBuffer;
    private FloatBuffer texCoordBuffer;
    private ShortBuffer indexBuffer;

    // OpenGL 对象句柄
    private int program;              // 着色器程序
    private int textureId;            // 纹理 ID
    private int textureUniformLocation;  // 纹理 uniform 位置

    // 属性位置
    private static final int POSITION_ATTRIBUTE_LOCATION = 0;
    private static final int TEXCOORD_ATTRIBUTE_LOCATION = 1;

    // 常量
    private static final int COORDS_PER_VERTEX = 3;
    private static final int COORDS_PER_TEXCOORD = 2;

    /**
     * 构造函数
     */
    public TextureRenderer(Context context) {
        this.context = context;

        // 初始化顶点缓冲区
        vertexBuffer = ByteBuffer.allocateDirect(quadVertices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        vertexBuffer.put(quadVertices);
        vertexBuffer.position(0);

        // 初始化纹理坐标缓冲区
        texCoordBuffer = ByteBuffer.allocateDirect(texCoords.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        texCoordBuffer.put(texCoords);
        texCoordBuffer.position(0);

        // 初始化索引缓冲区
        indexBuffer = ByteBuffer.allocateDirect(indices.length * 2)
                .order(ByteOrder.nativeOrder())
                .asShortBuffer();
        indexBuffer.put(indices);
        indexBuffer.position(0);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // 设置清屏颜色
        GLES32.glClearColor(0.1f, 0.1f, 0.1f, 1.0f);

        // ========== 加载着色器程序 ==========
        program = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/texture/vertex.glsl",
                "shaders/texture/fragment.glsl"
        );

        // ========== 加载纹理 ==========
        // 从 assets 目录加载图片作为纹理
        // TextureHelper 会完成以下工作：
        // 1. 读取图片文件
        // 2. 创建 OpenGL 纹理对象
        // 3. 设置纹理参数（过滤、包裹模式）
        // 4. 上传图片数据到 GPU
        // 5. 生成 Mipmap
        textureId = TextureHelper.loadTextureFromAssets(context, "p0519_m.jpg");

        if (textureId == 0) {
            throw new RuntimeException("加载纹理失败！");
        }

        // ========== 获取 Uniform 位置 ==========
        // uniform 变量用于从 CPU 向 GPU 传递数据
        // u_Texture 是片段着色器中的纹理采样器
        textureUniformLocation = GLES32.glGetUniformLocation(program, "u_Texture");
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // 设置视口
        GLES32.glViewport(0, 0, width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // 1. 清空屏幕
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT);

        // 2. 使用着色器程序
        GLES32.glUseProgram(program);

        // ========== 3. 绑定纹理 ==========
        // 激活纹理单元 0
        // OpenGL 支持多个纹理单元（通常至少 8 个或更多）
        // 这允许在一次绘制中使用多个纹理
        // GL_TEXTURE0 是第一个纹理单元
        GLES32.glActiveTexture(GLES32.GL_TEXTURE0);

        // 绑定我们的纹理到当前激活的纹理单元
        // 之后对 GL_TEXTURE_2D 的操作都会作用在这个纹理上
        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, textureId);

        // 告诉着色器的 u_Texture 采样器使用纹理单元 0
        // glUniform1i: 传递一个整数值给 uniform 变量
        // 参数: uniform 位置、纹理单元编号（0 对应 GL_TEXTURE0）
        GLES32.glUniform1i(textureUniformLocation, 0);

        // ========== 4. 设置顶点属性 ==========

        // 4.1 启用顶点位置属性
        GLES32.glEnableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);

        // 4.2 指定顶点位置数据
        GLES32.glVertexAttribPointer(
                POSITION_ATTRIBUTE_LOCATION,  // 属性位置
                COORDS_PER_VERTEX,            // 每个顶点的坐标数量（3 = X,Y,Z）
                GLES32.GL_FLOAT,              // 数据类型
                false,                        // 不需要归一化
                0,                            // 步长（0 = 紧密排列）
                vertexBuffer                  // 数据缓冲区
        );

        // 4.3 启用纹理坐标属性
        GLES32.glEnableVertexAttribArray(TEXCOORD_ATTRIBUTE_LOCATION);

        // 4.4 指定纹理坐标数据
        GLES32.glVertexAttribPointer(
                TEXCOORD_ATTRIBUTE_LOCATION,  // 属性位置
                COORDS_PER_TEXCOORD,          // 每个顶点的纹理坐标数量（2 = U,V）
                GLES32.GL_FLOAT,              // 数据类型
                false,                        // 不需要归一化
                0,                            // 步长（0 = 紧密排列）
                texCoordBuffer                // 数据缓冲区
        );

        // ========== 5. 绘制矩形 ==========
        // 使用索引绘制
        // glDrawElements: 根据索引数组绘制图元
        // 参数：
        // - GL_TRIANGLES: 绘制三角形
        // - indices.length: 索引数量（6 个）
        // - GL_UNSIGNED_SHORT: 索引类型
        // - indexBuffer: 索引缓冲区
        GLES32.glDrawElements(
                GLES32.GL_TRIANGLES,        // 图元类型
                indices.length,             // 索引数量
                GLES32.GL_UNSIGNED_SHORT,   // 索引类型
                indexBuffer                 // 索引缓冲区
        );

        // 6. 禁用顶点属性数组（良好习惯）
        GLES32.glDisableVertexAttribArray(POSITION_ATTRIBUTE_LOCATION);
        GLES32.glDisableVertexAttribArray(TEXCOORD_ATTRIBUTE_LOCATION);

        // 7. 解绑纹理（可选）
        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, 0);
    }

    /**
     * 释放资源
     * 当渲染器不再需要时调用
     */
    public void release() {
        if (textureId != 0) {
            TextureHelper.deleteTexture(textureId);
            textureId = 0;
        }
    }
}
