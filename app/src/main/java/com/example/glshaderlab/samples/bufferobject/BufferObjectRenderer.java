package com.example.glshaderlab.samples.bufferobject;

import android.content.Context;
import android.opengl.GLES32;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;

import com.example.glshaderlab.utils.ShaderHelper;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/**
 * Buffer Object 渲染器
 * 展示现代 OpenGL ES 中各种 Buffer Object 的使用
 *
 * ========== Buffer Object 类型 ==========
 *
 * 1. VBO (Vertex Buffer Object) - GL_ARRAY_BUFFER
 *    - 存储顶点数据（位置、颜色、纹理坐标、法线等）
 *    - 数据存储在 GPU 内存中，提高性能
 *
 * 2. EBO/IBO (Element Buffer Object) - GL_ELEMENT_ARRAY_BUFFER
 *    - 存储顶点索引
 *    - 避免重复存储相同的顶点
 *
 * 3. VAO (Vertex Array Object)
 *    - 存储顶点属性配置状态
 *    - 记录 VBO、EBO 的绑定和属性指针设置
 *    - 只需绑定 VAO 就能恢复所有顶点配置
 *
 * 4. UBO (Uniform Buffer Object) - GL_UNIFORM_BUFFER
 *    - 存储 uniform 数据块
 *    - 可在多个着色器程序间共享
 *    - 适合存储变换矩阵、材质参数等
 *
 * 5. FBO (Framebuffer Object)
 *    - 离屏渲染目标
 *    - 渲染到纹理而不是屏幕
 *    - 用于后处理、阴影映射、反射等
 */
public class BufferObjectRenderer implements GLSurfaceView.Renderer {

    private static final String TAG = "BufferObjectRenderer";

    private final Context context;

    // ========== 场景渲染相关 ==========
    // 着色器程序
    private int sceneProgram;     // 场景渲染程序
    private int postProcessProgram;  // 后处理程序

    // ========== VAO & VBO & EBO ==========
    // VAO: 存储顶点配置状态
    private int vao;

    // VBO: 存储顶点数据
    private int positionVbo;  // 位置 VBO
    private int colorVbo;     // 颜色 VBO

    // EBO: 存储索引数据
    private int ebo;

    // ========== UBO ==========
    // UBO: 存储变换矩阵
    private int ubo;
    private static final int UBO_BINDING_POINT = 0;  // UBO 绑定点

    // ========== FBO ==========
    // FBO: 离屏渲染
    private int fbo;              // 帧缓冲对象
    private int fboTexture;       // FBO 的颜色附件（纹理）
    private int fboDepthBuffer;   // FBO 的深度附件（渲染缓冲）
    private int fboWidth = 512;   // FBO 宽度
    private int fboHeight = 512;  // FBO 高度

    // 屏幕尺寸
    private int screenWidth;
    private int screenHeight;

    // 屏幕四边形 VAO（用于显示 FBO 纹理）
    private int screenQuadVao;
    private int screenQuadVbo;

    // ========== 顶点数据 ==========
    // 三角形顶点位置
    private final float[] trianglePositions = {
            // X      Y     Z
             0.0f,  0.5f, 0.0f,  // 顶部
            -0.5f, -0.5f, 0.0f,  // 左下
             0.5f, -0.5f, 0.0f   // 右下
    };

    // 三角形顶点颜色
    private final float[] triangleColors = {
            // R    G    B    A
            1.0f, 0.0f, 0.0f, 1.0f,  // 红色
            0.0f, 1.0f, 0.0f, 1.0f,  // 绿色
            0.0f, 0.0f, 1.0f, 1.0f   // 蓝色
    };

    // 索引数组（虽然三角形不需要，但演示 EBO 的使用）
    private final int[] indices = {0, 1, 2};

    // 屏幕四边形（全屏，用于显示后处理结果）
    private final float[] screenQuadVertices = {
            // 位置          // 纹理坐标
            -1.0f,  1.0f,   0.0f, 1.0f,  // 左上
            -1.0f, -1.0f,   0.0f, 0.0f,  // 左下
             1.0f, -1.0f,   1.0f, 0.0f,  // 右下

            -1.0f,  1.0f,   0.0f, 1.0f,  // 左上
             1.0f, -1.0f,   1.0f, 0.0f,  // 右下
             1.0f,  1.0f,   1.0f, 1.0f   // 右上
    };

    // ========== 变换矩阵 ==========
    private final float[] modelMatrix = new float[16];
    private final float[] viewMatrix = new float[16];
    private final float[] projectionMatrix = new float[16];
    private final float[] mvpMatrix = new float[16];

    // 旋转角度
    private float angle = 0.0f;

    /**
     * 构造函数
     */
    public BufferObjectRenderer(Context context) {
        this.context = context;
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLES32.glClearColor(0.1f, 0.1f, 0.1f, 1.0f);
        GLES32.glEnable(GLES32.GL_DEPTH_TEST);

        // 加载着色器程序
        loadShaders();

        // 初始化 Buffer Object
        initVAO();
        initUBO();
        initFBO();
        initScreenQuad();

        // 初始化视图矩阵（相机位置）
        Matrix.setLookAtM(viewMatrix, 0,
                0f, 0f, 3f,   // 相机位置
                0f, 0f, 0f,   // 观察点
                0f, 1f, 0f    // 上方向
        );

        Log.d(TAG, "初始化完成 - VAO: " + vao + ", UBO: " + ubo + ", FBO: " + fbo);
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        // 保存屏幕尺寸
        screenWidth = width;
        screenHeight = height;

        GLES32.glViewport(0, 0, width, height);

        // 设置投影矩阵
        float aspect = (float) width / height;
        Matrix.perspectiveM(projectionMatrix, 0, 45f, aspect, 0.1f, 100f);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        // 确保屏幕尺寸已初始化
        if (screenWidth == 0 || screenHeight == 0) {
            return;
        }

        // ========== 第一步：渲染场景到 FBO ==========
        renderSceneToFBO();

        // ========== 第二步：渲染 FBO 纹理到屏幕（应用后处理）==========
        renderFBOToScreen();
    }

    /**
     * 加载着色器程序
     */
    private void loadShaders() {
        // 场景渲染着色器
        sceneProgram = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/bufferobject/scene_vertex.glsl",
                "shaders/bufferobject/scene_fragment.glsl"
        );

        // 后处理着色器
        postProcessProgram = ShaderHelper.buildProgramFromAssets(
                context,
                "shaders/bufferobject/postprocess_vertex.glsl",
                "shaders/bufferobject/postprocess_fragment.glsl"
        );

        Log.d(TAG, "着色器加载完成 - Scene: " + sceneProgram + ", PostProcess: " + postProcessProgram);
    }

    /**
     * 初始化 VAO + VBO + EBO
     *
     * VAO (Vertex Array Object) 的作用：
     * - 存储顶点属性配置状态
     * - 记录 VBO 绑定和属性指针设置
     * - 只需绑定一次 VAO，就能恢复所有配置
     *
     * 工作流程：
     * 1. 生成并绑定 VAO
     * 2. 创建 VBO，上传顶点数据
     * 3. 配置顶点属性指针
     * 4. 创建 EBO，上传索引数据
     * 5. 解绑 VAO（配置已保存）
     *
     * 渲染时：
     * - 只需 glBindVertexArray(vao)
     * - 不需要重新配置 VBO 和属性
     */
    private void initVAO() {
        // ========== 1. 生成并绑定 VAO ==========
        int[] vaos = new int[1];
        GLES32.glGenVertexArrays(1, vaos, 0);
        vao = vaos[0];
        GLES32.glBindVertexArray(vao);

        // ========== 2. 创建位置 VBO ==========
        // VBO 是存储在 GPU 内存中的缓冲区
        int[] vbos = new int[2];
        GLES32.glGenBuffers(2, vbos, 0);
        positionVbo = vbos[0];
        colorVbo = vbos[1];

        // 准备位置数据
        FloatBuffer positionBuffer = ByteBuffer.allocateDirect(trianglePositions.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        positionBuffer.put(trianglePositions);
        positionBuffer.position(0);

        // 绑定并上传位置数据到 VBO
        // GL_ARRAY_BUFFER: 顶点数据缓冲目标
        GLES32.glBindBuffer(GLES32.GL_ARRAY_BUFFER, positionVbo);
        // glBufferData: 分配空间并上传数据
        // GL_STATIC_DRAW: 数据不会改变，提示 GPU 优化存储
        GLES32.glBufferData(GLES32.GL_ARRAY_BUFFER,
                trianglePositions.length * 4,
                positionBuffer,
                GLES32.GL_STATIC_DRAW);

        // 配置顶点属性指针
        // 告诉 OpenGL 如何解释 VBO 中的数据
        GLES32.glVertexAttribPointer(
                0,                      // 属性位置（layout location = 0）
                3,                      // 每个顶点 3 个分量 (X, Y, Z)
                GLES32.GL_FLOAT,        // 数据类型
                false,                  // 不需要归一化
                0,                      // 步长（0 = 紧密排列）
                0                       // 偏移量
        );
        GLES32.glEnableVertexAttribArray(0);

        // ========== 3. 创建颜色 VBO ==========
        FloatBuffer colorBuffer = ByteBuffer.allocateDirect(triangleColors.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        colorBuffer.put(triangleColors);
        colorBuffer.position(0);

        GLES32.glBindBuffer(GLES32.GL_ARRAY_BUFFER, colorVbo);
        GLES32.glBufferData(GLES32.GL_ARRAY_BUFFER,
                triangleColors.length * 4,
                colorBuffer,
                GLES32.GL_STATIC_DRAW);

        GLES32.glVertexAttribPointer(1, 4, GLES32.GL_FLOAT, false, 0, 0);
        GLES32.glEnableVertexAttribArray(1);

        // ========== 4. 创建 EBO ==========
        // EBO (Element Buffer Object) 存储索引数据
        int[] ebos = new int[1];
        GLES32.glGenBuffers(1, ebos, 0);
        ebo = ebos[0];

        IntBuffer indexBuffer = ByteBuffer.allocateDirect(indices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asIntBuffer();
        indexBuffer.put(indices);
        indexBuffer.position(0);

        // GL_ELEMENT_ARRAY_BUFFER: 索引缓冲目标
        GLES32.glBindBuffer(GLES32.GL_ELEMENT_ARRAY_BUFFER, ebo);
        GLES32.glBufferData(GLES32.GL_ELEMENT_ARRAY_BUFFER,
                indices.length * 4,
                indexBuffer,
                GLES32.GL_STATIC_DRAW);

        // ========== 5. 解绑 VAO ==========
        // VAO 已经记录了所有配置
        // 包括：VBO 绑定、属性指针、EBO 绑定
        GLES32.glBindVertexArray(0);

        Log.d(TAG, "VAO 初始化完成 - VAO: " + vao + ", Position VBO: " + positionVbo +
                ", Color VBO: " + colorVbo + ", EBO: " + ebo);
    }

    /**
     * 初始化 UBO (Uniform Buffer Object)
     *
     * UBO 的优势：
     * - 可在多个着色器程序间共享 uniform 数据
     * - 减少 uniform 更新次数
     * - 适合存储频繁使用的数据（变换矩阵、光照参数等）
     *
     * 工作流程：
     * 1. 生成 UBO
     * 2. 绑定到 GL_UNIFORM_BUFFER
     * 3. 分配空间
     * 4. 将 UBO 绑定到绑定点
     * 5. 着色器中的 uniform block 绑定到相同绑定点
     */
    private void initUBO() {
        // ========== 1. 生成 UBO ==========
        int[] ubos = new int[1];
        GLES32.glGenBuffers(1, ubos, 0);
        ubo = ubos[0];

        // ========== 2. 绑定并分配空间 ==========
        GLES32.glBindBuffer(GLES32.GL_UNIFORM_BUFFER, ubo);

        // 分配空间：3 个 4x4 矩阵 = 3 * 16 * 4 = 192 字节
        // Model, View, Projection
        int uboSize = 3 * 16 * 4;
        GLES32.glBufferData(GLES32.GL_UNIFORM_BUFFER, uboSize, null, GLES32.GL_DYNAMIC_DRAW);

        // ========== 3. 绑定 UBO 到绑定点 ==========
        // glBindBufferBase: 将整个缓冲区绑定到索引绑定点
        GLES32.glBindBufferBase(GLES32.GL_UNIFORM_BUFFER, UBO_BINDING_POINT, ubo);

        // ========== 4. 将着色器的 uniform block 绑定到相同绑定点 ==========
        // 获取 uniform block 索引
        int blockIndex = GLES32.glGetUniformBlockIndex(sceneProgram, "Matrices");
        if (blockIndex != GLES32.GL_INVALID_INDEX) {
            // 将 uniform block 绑定到绑定点
            GLES32.glUniformBlockBinding(sceneProgram, blockIndex, UBO_BINDING_POINT);
        }

        GLES32.glBindBuffer(GLES32.GL_UNIFORM_BUFFER, 0);

        Log.d(TAG, "UBO 初始化完成 - UBO: " + ubo + ", Block Index: " + blockIndex);
    }

    /**
     * 初始化 FBO (Framebuffer Object)
     *
     * FBO 的作用：
     * - 离屏渲染（渲染到纹理而不是屏幕）
     * - 用于后处理效果、阴影映射、反射等
     *
     * FBO 组成：
     * - 颜色附件：纹理（存储颜色）
     * - 深度/模板附件：渲染缓冲（可选）
     *
     * 工作流程：
     * 1. 创建 FBO
     * 2. 创建纹理作为颜色附件
     * 3. 将纹理附加到 FBO
     * 4. 检查 FBO 完整性
     */
    private void initFBO() {
        // ========== 1. 生成 FBO ==========
        int[] fbos = new int[1];
        GLES32.glGenFramebuffers(1, fbos, 0);
        fbo = fbos[0];
        GLES32.glBindFramebuffer(GLES32.GL_FRAMEBUFFER, fbo);

        // ========== 2. 创建纹理（颜色附件）==========
        int[] textures = new int[1];
        GLES32.glGenTextures(1, textures, 0);
        fboTexture = textures[0];

        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, fboTexture);

        // 分配纹理存储空间
        GLES32.glTexImage2D(
                GLES32.GL_TEXTURE_2D,     // 目标
                0,                         // Mipmap 层级
                GLES32.GL_RGBA,            // 内部格式
                fboWidth,                  // 宽度
                fboHeight,                 // 高度
                0,                         // 边框（必须为 0）
                GLES32.GL_RGBA,            // 格式
                GLES32.GL_UNSIGNED_BYTE,   // 类型
                null                       // 数据（null = 只分配空间）
        );

        // 设置纹理参数
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D, GLES32.GL_TEXTURE_MIN_FILTER, GLES32.GL_LINEAR);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D, GLES32.GL_TEXTURE_MAG_FILTER, GLES32.GL_LINEAR);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D, GLES32.GL_TEXTURE_WRAP_S, GLES32.GL_CLAMP_TO_EDGE);
        GLES32.glTexParameteri(GLES32.GL_TEXTURE_2D, GLES32.GL_TEXTURE_WRAP_T, GLES32.GL_CLAMP_TO_EDGE);

        // ========== 3. 附加纹理到 FBO ==========
        // glFramebufferTexture2D: 将纹理附加为 FBO 的颜色附件
        GLES32.glFramebufferTexture2D(
                GLES32.GL_FRAMEBUFFER,           // FBO 目标
                GLES32.GL_COLOR_ATTACHMENT0,     // 附件点（颜色附件 0）
                GLES32.GL_TEXTURE_2D,            // 纹理目标
                fboTexture,                      // 纹理 ID
                0                                // Mipmap 层级
        );

        // ========== 3.5. 创建深度渲染缓冲（用于深度测试）==========
        // 深度附件确保 FBO 中的深度测试能正常工作
        int[] rbs = new int[1];
        GLES32.glGenRenderbuffers(1, rbs, 0);
        fboDepthBuffer = rbs[0];

        GLES32.glBindRenderbuffer(GLES32.GL_RENDERBUFFER, fboDepthBuffer);
        // 分配深度存储空间
        GLES32.glRenderbufferStorage(
                GLES32.GL_RENDERBUFFER,
                GLES32.GL_DEPTH_COMPONENT16,  // 16位深度
                fboWidth,
                fboHeight
        );

        // 附加深度缓冲到 FBO
        GLES32.glFramebufferRenderbuffer(
                GLES32.GL_FRAMEBUFFER,
                GLES32.GL_DEPTH_ATTACHMENT,
                GLES32.GL_RENDERBUFFER,
                fboDepthBuffer
        );

        // ========== 4. 检查 FBO 完整性 ==========
        int status = GLES32.glCheckFramebufferStatus(GLES32.GL_FRAMEBUFFER);
        if (status != GLES32.GL_FRAMEBUFFER_COMPLETE) {
            Log.e(TAG, "FBO 不完整！状态: " + status);
        }

        // 解绑 FBO（恢复默认帧缓冲）
        GLES32.glBindFramebuffer(GLES32.GL_FRAMEBUFFER, 0);

        Log.d(TAG, "FBO 初始化完成 - FBO: " + fbo + ", Texture: " + fboTexture +
                ", DepthBuffer: " + fboDepthBuffer + ", Status: " +
                (status == GLES32.GL_FRAMEBUFFER_COMPLETE ? "COMPLETE" : "ERROR: " + status));
    }

    /**
     * 初始化屏幕四边形（用于显示 FBO 纹理）
     */
    private void initScreenQuad() {
        // 创建 VAO
        int[] vaos = new int[1];
        GLES32.glGenVertexArrays(1, vaos, 0);
        screenQuadVao = vaos[0];
        GLES32.glBindVertexArray(screenQuadVao);

        // 创建 VBO
        int[] vbos = new int[1];
        GLES32.glGenBuffers(1, vbos, 0);
        screenQuadVbo = vbos[0];

        FloatBuffer buffer = ByteBuffer.allocateDirect(screenQuadVertices.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        buffer.put(screenQuadVertices);
        buffer.position(0);

        GLES32.glBindBuffer(GLES32.GL_ARRAY_BUFFER, screenQuadVbo);
        GLES32.glBufferData(GLES32.GL_ARRAY_BUFFER,
                screenQuadVertices.length * 4,
                buffer,
                GLES32.GL_STATIC_DRAW);

        // 位置属性（location = 0）
        GLES32.glVertexAttribPointer(0, 2, GLES32.GL_FLOAT, false, 16, 0);
        GLES32.glEnableVertexAttribArray(0);

        // 纹理坐标属性（location = 1）
        GLES32.glVertexAttribPointer(1, 2, GLES32.GL_FLOAT, false, 16, 8);
        GLES32.glEnableVertexAttribArray(1);

        GLES32.glBindVertexArray(0);
    }

    /**
     * 渲染场景到 FBO
     */
    private void renderSceneToFBO() {
        // ========== 1. 绑定 FBO（渲染到纹理）==========
        GLES32.glBindFramebuffer(GLES32.GL_FRAMEBUFFER, fbo);

        // 设置视口为 FBO 大小
        GLES32.glViewport(0, 0, fboWidth, fboHeight);

        // 清空 FBO
        GLES32.glClearColor(0.2f, 0.3f, 0.3f, 1.0f);
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT | GLES32.GL_DEPTH_BUFFER_BIT);

        // ========== 2. 使用场景着色器 ==========
        GLES32.glUseProgram(sceneProgram);

        // ========== 3. 更新 UBO（变换矩阵）==========
        // 更新旋转角度
        angle += 1.0f;

        // 计算 Model 矩阵
        Matrix.setIdentityM(modelMatrix, 0);
        Matrix.rotateM(modelMatrix, 0, angle, 0f, 0f, 1f);

        // 计算 MVP 矩阵
        float[] tempMatrix = new float[16];
        Matrix.multiplyMM(tempMatrix, 0, viewMatrix, 0, modelMatrix, 0);
        Matrix.multiplyMM(mvpMatrix, 0, projectionMatrix, 0, tempMatrix, 0);

        // 更新 UBO 数据
        FloatBuffer matrixBuffer = ByteBuffer.allocateDirect(16 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        matrixBuffer.put(mvpMatrix);
        matrixBuffer.position(0);

        GLES32.glBindBuffer(GLES32.GL_UNIFORM_BUFFER, ubo);
        // glBufferSubData: 更新缓冲区部分数据
        GLES32.glBufferSubData(GLES32.GL_UNIFORM_BUFFER, 0, 16 * 4, matrixBuffer);
        GLES32.glBindBuffer(GLES32.GL_UNIFORM_BUFFER, 0);

        // ========== 4. 绘制三角形 ==========
        // 只需绑定 VAO，所有配置自动恢复
        GLES32.glBindVertexArray(vao);

        // 使用 EBO 绘制
        GLES32.glDrawElements(
                GLES32.GL_TRIANGLES,      // 图元类型
                indices.length,           // 索引数量
                GLES32.GL_UNSIGNED_INT,   // 索引类型
                0                         // 偏移量
        );

        GLES32.glBindVertexArray(0);

        // ========== 5. 解绑 FBO ==========
        GLES32.glBindFramebuffer(GLES32.GL_FRAMEBUFFER, 0);
    }

    /**
     * 渲染 FBO 纹理到屏幕（应用后处理）
     */
    private void renderFBOToScreen() {
        // 恢复屏幕视口（使用实际屏幕尺寸！）
        GLES32.glViewport(0, 0, screenWidth, screenHeight);

        // 禁用深度测试（2D 后处理不需要）
        GLES32.glDisable(GLES32.GL_DEPTH_TEST);

        // 清空屏幕
        GLES32.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES32.glClear(GLES32.GL_COLOR_BUFFER_BIT);

        // 使用后处理着色器
        GLES32.glUseProgram(postProcessProgram);

        // 绑定 FBO 纹理
        GLES32.glActiveTexture(GLES32.GL_TEXTURE0);
        GLES32.glBindTexture(GLES32.GL_TEXTURE_2D, fboTexture);

        int textureLocation = GLES32.glGetUniformLocation(postProcessProgram, "u_Texture");
        GLES32.glUniform1i(textureLocation, 0);

        // 绘制全屏四边形
        GLES32.glBindVertexArray(screenQuadVao);
        GLES32.glDrawArrays(GLES32.GL_TRIANGLES, 0, 6);
        GLES32.glBindVertexArray(0);

        // 重新启用深度测试（为下一帧准备）
        GLES32.glEnable(GLES32.GL_DEPTH_TEST);
    }
}
