package com.example.glshaderlab.samples.computeshader;

import android.content.Context;
import android.opengl.GLES31;
import android.opengl.GLSurfaceView;
import android.util.Log;

import com.example.glshaderlab.utils.ShaderHelper;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Compute Shader 渲染器示例
 * 展示如何使用 Compute Shader 生成纹理并显示
 * Compute Shader 是 OpenGL ES 3.1+ 的特性
 */
public class ComputeShaderRenderer implements GLSurfaceView.Renderer {

    private static final String TAG = "ComputeShaderRenderer";

    private final Context context;

    // 纹理尺寸
    private static final int TEXTURE_WIDTH = 512;
    private static final int TEXTURE_HEIGHT = 512;

    // Compute Shader 程序
    private int computeProgram;

    // 渲染程序（用于显示纹理的顶点和片段着色器）
    private int renderProgram;

    // 纹理 ID（compute shader 的输出）
    private int textureId;

    // 四边形顶点数据（用于显示纹理）
    // 两个三角形组成一个覆盖整个屏幕的四边形
    private final float[] quadVertices = {
            // 位置 (x, y)    纹理坐标 (u, v)
            -1.0f,  1.0f,     0.0f, 1.0f,  // 左上
            -1.0f, -1.0f,     0.0f, 0.0f,  // 左下
             1.0f, -1.0f,     1.0f, 0.0f,  // 右下

            -1.0f,  1.0f,     0.0f, 1.0f,  // 左上
             1.0f, -1.0f,     1.0f, 0.0f,  // 右下
             1.0f,  1.0f,     1.0f, 1.0f   // 右上
    };

    private FloatBuffer quadVertexBuffer;

    // 时间变量（用于动画）
    private float time = 0.0f;

    // uniform 位置
    private int uTimeLocation;
    private int uTextureLocation;

    public ComputeShaderRenderer(Context context) {
        this.context = context;

        // 初始化顶点缓冲区
        quadVertexBuffer = ByteBuffer.allocateDirect(quadVertices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        quadVertexBuffer.put(quadVertices);
        quadVertexBuffer.position(0);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // 设置清屏颜色
        GLES31.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);

        // 1. 编译 Compute Shader
        computeProgram = compileComputeShader();
        if (computeProgram == 0) {
            Log.e(TAG, "Compute Shader 编译失败，无法继续");
            return;
        }

        // 2. 编译渲染着色器（顶点 + 片段）
        renderProgram = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/texture_vertex.glsl",
                "shaders/texture_fragment.glsl"
        );
        if (renderProgram == 0) {
            Log.e(TAG, "渲染着色器编译失败，无法继续");
            return;
        }

        // 3. 创建纹理
        textureId = createTexture(TEXTURE_WIDTH, TEXTURE_HEIGHT);

        // 4. 获取 uniform 位置
        uTimeLocation = GLES31.glGetUniformLocation(computeProgram, "u_Time");
        uTextureLocation = GLES31.glGetUniformLocation(renderProgram, "u_Texture");

        Log.d(TAG, "初始化完成 - computeProgram: " + computeProgram + ", renderProgram: " + renderProgram);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLES31.glViewport(0, 0, width, height);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // 更新时间
        time += 0.016f; // 假设 60 FPS

        // 第一步：运行 Compute Shader 生成纹理
        runComputeShader();

        // 第二步：渲染纹理到屏幕
        renderTexture();
    }

    /**
     * 编译 Compute Shader
     * Compute Shader 是单独的着色器阶段，不需要顶点或片段着色器
     */
    private int compileComputeShader() {
        // 读取 compute shader 源代码
        String computeShaderCode = ShaderHelper.readShaderFromAssets(
                context,
                "shaders/gradient_compute.glsl"
        );

        if (computeShaderCode == null) {
            Log.e(TAG, "无法读取 compute shader 文件");
            return 0;
        }

        // 编译 compute shader
        int computeShader = GLES31.glCreateShader(GLES31.GL_COMPUTE_SHADER);
        GLES31.glShaderSource(computeShader, computeShaderCode);
        GLES31.glCompileShader(computeShader);

        // 检查编译状态
        int[] compileStatus = new int[1];
        GLES31.glGetShaderiv(computeShader, GLES31.GL_COMPILE_STATUS, compileStatus, 0);
        if (compileStatus[0] == 0) {
            Log.e(TAG, "Compute shader 编译失败: " + GLES31.glGetShaderInfoLog(computeShader));
            GLES31.glDeleteShader(computeShader);
            return 0;
        }

        // 创建程序并链接 compute shader
        int program = GLES31.glCreateProgram();
        GLES31.glAttachShader(program, computeShader);
        GLES31.glLinkProgram(program);

        // 检查链接状态
        int[] linkStatus = new int[1];
        GLES31.glGetProgramiv(program, GLES31.GL_LINK_STATUS, linkStatus, 0);
        if (linkStatus[0] == 0) {
            Log.e(TAG, "Compute program 链接失败: " + GLES31.glGetProgramInfoLog(program));
            GLES31.glDeleteProgram(program);
            return 0;
        }

        // 删除 shader 对象（已经链接到程序中）
        GLES31.glDeleteShader(computeShader);

        Log.d(TAG, "Compute shader 编译成功");
        return program;
    }

    /**
     * 创建纹理
     * 这个纹理将被 compute shader 写入，然后用于渲染
     */
    private int createTexture(int width, int height) {
        int[] textures = new int[1];
        GLES31.glGenTextures(1, textures, 0);
        int textureId = textures[0];

        // 绑定纹理
        GLES31.glBindTexture(GLES31.GL_TEXTURE_2D, textureId);

        // 设置纹理参数
        GLES31.glTexParameteri(GLES31.GL_TEXTURE_2D, GLES31.GL_TEXTURE_WRAP_S, GLES31.GL_CLAMP_TO_EDGE);
        GLES31.glTexParameteri(GLES31.GL_TEXTURE_2D, GLES31.GL_TEXTURE_WRAP_T, GLES31.GL_CLAMP_TO_EDGE);
        GLES31.glTexParameteri(GLES31.GL_TEXTURE_2D, GLES31.GL_TEXTURE_MAG_FILTER, GLES31.GL_LINEAR);
        GLES31.glTexParameteri(GLES31.GL_TEXTURE_2D, GLES31.GL_TEXTURE_MIN_FILTER, GLES31.GL_LINEAR);

        // 分配纹理存储空间
        // GL_RGBA8 表示每个像素 4 个通道，每个通道 8 位
        GLES31.glTexStorage2D(GLES31.GL_TEXTURE_2D, 1, GLES31.GL_RGBA8, width, height);

        // 解绑纹理
        GLES31.glBindTexture(GLES31.GL_TEXTURE_2D, 0);

        Log.d(TAG, "纹理创建成功: " + width + "x" + height);
        return textureId;
    }

    /**
     * 运行 Compute Shader
     * Compute Shader 在 GPU 上并行执行，生成纹理内容
     */
    private void runComputeShader() {
        // 检查 compute program 是否有效
        if (computeProgram == 0) {
            return;
        }

        // 使用 compute shader 程序
        GLES31.glUseProgram(computeProgram);

        // 设置时间 uniform
        GLES31.glUniform1f(uTimeLocation, time);

        // 将纹理绑定为图像单元（image unit）
        // 第一个参数：图像单元索引（对应 shader 中的 binding = 0）
        // 第二个参数：纹理 ID
        // 第三个参数：mipmap 级别
        // 第四个参数：是否为分层纹理
        // 第五个参数：层索引
        // 第六个参数：访问模式（GL_WRITE_ONLY 表示只写）
        // 第七个参数：纹理格式
        GLES31.glBindImageTexture(0, textureId, 0, false, 0,
                GLES31.GL_WRITE_ONLY, GLES31.GL_RGBA8);

        // 调度 compute shader
        // 参数是工作组的数量（不是线程数量）
        // 纹理大小是 512x512，工作组大小是 16x16
        // 所以需要 512/16 = 32 个工作组在每个维度上
        int numGroupsX = (int) Math.ceil((float) TEXTURE_WIDTH / 16);
        int numGroupsY = (int) Math.ceil((float) TEXTURE_HEIGHT / 16);
        GLES31.glDispatchCompute(numGroupsX, numGroupsY, 1);

        // 内存屏障：确保 compute shader 写入完成后，纹理可以被读取
        // GL_SHADER_IMAGE_ACCESS_BARRIER_BIT 表示等待图像访问完成
        GLES31.glMemoryBarrier(GLES31.GL_SHADER_IMAGE_ACCESS_BARRIER_BIT);
    }

    /**
     * 渲染纹理到屏幕
     * 使用普通的顶点和片段着色器将 compute shader 生成的纹理显示出来
     */
    private void renderTexture() {
        // 清空屏幕
        GLES31.glClear(GLES31.GL_COLOR_BUFFER_BIT);

        // 检查 render program 是否有效
        if (renderProgram == 0) {
            return;
        }

        // 使用渲染程序
        GLES31.glUseProgram(renderProgram);

        // 绑定纹理到纹理单元 0
        GLES31.glActiveTexture(GLES31.GL_TEXTURE0);
        GLES31.glBindTexture(GLES31.GL_TEXTURE_2D, textureId);
        GLES31.glUniform1i(uTextureLocation, 0);

        // 启用顶点属性
        GLES31.glEnableVertexAttribArray(0); // 位置
        GLES31.glEnableVertexAttribArray(1); // 纹理坐标

        // 设置顶点数据
        // 位置：每个顶点 2 个 float，步长 4 个 float（2 位置 + 2 纹理坐标）
        quadVertexBuffer.position(0);
        GLES31.glVertexAttribPointer(0, 2, GLES31.GL_FLOAT, false, 4 * 4, quadVertexBuffer);

        // 纹理坐标：每个顶点 2 个 float，偏移 2 个 float，步长 4 个 float
        quadVertexBuffer.position(2);
        GLES31.glVertexAttribPointer(1, 2, GLES31.GL_FLOAT, false, 4 * 4, quadVertexBuffer);

        // 绘制四边形（6 个顶点 = 2 个三角形）
        GLES31.glDrawArrays(GLES31.GL_TRIANGLES, 0, 6);

        // 禁用顶点属性
        GLES31.glDisableVertexAttribArray(0);
        GLES31.glDisableVertexAttribArray(1);
    }
}
